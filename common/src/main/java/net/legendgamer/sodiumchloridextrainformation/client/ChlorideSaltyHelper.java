package net.legendgamer.sodiumchloridextrainformation.client;

import me.srrapero720.chloride.api.config.SaltyConfigBuilder;
import net.caffeinemc.mods.sodium.api.config.StorageEventHandler;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.OptionGroupBuilder;
import net.legendgamer.sodiumchloridextrainformation.options.SodiumChloridExtraInformationGameOptions.OverlayEntryConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class ChlorideSaltyHelper {
    private ChlorideSaltyHelper() {}

    public static void addColorOptions(
            ConfigBuilder builder,
            OptionGroupBuilder group,
            String idPrefix,
            OverlayEntryConfig cfg,
            ResourceLocation enabledId,
            ResourceLocation highlightId,
            StorageEventHandler storage
    ) {
        if (!SaltyConfigBuilder.available()) return;
        SaltyConfigBuilder salty = SaltyConfigBuilder.of(builder);

        group.addOption(salty.createStringOption(id(idPrefix + "_color"))
                .setName(Component.literal("Text Color (Hex)"))
                .setTooltip(Component.literal("Hex RGB color like #FFFFFF or #55FFFF"))
                .setStorageHandler(storage)
                .setEnabledProvider(state -> state.readBooleanOption(enabledId), enabledId)
                .setDefaultValue("#FFFFFF")
                .setMaxLength(7)
                .setBinding(val -> cfg.colorHex = normalizeHex(val, "#FFFFFF"), () -> cfg.colorHex));

        group.addOption(salty.createStringOption(id(idPrefix + "_highlight_color"))
                .setName(Component.literal("Change Highlight Color"))
                .setTooltip(Component.literal("Color flashed when the value changes (like Chloride's Running highlight)"))
                .setStorageHandler(storage)
                .setEnabledProvider(state -> state.readBooleanOption(enabledId) && state.readBooleanOption(highlightId), enabledId, highlightId)
                .setDefaultValue("#55FF55")
                .setMaxLength(7)
                .setBinding(val -> cfg.highlightColorHex = normalizeHex(val, "#55FF55"), () -> cfg.highlightColorHex));
    }

    private static String normalizeHex(String raw, String fallback) {
        if (raw == null) return fallback;
        String s = raw.trim();
        if (!s.startsWith("#")) s = "#" + s;
        return OverlayEntryConfig.parseHex(s, -1) != -1 ? s.toUpperCase() : fallback;
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("sodiumchloridextrainformation", path);
    }
}
