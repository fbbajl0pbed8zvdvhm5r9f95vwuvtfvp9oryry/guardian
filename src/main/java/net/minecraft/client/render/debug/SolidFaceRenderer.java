package net.minecraft.client.render.debug;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.FaceShape;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;

@Environment(EnvType.CLIENT)
public class SolidFaceRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;

    public SolidFaceRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(float f, long l) {
        PlayerEntity playerEntity = this.minecraft.player;
        double d = playerEntity.prevX + (playerEntity.x - playerEntity.prevX) * f;
        double e = playerEntity.prevY + (playerEntity.y - playerEntity.prevY) * f;
        double g = playerEntity.prevZ + (playerEntity.z - playerEntity.prevZ) * f;
        BlockView blockView = this.minecraft.player.world;
        Iterable<BlockPos> iterable = BlockPos.iterateRegion(
            MathHelper.floor(playerEntity.x - 6.0),
            MathHelper.floor(playerEntity.y - 6.0),
            MathHelper.floor(playerEntity.z - 6.0),
            MathHelper.floor(playerEntity.x + 6.0),
            MathHelper.floor(playerEntity.y + 6.0),
            MathHelper.floor(playerEntity.z + 6.0)
        );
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

        for (BlockPos blockPos : iterable) {
            BlockState blockState = blockView.getBlockState(blockPos);
            if (blockState.getBlock() != Blocks.AIR) {
                VoxelShape voxelShape = blockState.getShape(blockView, blockPos);

                for (Box box : voxelShape.getBoundingBoxes()) {
                    Box box2 = box.move(blockPos).expand(0.002).moved(-d, -e, -g);
                    double h = box2.minX;
                    double i = box2.minY;
                    double j = box2.minZ;
                    double k = box2.maxX;
                    double m = box2.maxY;
                    double n = box2.maxZ;
                    float o = 1.0F;
                    float p = 0.0F;
                    float q = 0.0F;
                    float r = 0.5F;
                    if (blockState.getFaceShape(blockView, blockPos, Direction.WEST) == FaceShape.SOLID) {
                        Tesselator tesselator = Tesselator.getInstance();
                        BufferBuilder bufferBuilder = tesselator.getBuffer();
                        bufferBuilder.begin(5, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder.vertex(h, i, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder.vertex(h, i, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder.vertex(h, m, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder.vertex(h, m, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        tesselator.end();
                    }

                    if (blockState.getFaceShape(blockView, blockPos, Direction.SOUTH) == FaceShape.SOLID) {
                        Tesselator tesselator2 = Tesselator.getInstance();
                        BufferBuilder bufferBuilder2 = tesselator2.getBuffer();
                        bufferBuilder2.begin(5, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder2.vertex(h, m, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder2.vertex(h, i, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder2.vertex(k, m, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder2.vertex(k, i, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        tesselator2.end();
                    }

                    if (blockState.getFaceShape(blockView, blockPos, Direction.EAST) == FaceShape.SOLID) {
                        Tesselator tesselator3 = Tesselator.getInstance();
                        BufferBuilder bufferBuilder3 = tesselator3.getBuffer();
                        bufferBuilder3.begin(5, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder3.vertex(k, i, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder3.vertex(k, i, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder3.vertex(k, m, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder3.vertex(k, m, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        tesselator3.end();
                    }

                    if (blockState.getFaceShape(blockView, blockPos, Direction.NORTH) == FaceShape.SOLID) {
                        Tesselator tesselator4 = Tesselator.getInstance();
                        BufferBuilder bufferBuilder4 = tesselator4.getBuffer();
                        bufferBuilder4.begin(5, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder4.vertex(k, m, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder4.vertex(k, i, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder4.vertex(h, m, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder4.vertex(h, i, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        tesselator4.end();
                    }

                    if (blockState.getFaceShape(blockView, blockPos, Direction.DOWN) == FaceShape.SOLID) {
                        Tesselator tesselator5 = Tesselator.getInstance();
                        BufferBuilder bufferBuilder5 = tesselator5.getBuffer();
                        bufferBuilder5.begin(5, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder5.vertex(h, i, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder5.vertex(k, i, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder5.vertex(h, i, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder5.vertex(k, i, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        tesselator5.end();
                    }

                    if (blockState.getFaceShape(blockView, blockPos, Direction.UP) == FaceShape.SOLID) {
                        Tesselator tesselator6 = Tesselator.getInstance();
                        BufferBuilder bufferBuilder6 = tesselator6.getBuffer();
                        bufferBuilder6.begin(5, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder6.vertex(h, m, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder6.vertex(h, m, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder6.vertex(k, m, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder6.vertex(k, m, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        tesselator6.end();
                    }
                }
            }
        }

        GlStateManager.depthMask(true);
        GlStateManager.enableTexture();
        GlStateManager.disableBlend();
    }
}

