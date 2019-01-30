package net.minecraft.client.render.debug;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;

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
            this.collisions = playerEntity.world
                .getCollisions(playerEntity, playerEntity.getShape().expand(6.0), Collections.emptySet())
                .collect(Collectors.toList());
        }

        double e = MathHelper.m_23874002(f, playerEntity.prevX, playerEntity.x);
        double g = MathHelper.m_23874002(f, playerEntity.prevY, playerEntity.y);
        double h = MathHelper.m_23874002(f, playerEntity.prevZ, playerEntity.z);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.lineWidth(2.0F);
        GlStateManager.disableBoundTexture();
        GlStateManager.depthMask(false);

        for (VoxelShape voxelShape : this.collisions) {
            WorldRenderer.m_50931160(voxelShape, -e, -g, -h, 1.0F, 1.0F, 1.0F, 1.0F);
        }

        GlStateManager.depthMask(true);
        GlStateManager.enableBoundTexture();
        GlStateManager.disableBlend();
    }
}

