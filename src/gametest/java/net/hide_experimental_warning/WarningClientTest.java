package net.hide_experimental_warning;

import com.mojang.serialization.Lifecycle;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import net.minecraft.server.WorldStem;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.storage.LevelDataAndDimensions;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.level.storage.WorldData;

import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;

public final class WarningClientTest implements FabricClientGameTest {
    public static int loaded;
    public static int backups;

    @Override
    public void runTest(ClientGameTestContext context) {
        context.runOnClient(client -> {
            check(!FabricLoader.getInstance().isModLoaded("collective"), "Collective must be absent");
            AtomicInteger created = new AtomicInteger();
            for (Lifecycle lifecycle : new Lifecycle[]{Lifecycle.stable(), Lifecycle.experimental(), Lifecycle.deprecated(1)}) {
                for (boolean skip : new boolean[]{false, true}) {
                    int before = created.get();
                    // Null Minecraft deliberately fails if a confirmation dialog is attempted.
                    WorldOpenFlows.confirmWorldCreation(null, null, lifecycle, created::incrementAndGet, skip);
                    check(created.get() == before + 1, "Creation must continue exactly once");
                }
            }
            for (boolean experimental : new boolean[]{false, true}) {
                LevelSummary summary = new LevelSummary(null, null, "test", false, false, false,
                        experimental, Path.of("test-icon.png"));
                check(!summary.isExperimental(), "Experimental world-list indicator must be hidden");
            }
            try (var access = client.getLevelSource().createAccess("warning-branch-test")) {
                var method = WorldOpenFlows.class.getDeclaredMethod("openWorldCheckWorldStemCompatibility",
                        LevelStorageSource.LevelStorageAccess.class, WorldStem.class, PackRepository.class, Runnable.class);
                method.setAccessible(true);
                WorldOpenFlows flows = new WorldOpenFlows(client, null);
                for (Lifecycle lifecycle : new Lifecycle[]{Lifecycle.stable(), Lifecycle.experimental(), Lifecycle.deprecated(1)}) {
                    WorldData data = (WorldData) Proxy.newProxyInstance(WorldData.class.getClassLoader(),
                            new Class<?>[]{WorldData.class}, (proxy, called, args) -> {
                                if (called.getName().equals("worldGenSettingsLifecycle")) return lifecycle;
                                throw new AssertionError("Unexpected WorldData call: " + called);
                            });
                    for (boolean legacy : new boolean[]{false, true}) {
                        WorldOptions options = new WorldOptions(0, true, false) {
                            @Override public boolean isOldCustomizedWorld() { return legacy; }
                        };
                        WorldStem stem = new WorldStem(null, null, new net.minecraft.core.LayeredRegistryAccess<>(java.util.List.of(net.minecraft.server.RegistryLayer.values())),
                                new LevelDataAndDimensions.WorldDataAndGenSettings(data,
                                        new WorldGenSettings(options, null)));
                        loaded = backups = 0;
                        method.invoke(flows, access, stem, null, (Runnable) () -> {});
                        check(loaded == (legacy ? 0 : 1), "Unexpected load branch");
                        check(backups == (legacy ? 1 : 0), "Legacy backup protection must remain");
                        check(data.worldGenSettingsLifecycle() == lifecycle, "Stored lifecycle must remain unchanged");
                    }
                }
            } catch (ReflectiveOperationException | java.io.IOException error) {
                throw new AssertionError("Loading branch verification failed", error);
            }
        });
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
