package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Iterator;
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

    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, double d, double e, double f) {
        BlockGetter blockGetter = this.minecraft.player.level;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.lineWidth(2.0F);
        RenderSystem.disableTexture();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BlockPos blockPos = new BlockPos(d, e, f);
        Iterator var11 = BlockPos.betweenClosed(blockPos.offset(-6, -6, -6), blockPos.offset(6, 6, 6)).iterator();

        while(true) {
            BlockPos blockPos2;
            BlockState blockState;
            do {
                if (!var11.hasNext()) {
                    RenderSystem.depthMask(true);
                    RenderSystem.enableTexture();
                    RenderSystem.disableBlend();
                    return;
                }

                blockPos2 = (BlockPos)var11.next();
                blockState = blockGetter.getBlockState(blockPos2);
            } while(blockState.is(Blocks.AIR));

            VoxelShape voxelShape = blockState.getShape(blockGetter, blockPos2);
            Iterator var15 = voxelShape.toAabbs().iterator();

            while(var15.hasNext()) {
                AABB aABB = (AABB)var15.next();
                AABB aABB2 = aABB.move(blockPos2).inflate(0.002).move(-d, -e, -f);
                double g = aABB2.minX;
                double h = aABB2.minY;
                double i = aABB2.minZ;
                double j = aABB2.maxX;
                double k = aABB2.maxY;
                double l = aABB2.maxZ;
                float m = 1.0F;
                float n = 0.0F;
                float o = 0.0F;
                float p = 0.5F;
                Tesselator tesselator6;
                BufferBuilder bufferBuilder6;
                if (blockState.isFaceSturdy(blockGetter, blockPos2, Direction.WEST)) {
                    tesselator6 = Tesselator.getInstance();
                    bufferBuilder6 = tesselator6.getBuilder();
                    bufferBuilder6.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
                    bufferBuilder6.vertex(g, h, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    bufferBuilder6.vertex(g, h, l).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    bufferBuilder6.vertex(g, k, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    bufferBuilder6.vertex(g, k, l).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    tesselator6.end();
                }

                if (blockState.isFaceSturdy(blockGetter, blockPos2, Direction.SOUTH)) {
                    tesselator6 = Tesselator.getInstance();
                    bufferBuilder6 = tesselator6.getBuilder();
                    bufferBuilder6.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
                    bufferBuilder6.vertex(g, k, l).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    bufferBuilder6.vertex(g, h, l).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    bufferBuilder6.vertex(j, k, l).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    bufferBuilder6.vertex(j, h, l).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    tesselator6.end();
                }

                if (blockState.isFaceSturdy(blockGetter, blockPos2, Direction.EAST)) {
                    tesselator6 = Tesselator.getInstance();
                    bufferBuilder6 = tesselator6.getBuilder();
                    bufferBuilder6.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
                    bufferBuilder6.vertex(j, h, l).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    bufferBuilder6.vertex(j, h, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    bufferBuilder6.vertex(j, k, l).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    bufferBuilder6.vertex(j, k, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    tesselator6.end();
                }

                if (blockState.isFaceSturdy(blockGetter, blockPos2, Direction.NORTH)) {
                    tesselator6 = Tesselator.getInstance();
                    bufferBuilder6 = tesselator6.getBuilder();
                    bufferBuilder6.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
                    bufferBuilder6.vertex(j, k, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    bufferBuilder6.vertex(j, h, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    bufferBuilder6.vertex(g, k, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    bufferBuilder6.vertex(g, h, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    tesselator6.end();
                }

                if (blockState.isFaceSturdy(blockGetter, blockPos2, Direction.DOWN)) {
                    tesselator6 = Tesselator.getInstance();
                    bufferBuilder6 = tesselator6.getBuilder();
                    bufferBuilder6.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
                    bufferBuilder6.vertex(g, h, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    bufferBuilder6.vertex(j, h, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    bufferBuilder6.vertex(g, h, l).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    bufferBuilder6.vertex(j, h, l).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    tesselator6.end();
                }

                if (blockState.isFaceSturdy(blockGetter, blockPos2, Direction.UP)) {
                    tesselator6 = Tesselator.getInstance();
                    bufferBuilder6 = tesselator6.getBuilder();
                    bufferBuilder6.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
                    bufferBuilder6.vertex(g, k, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    bufferBuilder6.vertex(g, k, l).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    bufferBuilder6.vertex(j, k, i).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    bufferBuilder6.vertex(j, k, l).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    tesselator6.end();
                }
            }
        }
    }
}

