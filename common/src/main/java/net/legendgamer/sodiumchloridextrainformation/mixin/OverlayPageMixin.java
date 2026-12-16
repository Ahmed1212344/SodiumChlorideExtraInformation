package net.legendgamer.sodiumchloridextrainformation.mixin;

import me.srrapero720.chloride.impl.sodium.pages.OverlayPage;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.OptionPageBuilder;
import net.legendgamer.sodiumchloridextrainformation.client.SodiumChlorideExtraInformationConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = OverlayPage.class, remap = false)
public class OverlayPageMixin {

    @Inject(method = "build", at = @At("RETURN"))
    private static void addExtraInfoOptions(ConfigBuilder b, CallbackInfoReturnable<OptionPageBuilder> cir) {
        OptionPageBuilder page = cir.getReturnValue();
        if (page != null) {
            SodiumChlorideExtraInformationConfig.addAllExtraInfoGroups(b, page);
        }
    }
}