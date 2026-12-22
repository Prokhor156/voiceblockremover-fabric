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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;

public class VoiceListener {
    private static final float SAMPLE_RATE = 16000.0f;
    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);
    private static Thread workerThread;
    private static Model model;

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
        sendClientMessage("§a[VoiceBlockRemover] §fМикрофон §aВКЛЮЧЁН§f. Назови любой блок!");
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
                byte[] buffer = new byte[4096];
                while (RUNNING.get()) {
                    int nbytes = line.read(buffer, 0, buffer.length);
                    if (nbytes < 0) continue;

                    if (recognizer.acceptWaveForm(buffer, nbytes)) {
                        handleResult(recognizer.getResult());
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

    private static void handleResult(String json) {
        try {
            JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
            String text = obj.has("text") ? obj.get("text").getAsString().trim() : "";
            if (text.isEmpty()) return;

            Identifier match = RussianBlockDictionary.findMatch(text);
            if (match != null) {
                MinecraftClient mc = MinecraftClient.getInstance();
                mc.execute(() -> {
                    if (mc.player != null && mc.player.networkHandler != null) {
                        mc.player.sendMessage(
                                Text.literal("§e[Микрофон] §fУслышано: §a«" + text + "» §f→ удаляю §c" + match),
                                true
                        );
                        mc.player.networkHandler.sendChatCommand("vb remove " + match);
                    }
                });
            }
        } catch (Exception ignored) {
        }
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
