package net.minecraft.client.render.debug;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public class CollisionRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private double lastUpdateTime = Double.MIN_VALUE;
    private List<VoxelShape> collisions = Collections.emptyList();

    public CollisionRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(float f, long l) {
        PlayerEntity playerEntity = this.minecraft.player;
        double d = Utils.getTimeNanos();
        if (d - this.lastUpdateTime > 1.0E8) {
            this.lastUpdateTime = d;
            this.collisions = playerEntity.world.getCollisions(playerEntity, playerEntity.getShape().expand(6.0)).collect(Collectors.toList());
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
        GlStateManager.m_16290917(2.0F);
        GlStateManager.disableTexture();
        GlStateManager.depthMask(false);

        for (VoxelShape voxelShape : this.collisions) {
            WorldRenderer.m_50931160(voxelShape, -e, -g, -h, 1.0F, 1.0F, 1.0F, 1.0F);
        }

        GlStateManager.depthMask(true);
        GlStateManager.enableTexture();
        GlStateManager.disableBlend();
    }
}

