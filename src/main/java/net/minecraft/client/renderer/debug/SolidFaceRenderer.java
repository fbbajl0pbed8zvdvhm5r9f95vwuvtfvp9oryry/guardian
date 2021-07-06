package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

@Environment(EnvType.CLIENT)
public class SolidFaceRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;

    public SolidFaceRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, double camX, double camY, double camZ) {
        BlockGetter blockGetter = this.minecraft.player.level;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.lineWidth(2.0F);
        RenderSystem.disableTexture();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BlockPos blockPos = new BlockPos(camX, camY, camZ);

        for (BlockPos blockPos2 : BlockPos.betweenClosed(blockPos.offset(-6, -6, -6), blockPos.offset(6, 6, 6))) {
            BlockState blockState = blockGetter.getBlockState(blockPos2);
            if (!blockState.is(Blocks.AIR)) {
                VoxelShape voxelShape = blockState.getShape(blockGetter, blockPos2);

                for (AABB aABB : voxelShape.toAabbs()) {
                    AABB aABB2 = aABB.move(blockPos2).inflate(0.002).move(-camX, -camY, -camZ);
                    double d = aABB2.minX;
                    double e = aABB2.minY;
                    double f = aABB2.minZ;
                    double g = aABB2.maxX;
                    double h = aABB2.maxY;
                    double i = aABB2.maxZ;
                    float j = 1.0F;
                    float k = 0.0F;
                    float l = 0.0F;
                    float m = 0.5F;
                    if (blockState.isFaceSturdy(blockGetter, blockPos2, Direction.WEST)) {
                        Tesselator tesselator = Tesselator.getInstance();
                        BufferBuilder bufferBuilder = tesselator.getBuilder();
                        bufferBuilder.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder.vertex(d, e, f).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        bufferBuilder.vertex(d, e, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        bufferBuilder.vertex(d, h, f).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        bufferBuilder.vertex(d, h, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        tesselator.end();
                    }

                    if (blockState.isFaceSturdy(blockGetter, blockPos2, Direction.SOUTH)) {
                        Tesselator tesselator2 = Tesselator.getInstance();
                        BufferBuilder bufferBuilder2 = tesselator2.getBuilder();
                        bufferBuilder2.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder2.vertex(d, h, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        bufferBuilder2.vertex(d, e, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        bufferBuilder2.vertex(g, h, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        bufferBuilder2.vertex(g, e, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        tesselator2.end();
                    }

                    if (blockState.isFaceSturdy(blockGetter, blockPos2, Direction.EAST)) {
                        Tesselator tesselator3 = Tesselator.getInstance();
                        BufferBuilder bufferBuilder3 = tesselator3.getBuilder();
                        bufferBuilder3.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder3.vertex(g, e, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        bufferBuilder3.vertex(g, e, f).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        bufferBuilder3.vertex(g, h, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        bufferBuilder3.vertex(g, h, f).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        tesselator3.end();
                    }

                    if (blockState.isFaceSturdy(blockGetter, blockPos2, Direction.NORTH)) {
                        Tesselator tesselator4 = Tesselator.getInstance();
                        BufferBuilder bufferBuilder4 = tesselator4.getBuilder();
                        bufferBuilder4.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder4.vertex(g, h, f).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        bufferBuilder4.vertex(g, e, f).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        bufferBuilder4.vertex(d, h, f).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        bufferBuilder4.vertex(d, e, f).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        tesselator4.end();
                    }

                    if (blockState.isFaceSturdy(blockGetter, blockPos2, Direction.DOWN)) {
                        Tesselator tesselator5 = Tesselator.getInstance();
                        BufferBuilder bufferBuilder5 = tesselator5.getBuilder();
                        bufferBuilder5.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder5.vertex(d, e, f).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        bufferBuilder5.vertex(g, e, f).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        bufferBuilder5.vertex(d, e, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        bufferBuilder5.vertex(g, e, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        tesselator5.end();
                    }

                    if (blockState.isFaceSturdy(blockGetter, blockPos2, Direction.UP)) {
                        Tesselator tesselator6 = Tesselator.getInstance();
                        BufferBuilder bufferBuilder6 = tesselator6.getBuilder();
                        bufferBuilder6.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder6.vertex(d, h, f).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        bufferBuilder6.vertex(d, h, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        bufferBuilder6.vertex(g, h, f).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        bufferBuilder6.vertex(g, h, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        tesselator6.end();
                    }
                }
            }
        }

        RenderSystem.depthMask(true);
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }
}

