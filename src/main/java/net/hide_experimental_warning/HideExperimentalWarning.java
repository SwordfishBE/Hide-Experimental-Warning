package net.hide_experimental_warning;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;

public final class HideExperimentalWarning implements ModInitializer {
    public static final String MOD_ID = "hide_experimental_warning";

    @Override
    public void onInitialize() {
        String version = FabricLoader.getInstance().getModContainer(MOD_ID)
                .orElseThrow().getMetadata().getVersion().getFriendlyString();
        LoggerFactory.getLogger(MOD_ID).info(
                "[Hide Experimental Warning] Mod initialized. Version: {}", version);
    }
}
