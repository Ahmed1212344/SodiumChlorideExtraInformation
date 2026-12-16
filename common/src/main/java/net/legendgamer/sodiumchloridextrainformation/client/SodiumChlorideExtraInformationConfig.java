package net.legendgamer.sodiumchloridextrainformation.client;

import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.api.config.StorageEventHandler;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.ModOptionsBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.OptionGroupBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.OptionPageBuilder;
import net.legendgamer.sodiumchloridextrainformation.options.SodiumChloridExtraInformationGameOptions.AlignX;
import net.legendgamer.sodiumchloridextrainformation.options.SodiumChloridExtraInformationGameOptions.AlignY;
import net.legendgamer.sodiumchloridextrainformation.options.SodiumChloridExtraInformationGameOptions.ExtraInformationSettings;
import net.legendgamer.sodiumchloridextrainformation.options.SodiumChloridExtraInformationGameOptions.OverlayEntryConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;

public class SodiumChlorideExtraInformationConfig implements ConfigEntryPoint {

    private static final StorageEventHandler STORAGE = () -> {
        try {
            SodiumChlorideExtraInformationClientMod.options().writeChanges();
        } catch (IOException e) {
            throw new RuntimeException("Failed to save options", e);
        }
    };

    @Override
    public void registerConfigLate(ConfigBuilder configBuilder) {
        if (isChlorideLoaded()) {
            return;
        }
        ModOptionsBuilder modOptions = configBuilder.registerOwnModOptions();
        OptionPageBuilder page = configBuilder.createOptionPage();
        page.setName(Component.literal("Extra Information"));
        addAllExtraInfoGroups(configBuilder, page);
        modOptions.addPage(page);
    }

    public static void addAllExtraInfoGroups(ConfigBuilder b, OptionPageBuilder page) {
        ExtraInformationSettings s = SodiumChlorideExtraInformationClientMod.options().extraInformationSettings;
        int maxMargin = Math.max(Minecraft.getInstance().getWindow().getGuiScaledHeight(), 300);

        // 1. Local Time
        OptionGroupBuilder localTime = createEntryGroup(b, "Local Time", "local_time",
                Component.translatable("sodium-extra-information.options.local_time"),
                Component.translatable("sodium-extra-information.options.local_time.tooltip"),
                s.localTimeConfig, maxMargin);
        ResourceLocation localEnabled = id("local_time_enabled");
        localTime.addOption(b.createBooleanOption(id("local_time_12h"))
                .setName(Component.translatable("sodium-extra-information.options.local_time_12h"))
                .setTooltip(Component.translatable("sodium-extra-information.options.local_time_12h.tooltip"))
                .setStorageHandler(STORAGE)
                .setEnabledProvider(state -> state.readBooleanOption(localEnabled), localEnabled)
                .setDefaultValue(false)
                .setBinding(v -> s.localTimeConfig.use12HourFormat = v, () -> s.localTimeConfig.use12HourFormat));
        page.addOptionGroup(localTime);

        // 2. World Time
        page.addOptionGroup(createEntryGroup(b, "World Time", "world_time",
                Component.translatable("sodium-extra-information.options.word_time"),
                Component.translatable("sodium-extra-information.options.word_time.tooltip"),
                s.worldTimeConfig, maxMargin));

        // 3. Session Time
        page.addOptionGroup(createEntryGroup(b, "Session Time", "session_time",
                Component.translatable("sodium-extra-information.options.session_time"),
                Component.translatable("sodium-extra-information.options.session_time.tooltip"),
                s.sessionTimeConfig, maxMargin));

        // 4. Memory Usage
        OptionGroupBuilder memGroup = createEntryGroup(b, "Memory Usage", "memory_usage",
                Component.translatable("sodium-extra-information.options.memory_usage"),
                Component.translatable("sodium-extra-information.options.memory_usage.tooltip"),
                s.memoryUsageConfig, maxMargin);
        ResourceLocation memEnabled = id("memory_usage_enabled");
        memGroup.addOption(b.createBooleanOption(id("memory_usage_extended"))
                .setName(Component.translatable("sodium-extra-information.options.memory_usage_extended"))
                .setTooltip(Component.translatable("sodium-extra-information.options.memory_usage_extended.tooltip"))
                .setStorageHandler(STORAGE)
                .setEnabledProvider(state -> state.readBooleanOption(memEnabled), memEnabled)
                .setDefaultValue(false)
                .setBinding(v -> s.memoryUsageConfig.showMemoryUsageExtended = v, () -> s.memoryUsageConfig.showMemoryUsageExtended));
        page.addOptionGroup(memGroup);

        // 5. Total Entities
        page.addOptionGroup(createEntryGroup(b, "Total Entities", "total_entities",
                Component.translatable("sodium-extra-information.options.show_total_entity_count"),
                Component.translatable("sodium-extra-information.options.show_total_entity_count.tooltip"),
                s.totalEntityCountConfig, maxMargin));

        // 6. Rendered Entities
        page.addOptionGroup(createEntryGroup(b, "Rendered Entities", "rendered_entities",
                Component.translatable("sodium-extra-information.options.shows_rendered_entities"),
                Component.translatable("sodium-extra-information.options.shows_rendered_entities.tooltip"),
                s.renderedEntitiesConfig, maxMargin));

        // 7. Light Level
        OptionGroupBuilder lightGroup = createEntryGroup(b, "Light Level", "light_level",
                Component.literal("Show Light Level"),
                Component.literal("Displays the current light level at the player's feet"),
                s.lightLevelConfig, maxMargin);
        ResourceLocation lightEnabled = id("light_level_enabled");
        lightGroup.addOption(b.createBooleanOption(id("light_level_split"))
                .setName(Component.literal("Split Sky & Block Light"))
                .setTooltip(Component.literal("Shows both Sky and Block light separately instead of the combined maximum"))
                .setStorageHandler(STORAGE)
                .setEnabledProvider(state -> state.readBooleanOption(lightEnabled), lightEnabled)
                .setDefaultValue(false)
                .setBinding(v -> s.lightLevelConfig.showSkyAndBlockSplit = v, () -> s.lightLevelConfig.showSkyAndBlockSplit));
        page.addOptionGroup(lightGroup);
    }

    private static OptionGroupBuilder createEntryGroup(
            ConfigBuilder b,
            String groupTitle,
            String prefix,
            Component toggleName,
            Component toggleTooltip,
            OverlayEntryConfig cfg,
            int maxMargin
    ) {
        OptionGroupBuilder group = b.createOptionGroup().setName(Component.literal(groupTitle));
        ResourceLocation enabledId = id(prefix + "_enabled");
        ResourceLocation highlightId = id(prefix + "_highlight");

        group.addOption(b.createBooleanOption(enabledId)
                .setName(toggleName)
                .setTooltip(toggleTooltip)
                .setStorageHandler(STORAGE)
                .setDefaultValue(false)
                .setBinding(v -> cfg.enabled = v, () -> cfg.enabled));

        group.addOption(b.createEnumOption(id(prefix + "_align_x"), AlignX.class)
                .setName(Component.literal("Horizontal Alignment"))
                .setTooltip(Component.literal("Horizontal screen anchor for this overlay"))
                .setElementNameProvider(e -> Component.literal(e.name()))
                .setStorageHandler(STORAGE)
                .setEnabledProvider(state -> state.readBooleanOption(enabledId), enabledId)
                .setDefaultValue(AlignX.LEFT)
                .setBinding(v -> cfg.alignX = v, () -> cfg.alignX));

        group.addOption(b.createEnumOption(id(prefix + "_align_y"), AlignY.class)
                .setName(Component.literal("Vertical Alignment"))
                .setTooltip(Component.literal("Vertical screen anchor for this overlay"))
                .setElementNameProvider(e -> Component.literal(e.name()))
                .setStorageHandler(STORAGE)
                .setEnabledProvider(state -> state.readBooleanOption(enabledId), enabledId)
                .setDefaultValue(AlignY.TOP)
                .setBinding(v -> cfg.alignY = v, () -> cfg.alignY));

        group.addOption(b.createIntegerOption(id(prefix + "_margin_x"))
                .setName(Component.literal("Horizontal Margin"))
                .setTooltip(Component.literal("Horizontal distance from the screen edge in pixels"))
                .setValueFormatter(v -> Component.literal(v + "px"))
                .setRange(0, maxMargin, 1)
                .setStorageHandler(STORAGE)
                .setEnabledProvider(state -> state.readBooleanOption(enabledId), enabledId)
                .setDefaultValue(12)
                .setBinding(v -> cfg.marginX = v, () -> cfg.marginX));

        group.addOption(b.createIntegerOption(id(prefix + "_margin_y"))
                .setName(Component.literal("Vertical Margin"))
                .setTooltip(Component.literal("Vertical distance from the screen edge in pixels"))
                .setValueFormatter(v -> Component.literal(v + "px"))
                .setRange(0, maxMargin, 1)
                .setStorageHandler(STORAGE)
                .setEnabledProvider(state -> state.readBooleanOption(enabledId), enabledId)
                .setDefaultValue(cfg.marginY)
                .setBinding(v -> cfg.marginY = v, () -> cfg.marginY));

        group.addOption(b.createIntegerOption(id(prefix + "_transparency"))
                .setName(Component.literal("Transparency"))
                .setTooltip(Component.literal("Text transparency percentage (0% = fully opaque)"))
                .setValueFormatter(v -> Component.literal(v + "%"))
                .setRange(0, 90, 5)
                .setStorageHandler(STORAGE)
                .setEnabledProvider(state -> state.readBooleanOption(enabledId), enabledId)
                .setDefaultValue(0)
                .setBinding(v -> cfg.transparency = v, () -> cfg.transparency));
        group.addOption(b.createBooleanOption(highlightId)
                .setName(Component.literal("Color & Light on Change"))
                .setTooltip(Component.literal("Briefly flashes the highlight color whenever the displayed value changes"))
                .setStorageHandler(STORAGE)
                .setEnabledProvider(state -> state.readBooleanOption(enabledId), enabledId)
                .setDefaultValue(false)
                .setBinding(v -> cfg.highlightOnChange = v, () -> cfg.highlightOnChange));
        if (isChlorideLoaded()) {
            ChlorideSaltyHelper.addColorOptions(b, group, prefix, cfg, enabledId, highlightId, STORAGE);
        }
        return group;
    }
    private static boolean isChlorideLoaded() {
        try {
            Class.forName("me.srrapero720.chloride.Chloride");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("sodiumchloridextrainformation", path);
    }
}