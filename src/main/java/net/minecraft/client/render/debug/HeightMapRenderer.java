package net.minecraft.client.render.debug;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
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
        double d = playerEntity.prevX + (playerEntity.x - playerEntity.prevX) * f;
        double e = playerEntity.prevY + (playerEntity.y - playerEntity.prevY) * f;
        double g = playerEntity.prevZ + (playerEntity.z - playerEntity.prevZ) * f;
        GlStateManager.m_55305366();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableTexture();
        BlockPos blockPos = new BlockPos(playerEntity.x, 0.0, playerEntity.z);
        Iterable<BlockPos> iterable = BlockPos.iterateRegion(blockPos.add(-40, 0, -40), blockPos.add(40, 0, 40));
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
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

        tesselator.end();
        GlStateManager.enableTexture();
        GlStateManager.m_23590488();
    }
}

