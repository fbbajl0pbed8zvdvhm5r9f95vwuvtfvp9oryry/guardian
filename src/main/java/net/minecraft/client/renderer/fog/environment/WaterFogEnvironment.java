package net.minecraft.client.renderer.fog.environment;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.FogType;

@Environment(EnvType.CLIENT)
public class WaterFogEnvironment extends FogEnvironment {
    @Override
    public void setupFog(FogData fogData, Camera camera, ClientLevel clientLevel, float f, DeltaTracker deltaTracker) {
        fogData.environmentalStart = -8.0F;
        fogData.environmentalEnd = camera.attributeProbe().getValue(EnvironmentAttributes.WATER_FOG_RADIUS, deltaTracker.getGameTimeDeltaPartialTick(false));
        if (camera.entity() instanceof LocalPlayer localPlayer) {
            fogData.environmentalEnd = fogData.environmentalEnd * Math.max(0.25F, localPlayer.getWaterVision());
        }

        fogData.skyEnd = fogData.environmentalEnd;
        fogData.cloudEnd = fogData.environmentalEnd;
    }

    @Override
    public boolean isApplicable(@Nullable FogType fogType, Entity entity) {
        return fogType == FogType.WATER;
    }

    @Override
    public int getBaseColor(ClientLevel clientLevel, Camera camera, int i, float f) {
        return camera.attributeProbe().getValue(EnvironmentAttributes.WATER_FOG_COLOR, f);
    }
}

