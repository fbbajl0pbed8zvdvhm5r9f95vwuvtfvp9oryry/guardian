package net.minecraft.client.renderer.fog.environment;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class WaterFogEnvironment extends FogEnvironment {
    private static final int WATER_FOG_DISTANCE = 96;

    @Override
    public void setupFog(FogData fogData, Camera camera, ClientLevel clientLevel, float f, DeltaTracker deltaTracker) {
        fogData.environmentalStart = -8.0F;
        fogData.environmentalEnd = 96.0F;
        if (camera.entity() instanceof LocalPlayer localPlayer) {
            fogData.environmentalEnd = fogData.environmentalEnd * Math.max(0.25F, localPlayer.getWaterVision());
            float g = (float)camera.cubicBiomeSampler()
                .sampleVec3(holder -> holder.is(BiomeTags.HAS_CLOSER_WATER_FOG) ? new Vec3(0.85, 0.0, 0.0) : new Vec3(1.0, 0.0, 0.0))
                .x;
            fogData.environmentalEnd *= g;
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
        Vec3 vec3 = camera.cubicBiomeSampler().sampleVec3(holder -> Vec3.fromRGB24(holder.value().getWaterFogColor()));
        return ARGB.colorFromFloat(1.0F, (float)vec3.x, (float)vec3.y, (float)vec3.z);
    }
}

