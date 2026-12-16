package net.legendgamer.sodiumchloridextrainformation.mixin;

import me.srrapero720.chloride.ChlorideConfig;
import me.srrapero720.chloride.impl.Overlay;
import net.legendgamer.sodiumchloridextrainformation.client.SodiumChlorideExtraInformationClientMod;
import net.legendgamer.sodiumchloridextrainformation.options.SodiumChloridExtraInformationGameOptions;
import net.legendgamer.sodiumchloridextrainformation.options.SodiumChloridExtraInformationGameOptions.ExtraInformationSettings;
import net.legendgamer.sodiumchloridextrainformation.options.SodiumChloridExtraInformationGameOptions.OverlayEntryConfig;
import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Mixin(Gui.class)
public class HudRenderMixin {
    @Final
    @Shadow
    private Minecraft minecraft;

    @Unique
    private static final Map<String, String> LAST_VALUES = new HashMap<>();
    @Unique
    private static final Map<String, Long> CHANGE_TIMESTAMPS = new HashMap<>();

    @Inject(method = "render", at = @At("TAIL"))
    private void onRenderHud(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (this.minecraft.options.hideGui || this.minecraft.getDebugOverlay().showDebugScreen()) {
            return;
        }

        SodiumChloridExtraInformationGameOptions options = SodiumChlorideExtraInformationClientMod.options();
        if (options == null) {
            return;
        }

        ExtraInformationSettings s = options.extraInformationSettings;
        float scale = (float) ChlorideConfig.overlay.scale / 100.0F;
        double guiScale = this.minecraft.getWindow().getGuiScale();
        float pixel = (float) ((guiScale > 0.0D ? guiScale : 1.0D) * (double) scale);
        float availW = (float) graphics.guiWidth() / scale;
        float availH = (float) graphics.guiHeight() / scale;

        graphics.pose().pushPose();
        graphics.pose().scale(scale, scale, 1.0F);

        Map<String, Integer> stackOffsets = new HashMap<>();

        if (s.localTimeConfig.enabled) {
            String fmt = s.localTimeConfig.use12HourFormat ? "hh:mm a" : "HH:mm";
            String text = LocalDateTime.now().format(DateTimeFormatter.ofPattern(fmt));
            drawEntry(graphics, "local_time", s.localTimeConfig, text, pixel, availW, availH, stackOffsets);
        }

        if (s.worldTimeConfig.enabled && this.minecraft.level != null) {
            long currentDay = this.minecraft.level.getDayTime() / 24000L;
            String text = Component.translatable("sodium-extra-information.hud.word_time").getString() + ": " + currentDay;
            drawEntry(graphics, "world_time", s.worldTimeConfig, text, pixel, availW, availH, stackOffsets);
        }

        if (s.sessionTimeConfig.enabled) {
            long total = SodiumChlorideExtraInformationClientMod.getTotalTimePlayed();
            String text = (total / 3600) + "h " + ((total % 3600) / 60) + "m " + (total % 60) + "s";
            drawEntry(graphics, "session_time", s.sessionTimeConfig, text, pixel, availW, availH, stackOffsets);
        }

        if (s.memoryUsageConfig.enabled) {
            Runtime rt = Runtime.getRuntime();
            long used = rt.totalMemory() - rt.freeMemory();
            long max = rt.maxMemory();
            int pct = (int) ((double) used / max * 100);
            String text = s.memoryUsageConfig.showMemoryUsageExtended
                    ? pct + "% (" + (used / 1048576L) + "MB / " + (max / 1048576L) + "MB)"
                    : pct + "%";
            drawEntry(graphics, "memory_usage", s.memoryUsageConfig, text, pixel, availW, availH, stackOffsets);
        }

        if (s.totalEntityCountConfig.enabled && this.minecraft.level != null) {
            String text = Component.translatable("sodium-extra-information.hud.show_total_entity_count").getString()
                    + ": " + this.minecraft.level.getEntityCount();
            drawEntry(graphics, "total_entities", s.totalEntityCountConfig, text, pixel, availW, availH, stackOffsets);
        }

        if (s.renderedEntitiesConfig.enabled && this.minecraft.level != null) {
            String text = Component.translatable("sodium-extra-information.hud.shows_rendered_entities").getString()
                    + ": " + this.minecraft.levelRenderer.renderedEntities;
            drawEntry(graphics, "rendered_entities", s.renderedEntitiesConfig, text, pixel, availW, availH, stackOffsets);
        }

        if (s.lightLevelConfig.enabled && this.minecraft.level != null && this.minecraft.player != null) {
            BlockPos pos = this.minecraft.player.blockPosition();
            int sky = this.minecraft.level.getBrightness(LightLayer.SKY, pos);
            int block = this.minecraft.level.getBrightness(LightLayer.BLOCK, pos);
            String text = s.lightLevelConfig.showSkyAndBlockSplit
                    ? "Light: " + Math.max(sky, block) + " (Sky " + sky + " / Block " + block + ")"
                    : "Light: " + Math.max(sky, block);
            drawEntry(graphics, "light_level", s.lightLevelConfig, text, pixel, availW, availH, stackOffsets);
        }

        graphics.pose().popPose();
    }

    @Unique
    private void drawEntry(
            GuiGraphics graphics,
            String key,
            OverlayEntryConfig cfg,
            String text,
            float pixel,
            float availW,
            float availH,
            Map<String, Integer> stackOffsets
    ) {
        Font font = this.minecraft.font;
        long now = Util.getMillis();

        String prev = LAST_VALUES.put(key, text);
        if (prev != null && !Objects.equals(prev, text)) {
            CHANGE_TIMESTAMPS.put(key, now);
        }

        int rgb = cfg.parseBaseColor();
        if (cfg.highlightOnChange) {
            long changedAt = CHANGE_TIMESTAMPS.getOrDefault(key, 0L);
            long elapsed = now - changedAt;
            if (changedAt > 0L && elapsed < cfg.highlightDurationMs) {
                float progress = Mth.clamp((float) elapsed / (float) cfg.highlightDurationMs, 0.0F, 1.0F);
                rgb = lerpRgb(cfg.parseHighlightColor(), rgb, progress);
            }
        }

        float opacity = 1.0F - (float) cfg.transparency / 100.0F;
        int alpha = Mth.clamp((int) (opacity * 255.0F), 16, 255);
        int argb = (alpha << 24) | (rgb & 0xFFFFFF);

        String anchorKey = cfg.alignX + ":" + cfg.alignY + ":" + cfg.marginX + ":" + cfg.marginY;
        int lineIndex = stackOffsets.getOrDefault(anchorKey, 0);
        stackOffsets.put(anchorKey, lineIndex + 1);

        float mx = (float) cfg.marginX / pixel;
        float my = (float) cfg.marginY / pixel;
        int textW = font.width(text);
        int lineStep = font.lineHeight + 2;

        float x = switch (cfg.alignX) {
            case LEFT -> mx;
            case CENTER -> (availW - textW) / 2.0F;
            case RIGHT -> availW - textW - mx;
        };

        float y = switch (cfg.alignY) {
            case TOP -> my + (lineIndex * lineStep);
            case MIDDLE -> (availH - font.lineHeight) / 2.0F + (lineIndex * lineStep);
            case BOTTOM -> availH - font.lineHeight - my - (lineIndex * lineStep);
        };

        int drawX = Math.round(x);
        int drawY = Math.round(y);

        boolean drawBox = ChlorideConfig.overlay.contrast != Overlay.Contrast.NONE
                && ChlorideConfig.overlay.contrast != Overlay.Contrast.SHADOW;
        if (drawBox) {
            int bgAlpha = Mth.clamp((int) (opacity * 128.0F), 16, 128);
            graphics.fill(drawX - 2, drawY - 1, drawX + textW + 2, drawY + font.lineHeight + 1, bgAlpha << 24);
        }

        graphics.drawString(font, text, drawX, drawY, argb, ChlorideConfig.overlay.contrast == Overlay.Contrast.SHADOW);
    }

    @Unique
    private static int lerpRgb(int c1, int c2, float t) {
        int r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        int r = (int) Mth.lerp(t, r1, r2);
        int g = (int) Mth.lerp(t, g1, g2);
        int b = (int) Mth.lerp(t, b1, b2);
        return (r << 16) | (g << 8) | b;
    }
}