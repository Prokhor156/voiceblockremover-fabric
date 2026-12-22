package com.example.voiceblockremover;

import com.example.voiceblockremover.command.VoiceBlockCommand;
import com.example.voiceblockremover.world.BlockRemovalManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VoiceBlockRemoverMod implements ModInitializer {
    public static final String MOD_ID = "voiceblockremover";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                VoiceBlockCommand.register(dispatcher)
        );

        ServerLifecycleEvents.SERVER_STARTED.register(BlockRemovalManager::loadWorldData);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> BlockRemovalManager.clearRuntimeCache());
        ServerChunkEvents.CHUNK_LOAD.register(BlockRemovalManager::onChunkLoad);
        ServerTickEvents.END_SERVER_TICK.register(BlockRemovalManager::onServerTick);

        LOGGER.info("Voice Block Remover initialized for Fabric 1.21.6");
    }
}
