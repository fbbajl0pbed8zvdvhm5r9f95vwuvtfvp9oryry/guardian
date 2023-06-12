package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class SolidFaceRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;

    public SolidFaceRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, double camX, double camY, double camZ) {
        Matrix4f matrix4f = poseStack.last().pose();
        BlockGetter blockGetter = this.minecraft.player.level();
        BlockPos blockPos = BlockPos.containing(camX, camY, camZ);

        for (BlockPos blockPos2 : BlockPos.betweenClosed(blockPos.offset(-6, -6, -6), blockPos.offset(6, 6, 6))) {
            BlockState blockState = blockGetter.getBlockState(blockPos2);
            if (!blockState.is(Blocks.AIR)) {
                VoxelShape voxelShape = blockState.getShape(blockGetter, blockPos2);

                for (AABB aABB : voxelShape.toAabbs()) {
                    AABB aABB2 = aABB.move(blockPos2).inflate(0.002);
                    float f = (float)(aABB2.minX - camX);
                    float g = (float)(aABB2.minY - camY);
                    float h = (float)(aABB2.minZ - camZ);
                    float i = (float)(aABB2.maxX - camX);
                    float j = (float)(aABB2.maxY - camY);
                    float k = (float)(aABB2.maxZ - camZ);
                    float l = 1.0F;
                    float m = 0.0F;
                    float n = 0.0F;
                    float o = 0.5F;
                    if (blockState.isFaceSturdy(blockGetter, blockPos2, Direction.WEST)) {
                        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.debugFilledBox());
                        vertexConsumer.vertex(matrix4f, f, g, h).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        vertexConsumer.vertex(matrix4f, f, g, k).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        vertexConsumer.vertex(matrix4f, f, j, h).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        vertexConsumer.vertex(matrix4f, f, j, k).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    }

                    if (blockState.isFaceSturdy(blockGetter, blockPos2, Direction.SOUTH)) {
                        VertexConsumer vertexConsumer2 = buffer.getBuffer(RenderType.debugFilledBox());
                        vertexConsumer2.vertex(matrix4f, f, j, k).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        vertexConsumer2.vertex(matrix4f, f, g, k).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        vertexConsumer2.vertex(matrix4f, i, j, k).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        vertexConsumer2.vertex(matrix4f, i, g, k).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    }

                    if (blockState.isFaceSturdy(blockGetter, blockPos2, Direction.EAST)) {
                        VertexConsumer vertexConsumer3 = buffer.getBuffer(RenderType.debugFilledBox());
                        vertexConsumer3.vertex(matrix4f, i, g, k).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        vertexConsumer3.vertex(matrix4f, i, g, h).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        vertexConsumer3.vertex(matrix4f, i, j, k).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        vertexConsumer3.vertex(matrix4f, i, j, h).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    }

                    if (blockState.isFaceSturdy(blockGetter, blockPos2, Direction.NORTH)) {
                        VertexConsumer vertexConsumer4 = buffer.getBuffer(RenderType.debugFilledBox());
                        vertexConsumer4.vertex(matrix4f, i, j, h).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        vertexConsumer4.vertex(matrix4f, i, g, h).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        vertexConsumer4.vertex(matrix4f, f, j, h).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        vertexConsumer4.vertex(matrix4f, f, g, h).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    }

                    if (blockState.isFaceSturdy(blockGetter, blockPos2, Direction.DOWN)) {
                        VertexConsumer vertexConsumer5 = buffer.getBuffer(RenderType.debugFilledBox());
                        vertexConsumer5.vertex(matrix4f, f, g, h).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        vertexConsumer5.vertex(matrix4f, i, g, h).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        vertexConsumer5.vertex(matrix4f, f, g, k).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        vertexConsumer5.vertex(matrix4f, i, g, k).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    }

                    if (blockState.isFaceSturdy(blockGetter, blockPos2, Direction.UP)) {
                        VertexConsumer vertexConsumer6 = buffer.getBuffer(RenderType.debugFilledBox());
                        vertexConsumer6.vertex(matrix4f, f, j, h).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        vertexConsumer6.vertex(matrix4f, f, j, k).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        vertexConsumer6.vertex(matrix4f, i, j, h).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                        vertexConsumer6.vertex(matrix4f, i, j, k).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                    }
                }
            }
        }
    }
}

