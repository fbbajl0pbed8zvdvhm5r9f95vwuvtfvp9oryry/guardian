package net.minecraft.client.render.debug;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public class CollisionRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private double lastUpdateTime = Double.MIN_VALUE;
    private VoxelShape collisions = VoxelShapes.empty();

    public CollisionRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(float f, long l) {
        PlayerEntity playerEntity = this.minecraft.player;
        double d = Utils.getTimeNanos();
        if (d - this.lastUpdateTime > 1.0E8) {
            this.lastUpdateTime = d;
            this.collisions = playerEntity.world.getCollisions(playerEntity, playerEntity.getShape().expand(6.0));
        }

        double e = playerEntity.prevX + (playerEntity.x - playerEntity.prevX) * f;
        double g = playerEntity.prevY + (playerEntity.y - playerEntity.prevY) * f;
        double h = playerEntity.prevZ + (playerEntity.z - playerEntity.prevZ) * f;
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.lineWidth(2.0F);
        GlStateManager.disableTexture();
        GlStateManager.depthMask(false);
        WorldRenderer.m_50931160(this.collisions, -e, -g, -h, 1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.depthMask(true);
        GlStateManager.enableTexture();
        GlStateManager.disableBlend();
    }
}

