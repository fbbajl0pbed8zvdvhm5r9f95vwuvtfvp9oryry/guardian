package net.minecraft.client.gui.screens.worldselection;

import com.mojang.serialization.Lifecycle;
import java.util.function.BiFunction;
import java.util.function.UnaryOperator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.world.level.levelgen.WorldGenSettings;

@Environment(EnvType.CLIENT)
public record WorldCreationContext(WorldGenSettings worldGenSettings, Lifecycle worldSettingsStability, RegistryAccess.Frozen registryAccess, ReloadableServerResources dataPackResources) {
    public WorldCreationContext(WorldGenSettings worldGenSettings, Lifecycle lifecycle, RegistryAccess.Frozen frozen, ReloadableServerResources reloadableServerResources) {
        this.worldGenSettings = worldGenSettings;
        this.worldSettingsStability = lifecycle;
        this.registryAccess = frozen;
        this.dataPackResources = reloadableServerResources;
    }

    public WorldCreationContext withSettings(WorldGenSettings worldGenSettings) {
        return new WorldCreationContext(worldGenSettings, this.worldSettingsStability, this.registryAccess, this.dataPackResources);
    }

    public WorldCreationContext withSettings(SimpleUpdater simpleUpdater) {
        WorldGenSettings worldGenSettings = (WorldGenSettings)simpleUpdater.apply(this.worldGenSettings);
        return this.withSettings(worldGenSettings);
    }

    public WorldCreationContext withSettings(Updater updater) {
        WorldGenSettings worldGenSettings = (WorldGenSettings)updater.apply(this.registryAccess, this.worldGenSettings);
        return this.withSettings(worldGenSettings);
    }

    public WorldGenSettings worldGenSettings() {
        return this.worldGenSettings;
    }

    public Lifecycle worldSettingsStability() {
        return this.worldSettingsStability;
    }

    public RegistryAccess.Frozen registryAccess() {
        return this.registryAccess;
    }

    public ReloadableServerResources dataPackResources() {
        return this.dataPackResources;
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface SimpleUpdater extends UnaryOperator<WorldGenSettings> {
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface Updater extends BiFunction<RegistryAccess.Frozen, WorldGenSettings, WorldGenSettings> {
    }
}

