package net.hide_experimental_warning.testmixin;

import net.hide_experimental_warning.WarningClientTest;

import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Captures the real branch selected by vanilla, before resource-pack IO or dialogs. */
@Mixin(WorldOpenFlows.class)
abstract class LoadingBoundaryMixin {
    @Inject(method = "openWorldLoadBundledResourcePack", at = @At("HEAD"), cancellable = true)
    private void captureLoad(CallbackInfo ci) {
        WarningClientTest.loaded++;
        ci.cancel();
    }

    @Inject(method = "askForBackup", at = @At("HEAD"), cancellable = true)
    private void captureBackup(CallbackInfo ci) {
        WarningClientTest.backups++;
        ci.cancel();
    }
}
