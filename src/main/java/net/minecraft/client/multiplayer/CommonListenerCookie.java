package net.minecraft.client.multiplayer;

import com.mojang.authlib.GameProfile;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.telemetry.WorldSessionTelemetryManager;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.flag.FeatureFlagSet;

@Environment(EnvType.CLIENT)
public record CommonListenerCookie(GameProfile localGameProfile, WorldSessionTelemetryManager telemetryManager, RegistryAccess.Frozen receivedRegistries, FeatureFlagSet enabledFeatures, @Nullable String serverBrand, @Nullable ServerData serverData, @Nullable Screen postDisconnectScreen) {
    public CommonListenerCookie(GameProfile gameProfile, WorldSessionTelemetryManager worldSessionTelemetryManager, RegistryAccess.Frozen frozen, FeatureFlagSet featureFlagSet, @Nullable String string, @Nullable ServerData serverData, @Nullable Screen screen) {
        this.localGameProfile = gameProfile;
        this.telemetryManager = worldSessionTelemetryManager;
        this.receivedRegistries = frozen;
        this.enabledFeatures = featureFlagSet;
        this.serverBrand = string;
        this.serverData = serverData;
        this.postDisconnectScreen = screen;
    }

    public GameProfile localGameProfile() {
        return this.localGameProfile;
    }

    public WorldSessionTelemetryManager telemetryManager() {
        return this.telemetryManager;
    }

    public RegistryAccess.Frozen receivedRegistries() {
        return this.receivedRegistries;
    }

    public FeatureFlagSet enabledFeatures() {
        return this.enabledFeatures;
    }

    @Nullable
    public String serverBrand() {
        return this.serverBrand;
    }

    @Nullable
    public ServerData serverData() {
        return this.serverData;
    }

    @Nullable
    public Screen postDisconnectScreen() {
        return this.postDisconnectScreen;
    }
}

