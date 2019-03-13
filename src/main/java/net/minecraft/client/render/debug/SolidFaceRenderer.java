package net.minecraft.client.render.debug;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;

@Environment(EnvType.CLIENT)
public class SolidFaceRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;

    public SolidFaceRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(long l) {
        Camera camera = this.minecraft.gameRenderer.m_96156592();
        double d = camera.m_10610650().x;
        double e = camera.m_10610650().y;
        double f = camera.m_10610650().z;
        BlockView blockView = this.minecraft.player.world;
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
        BlockPos blockPos = new BlockPos(camera.m_10610650());

        for (BlockPos blockPos2 : BlockPos.iterateRegion(blockPos.add(-6, -6, -6), blockPos.add(6, 6, 6))) {
            BlockState blockState = blockView.getBlockState(blockPos2);
            if (blockState.getBlock() != Blocks.AIR) {
                VoxelShape voxelShape = blockState.m_61086433(blockView, blockPos2);

                for (Box box : voxelShape.getBoundingBoxes()) {
                    Box box2 = box.move(blockPos2).expand(0.002).moved(-d, -e, -f);
                    double g = box2.minX;
                    double h = box2.minY;
                    double i = box2.minZ;
                    double j = box2.maxX;
                    double k = box2.maxY;
                    double m = box2.maxZ;
                    float n = 1.0F;
                    float o = 0.0F;
                    float p = 0.0F;
                    float q = 0.5F;
                    if (Block.isFaceFull(blockState.getCollisionShape(blockView, blockPos2), Direction.WEST)) {
                        Tessellator tessellator = Tessellator.getInstance();
                        BufferBuilder bufferBuilder = tessellator.getBuffer();
                        bufferBuilder.begin(5, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder.vertex(g, h, i).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder.vertex(g, h, m).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder.vertex(g, k, i).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder.vertex(g, k, m).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        tessellator.end();
                    }

                    if (Block.isFaceFull(blockState.getCollisionShape(blockView, blockPos2), Direction.SOUTH)) {
                        Tessellator tessellator2 = Tessellator.getInstance();
                        BufferBuilder bufferBuilder2 = tessellator2.getBuffer();
                        bufferBuilder2.begin(5, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder2.vertex(g, k, m).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder2.vertex(g, h, m).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder2.vertex(j, k, m).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder2.vertex(j, h, m).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        tessellator2.end();
                    }

                    if (Block.isFaceFull(blockState.getCollisionShape(blockView, blockPos2), Direction.EAST)) {
                        Tessellator tessellator3 = Tessellator.getInstance();
                        BufferBuilder bufferBuilder3 = tessellator3.getBuffer();
                        bufferBuilder3.begin(5, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder3.vertex(j, h, m).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder3.vertex(j, h, i).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder3.vertex(j, k, m).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder3.vertex(j, k, i).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        tessellator3.end();
                    }

                    if (Block.isFaceFull(blockState.getCollisionShape(blockView, blockPos2), Direction.NORTH)) {
                        Tessellator tessellator4 = Tessellator.getInstance();
                        BufferBuilder bufferBuilder4 = tessellator4.getBuffer();
                        bufferBuilder4.begin(5, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder4.vertex(j, k, i).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder4.vertex(j, h, i).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder4.vertex(g, k, i).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder4.vertex(g, h, i).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        tessellator4.end();
                    }

                    if (Block.isFaceFull(blockState.getCollisionShape(blockView, blockPos2), Direction.DOWN)) {
                        Tessellator tessellator5 = Tessellator.getInstance();
                        BufferBuilder bufferBuilder5 = tessellator5.getBuffer();
                        bufferBuilder5.begin(5, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder5.vertex(g, h, i).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder5.vertex(j, h, i).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder5.vertex(g, h, m).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder5.vertex(j, h, m).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        tessellator5.end();
                    }

                    if (Block.isFaceFull(blockState.getCollisionShape(blockView, blockPos2), Direction.UP)) {
                        Tessellator tessellator6 = Tessellator.getInstance();
                        BufferBuilder bufferBuilder6 = tessellator6.getBuffer();
                        bufferBuilder6.begin(5, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder6.vertex(g, k, i).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder6.vertex(g, k, m).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder6.vertex(j, k, i).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder6.vertex(j, k, m).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        tessellator6.end();
                    }
                }
            }
        }

        GlStateManager.depthMask(true);
        GlStateManager.enableBoundTexture();
        GlStateManager.disableBlend();
    }
}

