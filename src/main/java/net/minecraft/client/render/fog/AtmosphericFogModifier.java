package net.minecraft.client.render.fog;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.biome.Biome;

@Environment(EnvType.CLIENT)
public class AtmosphericFogModifier extends StandardFogModifier {
    private static final int field_60795 = 8;
    private static final float field_60587 = -160.0F;
    private static final float field_60588 = -256.0F;
    private float fogMultiplier;

    @Override
    public void applyStartEndModifier(FogData data, Camera camera, ClientWorld clientWorld, float f, RenderTickCounter renderTickCounter) {
        BlockPos blockPos = camera.getBlockPos();
        Biome biome = clientWorld.getBiome(blockPos).value();
        float g = renderTickCounter.getDynamicDeltaTicks();
        boolean bl = biome.hasPrecipitation();
        float h = MathHelper.clamp((clientWorld.getLightingProvider().get(LightType.SKY).getLightLevel(blockPos) - 8.0F) / 7.0F, 0.0F, 1.0F);
        float i = clientWorld.getRainGradient(renderTickCounter.getTickProgress(false)) * h * (bl ? 1.0F : 0.5F);
        this.fogMultiplier = this.fogMultiplier + (i - this.fogMultiplier) * g * 0.2F;
        data.environmentalStart = this.fogMultiplier * -160.0F;
        data.environmentalEnd = 1024.0F + -256.0F * this.fogMultiplier;
        data.skyEnd = f;
        data.cloudEnd = MinecraftClient.getInstance().options.getCloudRenderDistance().getValue() * 16;
    }

    @Override
    public boolean shouldApply(@Nullable CameraSubmersionType submersionType, Entity cameraEntity) {
        return submersionType == CameraSubmersionType.ATMOSPHERIC;
    }
}

