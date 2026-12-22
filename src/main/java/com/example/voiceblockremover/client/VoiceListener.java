package com.example.voiceblockremover.client;

import com.example.voiceblockremover.VoiceBlockRemoverMod;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.vosk.Model;
import org.vosk.Recognizer;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.TargetDataLine;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class VoiceListener {
    private static final float SAMPLE_RATE = 16000.0f;
    private static final long COOLDOWN_MS = 3000L;
    private static final Charset CP1251 = Charset.forName("windows-1251");
    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);
    private static final Map<Identifier, Long> LAST_TRIGGERED = new HashMap<>();
    private static Thread workerThread;
    private static Model model;
    private static String lastPartial = "";

    public static void toggle() {
        if (RUNNING.get()) {
            stop();
        } else {
            start();
        }
    }

    public static void start() {
        if (RUNNING.get()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        Path modelPath = mc.runDirectory.toPath()
                .resolve("config")
                .resolve(VoiceBlockRemoverMod.MOD_ID)
                .resolve("model-ru");

        if (!Files.exists(modelPath)) {
            sendClientMessage("§c[VoiceBlockRemover] §fНе найдена модель Vosk!");
            sendClientMessage("§eРаспакуй §fvosk-model-small-ru-0.22 §eв: §f" + modelPath);
            return;
        }

        RUNNING.set(true);
        workerThread = new Thread(() -> runLoop(modelPath), "VoiceBlockRemover-Mic");
        workerThread.setDaemon(true);
        workerThread.start();
        sendClientMessage("§a[VoiceBlockRemover] §fМикрофон §aВКЛЮЧЁН§f. Назови любой блок по-русски!");
    }

    public static void stop() {
        RUNNING.set(false);
        sendClientMessage("§e[VoiceBlockRemover] §fМикрофон §cВЫКЛЮЧЕН§f.");
    }

    private static void runLoop(Path modelPath) {
        TargetDataLine line = null;
        try {
            if (model == null) {
                model = new Model(modelPath.toString());
            }

            AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
            DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
            if (!AudioSystem.isLineSupported(info)) {
                sendClientMessage("§c[VoiceBlockRemover] §fМикрофон не найден!");
                RUNNING.set(false);
                return;
            }

            line = (TargetDataLine) AudioSystem.getLine(info);
            line.open(format);
            line.start();

            try (Recognizer recognizer = new Recognizer(model, SAMPLE_RATE)) {
                byte[] buffer = new byte[2048];
                while (RUNNING.get()) {
                    int nbytes = line.read(buffer, 0, buffer.length);
                    if (nbytes < 0) continue;

                    if (recognizer.acceptWaveForm(buffer, nbytes)) {
                        lastPartial = "";
                        handleJson(recognizer.getResult(), "text");
                    } else {
                        String partial = extractField(recognizer.getPartialResult(), "partial");
                        if (!partial.isEmpty() && !partial.equals(lastPartial)) {
                            lastPartial = partial;
                            handleSpokenText(partial);
                        }
                    }
                }
            }
        } catch (Throwable t) {
            VoiceBlockRemoverMod.LOGGER.error("Voice listener error", t);
            sendClientMessage("§c[VoiceBlockRemover] §fОшибка микрофона: " + t.getMessage());
        } finally {
            if (line != null) {
                line.stop();
                line.close();
            }
            RUNNING.set(false);
        }
    }

    private static void handleJson(String json, String field) {
        String text = extractField(json, field);
        if (!text.isEmpty()) {
            handleSpokenText(text);
        }
    }

    private static String extractField(String json, String field) {
        try {
            JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
            String raw = obj.has(field) ? obj.get(field).getAsString().trim() : "";
            return fixEncoding(raw);
        } catch (Exception ignored) {
            return "";
        }
    }

    private static String fixEncoding(String text) {
        if (text == null || text.isEmpty()) return "";
        // На Windows Vosk/JNA часто читает UTF-8 как windows-1251
        if (text.contains("Р") || text.contains("С")) {
            try {
                byte[] rawBytes = text.getBytes(CP1251);
                String fixed = new String(rawBytes, StandardCharsets.UTF_8);
                if (!fixed.contains("\uFFFD")) {
                    return fixed;
                }
            } catch (Exception ignored) {
            }
        }
        return text;
    }

    private static void handleSpokenText(String text) {
        Identifier match = RussianBlockDictionary.findMatch(text);
        MinecraftClient mc = MinecraftClient.getInstance();

        if (match == null) {
            mc.execute(() -> {
                if (mc.player != null) {
                    mc.player.sendMessage(Text.literal("§7[Микрофон]: «" + text + "»"), true);
                }
            });
            return;
        }

        long now = System.currentTimeMillis();
        Long last = LAST_TRIGGERED.get(match);
        if (last != null && now - last < COOLDOWN_MS) {
            return;
        }
        LAST_TRIGGERED.put(match, now);

        mc.execute(() -> {
            if (mc.player != null && mc.player.networkHandler != null) {
                mc.player.sendMessage(
                        Text.literal("§e[Микрофон] §f«" + text + "» → удаляю §c" + match),
                        true
                );
                mc.player.networkHandler.sendChatCommand("vb remove " + match);
            }
        });
    }

    private static void sendClientMessage(String msg) {
        MinecraftClient mc = MinecraftClient.getInstance();
        mc.execute(() -> {
            if (mc.player != null) {
                mc.player.sendMessage(Text.literal(msg), false);
            }
        });
    }
}
