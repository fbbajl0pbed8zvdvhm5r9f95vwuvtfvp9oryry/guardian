package net.minecraft.client.render.debug;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
public class SkyLightRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;

    public SkyLightRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(float f, long l) {
        PlayerEntity playerEntity = this.minecraft.player;
        WorldView worldView = this.minecraft.world;
        double d = playerEntity.prevX + (playerEntity.x - playerEntity.prevX) * f;
        double e = playerEntity.prevY + (playerEntity.y - playerEntity.prevY) * f;
        double g = playerEntity.prevZ + (playerEntity.z - playerEntity.prevZ) * f;
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableTexture();
        BlockPos blockPos = new BlockPos(playerEntity.x, playerEntity.y, playerEntity.z);

        for (BlockPos blockPos2 : BlockPos.iterateRegion(blockPos.add(-5, -5, -5), blockPos.add(5, 5, 5))) {
            int i = worldView.getLight(LightType.SKY, blockPos2);
            float h = (15 - i) / 15.0F * 0.5F + 0.16F;
            int j = MathHelper.toRgb(h, 0.9F, 0.9F);
            if (i != 15) {
                DebugRenderer.renderText(String.valueOf(i), blockPos2.getX() + 0.5, blockPos2.getY() + 0.25, blockPos2.getZ() + 0.5, 1.0F, j);
            }
        }

        GlStateManager.enableTexture();
        GlStateManager.popMatrix();
    }
}

