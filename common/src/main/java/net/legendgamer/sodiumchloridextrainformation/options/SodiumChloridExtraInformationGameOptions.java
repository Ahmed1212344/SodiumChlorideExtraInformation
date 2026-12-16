package net.legendgamer.sodiumchloridextrainformation.options;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.caffeinemc.mods.sodium.client.services.PlatformRuntimeInformation;
import net.legendgamer.sodiumchloridextrainformation.client.SodiumChlorideExtraInformationClientMod;

import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class SodiumChloridExtraInformationGameOptions {
    public final ExtraInformationSettings extraInformationSettings = new ExtraInformationSettings();
    private static final String DEFAULT_FILE_NAME = SodiumChlorideExtraInformationClientMod.MOD_ID + ".json";
    private static final Gson GSON = new GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .setPrettyPrinting()
            .excludeFieldsWithModifiers(Modifier.PRIVATE)
            .create();
    private Path configPath;

    public enum AlignX { LEFT, CENTER, RIGHT }
    public enum AlignY { TOP, MIDDLE, BOTTOM }

    public static SodiumChloridExtraInformationGameOptions load() {
        Path path = PlatformRuntimeInformation.getInstance()
                .getConfigDirectory()
                .resolve(SodiumChlorideExtraInformationClientMod.MOD_ID)
                .resolve(DEFAULT_FILE_NAME);
        SodiumChloridExtraInformationGameOptions config;

        if (Files.exists(path)) {
            try (FileReader reader = new FileReader(path.toFile())) {
                config = GSON.fromJson(reader, SodiumChloridExtraInformationGameOptions.class);
            } catch (IOException e) {
                throw new RuntimeException("Could not parse config", e);
            }
        } else {
            config = new SodiumChloridExtraInformationGameOptions();
        }

        if (config == null) {
            config = new SodiumChloridExtraInformationGameOptions();
        }
        config.configPath = path;

        if (!config.extraInformationSettings.localTimeConfig.validateTimeFormat(config.extraInformationSettings.localTimeConfig.localTimeFormat)) {
            config.extraInformationSettings.localTimeConfig.localTimeFormat = "HH:mm:ss";
        }

        try {
            config.writeChanges();
        } catch (IOException e) {
            throw new RuntimeException("Couldn't update config", e);
        }

        return config;
    }

    public void writeChanges() throws IOException {
        Path dir = this.configPath.getParent();
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        } else if (!Files.isDirectory(dir)) {
            throw new IOException("Not a directory: " + dir);
        }
        Files.writeString(this.configPath, GSON.toJson(this));
    }

    public static class OverlayEntryConfig {
        public boolean enabled = false;
        public String colorHex = "#FFFFFF";
        public AlignX alignX = AlignX.LEFT;
        public AlignY alignY = AlignY.TOP;
        public int marginX = 12;
        public int marginY = 36;
        public int transparency = 0;
        public boolean highlightOnChange = false;
        public String highlightColorHex = "#55FF55";
        public int highlightDurationMs = 1500;

        public OverlayEntryConfig() {}

        public OverlayEntryConfig(int defaultMarginY) {
            this.marginY = defaultMarginY;
        }

        public int parseBaseColor() {
            return parseHex(this.colorHex, 0xFFFFFF);
        }

        public int parseHighlightColor() {
            return parseHex(this.highlightColorHex, 0x55FF55);
        }

        public static int parseHex(String hex, int fallback) {
            if (hex == null || hex.isBlank()) return fallback;
            String clean = hex.trim().replace("#", "");
            if (clean.length() != 6) return fallback;
            try {
                return Integer.parseInt(clean, 16) & 0xFFFFFF;
            } catch (NumberFormatException e) {
                return fallback;
            }
        }
    }

    public static class ExtraInformationSettings {
        public LocalTimeConfig localTimeConfig = new LocalTimeConfig();
        public WorldTimeConfig worldTimeConfig = new WorldTimeConfig();
        public SessionTimeConfig sessionTimeConfig = new SessionTimeConfig();
        public MemoryUsageConfig memoryUsageConfig = new MemoryUsageConfig();
        public TotalEntityCountConfig totalEntityCountConfig = new TotalEntityCountConfig();
        public RenderedEntitiesConfig renderedEntitiesConfig = new RenderedEntitiesConfig();
        public LightLevelConfig lightLevelConfig = new LightLevelConfig();

        public static class LocalTimeConfig extends OverlayEntryConfig {
            public boolean use12HourFormat = false;
            public String localTimeFormat = "HH:mm";

            public LocalTimeConfig() { super(36); }

            private boolean validateTimeFormat(String format) {
                try {
                    DateTimeFormatter.ofPattern(format);
                    return true;
                } catch (IllegalArgumentException | DateTimeParseException e) {
                    return false;
                }
            }
        }

        public static class WorldTimeConfig extends OverlayEntryConfig {
            public WorldTimeConfig() { super(48); }
        }

        public static class SessionTimeConfig extends OverlayEntryConfig {
            public SessionTimeConfig() { super(60); }
        }

        public static class MemoryUsageConfig extends OverlayEntryConfig {
            public boolean showMemoryUsageExtended = false;
            public MemoryUsageConfig() { super(72); }
        }

        public static class TotalEntityCountConfig extends OverlayEntryConfig {
            public TotalEntityCountConfig() { super(84); }
        }

        public static class RenderedEntitiesConfig extends OverlayEntryConfig {
            public RenderedEntitiesConfig() { super(96); }
        }

        public static class LightLevelConfig extends OverlayEntryConfig {
            public boolean showSkyAndBlockSplit = false;
            public LightLevelConfig() { super(108); }
        }
    }
}
