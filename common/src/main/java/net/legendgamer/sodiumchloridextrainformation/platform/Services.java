package net.legendgamer.sodiumchloridextrainformation.platform;

import net.legendgamer.sodiumchloridextrainformation.client.SodiumChlorideExtraInformationClientMod;

import java.util.ServiceLoader;

public class Services {
    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);

    public static <T> T load(Class<T> clazz) {
        final T loadedService = ServiceLoader.load(clazz)
                .findFirst()
                .orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
        SodiumChlorideExtraInformationClientMod.logger().debug("Loaded {} for service {}", loadedService, clazz);
        return loadedService;
    }
}
