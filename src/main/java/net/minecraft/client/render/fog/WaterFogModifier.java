package net.minecraft.client.render.fog;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class WaterFogModifier extends FogModifier {
    private static final int field_60592 = 96;

    @Override
    public void applyStartEndModifier(FogData data, Camera camera, ClientWorld clientWorld, float f, RenderTickCounter renderTickCounter) {
        data.environmentalStart = -8.0F;
        data.environmentalEnd = 96.0F;
        if (camera.getFocusedEntity() instanceof ClientPlayerEntity clientPlayerEntity) {
            data.environmentalEnd = data.environmentalEnd * Math.max(0.25F, clientPlayerEntity.getUnderwaterVisibility());
            float g = (float)camera.method_75304()
                .method_75042(registryEntry -> registryEntry.isIn(BiomeTags.HAS_CLOSER_WATER_FOG) ? new Vec3d(0.85, 0.0, 0.0) : new Vec3d(1.0, 0.0, 0.0))
                .x;
            data.environmentalEnd *= g;
        }

        data.skyEnd = data.environmentalEnd;
        data.cloudEnd = data.environmentalEnd;
    }

    @Override
    public boolean shouldApply(@Nullable CameraSubmersionType submersionType, Entity cameraEntity) {
        return submersionType == CameraSubmersionType.WATER;
    }

    @Override
    public int getFogColor(ClientWorld world, Camera camera, int viewDistance, float skyDarkness) {
        Vec3d vec3d = camera.method_75304().method_75042(registryEntry -> Vec3d.unpackRgb(registryEntry.value().getWaterFogColor()));
        return ColorHelper.fromFloats(1.0F, (float)vec3d.x, (float)vec3d.y, (float)vec3d.z);
    }
}

