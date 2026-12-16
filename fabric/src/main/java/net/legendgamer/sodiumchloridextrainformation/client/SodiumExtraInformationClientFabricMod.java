package net.legendgamer.sodiumchloridextrainformation.client;

import net.fabricmc.api.ClientModInitializer;

public class SodiumExtraInformationClientFabricMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SodiumChlorideExtraInformationClientMod.onInitialization();
    }
}
