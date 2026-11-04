package net.hide_experimental_warning.mixin;

import com.mojang.serialization.Lifecycle;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import net.minecraft.world.level.storage.WorldData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(WorldOpenFlows.class)
abstract class WorldOpenFlowsMixin {
    // Change only the lifecycle used by the confirmation dialog, never saved world data.
    @ModifyVariable(method = "confirmWorldCreation", at = @At("HEAD"), argsOnly = true)
    private static Lifecycle hideExperimentalWarning$creationLifecycle(Lifecycle lifecycle) {
        return Lifecycle.stable();
    }

    // The old-customized-world check and all other backup/error checks remain vanilla.
    @Redirect(method = "openWorldCheckWorldStemCompatibility", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/storage/WorldData;worldGenSettingsLifecycle()Lcom/mojang/serialization/Lifecycle;"))
    private Lifecycle hideExperimentalWarning$loadingLifecycle(WorldData worldData) {
        return Lifecycle.stable();
    }
}
