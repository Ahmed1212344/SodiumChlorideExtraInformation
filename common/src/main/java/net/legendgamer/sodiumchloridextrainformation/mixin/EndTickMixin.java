package net.legendgamer.sodiumchloridextrainformation.mixin;

import net.legendgamer.sodiumchloridextrainformation.client.SodiumChlorideExtraInformationClientMod;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class EndTickMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void onEndTick(CallbackInfo ci) {
        sodiumExtraInformation$handleClientTick((Minecraft) (Object) this);
    }

    @Unique
    private void sodiumExtraInformation$handleClientTick(Minecraft client) {
        if (client.level != null && !SodiumChlorideExtraInformationClientMod.SESSION_MANAGER.isInSession()) {
            SodiumChlorideExtraInformationClientMod.SESSION_MANAGER.startSession();
        } else if (client.level == null && SodiumChlorideExtraInformationClientMod.SESSION_MANAGER.isInSession()) {
            SodiumChlorideExtraInformationClientMod.SESSION_MANAGER.endSession();
            SodiumChlorideExtraInformationClientMod.SESSION_MANAGER.resetSession();
        }

        if (SodiumChlorideExtraInformationClientMod.SESSION_MANAGER.isInSession()) {
            if (client.isPaused()) {
                if (!SodiumChlorideExtraInformationClientMod.SESSION_MANAGER.isPaused()) {
                    SodiumChlorideExtraInformationClientMod.SESSION_MANAGER.pauseSession();
                }
            } else {
                if (SodiumChlorideExtraInformationClientMod.SESSION_MANAGER.isPaused()) {
                    SodiumChlorideExtraInformationClientMod.SESSION_MANAGER.resumeSession();
                } else {
                    SodiumChlorideExtraInformationClientMod.SESSION_MANAGER.updateSessionTime();
                }
            }
        }
    }
}
