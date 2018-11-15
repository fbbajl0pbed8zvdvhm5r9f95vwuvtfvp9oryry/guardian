package net.minecraft.client.render.debug;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.HeightMap;

@Environment(EnvType.CLIENT)
public class HeightMapRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;

    public HeightMapRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(float f, long l) {
        PlayerEntity playerEntity = this.minecraft.player;
        WorldAccess worldAccess = this.minecraft.world;
        double d = MathHelper.m_23874002(f, playerEntity.prevX, playerEntity.x);
        double e = MathHelper.m_23874002(f, playerEntity.prevY, playerEntity.y);
        double g = MathHelper.m_23874002(f, playerEntity.prevZ, playerEntity.z);
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableBoundTexture();
        BlockPos blockPos = new BlockPos(playerEntity.x, 0.0, playerEntity.z);
        Iterable<BlockPos> iterable = BlockPos.iterateRegion(blockPos.add(-40, 0, -40), blockPos.add(40, 0, 40));
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(5, DefaultVertexFormat.POSITION_COLOR);

        for (BlockPos blockPos2 : iterable) {
            int i = worldAccess.getHeight(HeightMap.Type.WORLD_SURFACE_WORLDGEN, blockPos2.getX(), blockPos2.getZ());
            if (worldAccess.getBlockState(blockPos2.add(0, i, 0).down()).isAir()) {
                WorldRenderer.addVerticesForShape(
                    bufferBuilder,
                    blockPos2.getX() + 0.25F - d,
                    i - e,
                    blockPos2.getZ() + 0.25F - g,
                    blockPos2.getX() + 0.75F - d,
                    i + 0.09375 - e,
                    blockPos2.getZ() + 0.75F - g,
                    0.0F,
                    0.0F,
                    1.0F,
                    0.5F
                );
            } else {
                WorldRenderer.addVerticesForShape(
                    bufferBuilder,
                    blockPos2.getX() + 0.25F - d,
                    i - e,
                    blockPos2.getZ() + 0.25F - g,
                    blockPos2.getX() + 0.75F - d,
                    i + 0.09375 - e,
                    blockPos2.getZ() + 0.75F - g,
                    0.0F,
                    1.0F,
                    0.0F,
                    0.5F
                );
            }
        }

        tessellator.end();
        GlStateManager.enableBoundTexture();
        GlStateManager.popMatrix();
    }
}

