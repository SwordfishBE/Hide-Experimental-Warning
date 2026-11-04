package net.hide_experimental_warning.mixin;

import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelSummary.class)
abstract class LevelSummaryMixin {
    @Inject(method = "isExperimental", at = @At("HEAD"), cancellable = true)
    private void hideExperimentalWarning$hideIndicator(CallbackInfoReturnable<Boolean> result) {
        result.setReturnValue(false);
    }
}
