package com.example.voiceblockremover.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class VoiceBlockRemoverClient implements ClientModInitializer {
    private static KeyBinding toggleMicKey;

    @Override
    public void onInitializeClient() {
        toggleMicKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.voiceblockremover.toggle_mic",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                "category.voiceblockremover"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleMicKey.wasPressed()) {
                VoiceListener.toggle();
            }
        });
    }
}
