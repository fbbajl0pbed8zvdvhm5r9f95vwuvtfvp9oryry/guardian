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
        double d = MathHelper.m_23874002(f, playerEntity.prevX, playerEntity.x);
        double e = MathHelper.m_23874002(f, playerEntity.prevY, playerEntity.y);
        double g = MathHelper.m_23874002(f, playerEntity.prevZ, playerEntity.z);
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
        GlStateManager.blendFunc(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.lineWidth(2.0F);
        GlStateManager.disableBoundTexture();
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
                    if (Block.isFaceFull(blockState.getCollisionShape(blockView, blockPos), Direction.WEST)) {
                        Tessellator tessellator = Tessellator.getInstance();
                        BufferBuilder bufferBuilder = tessellator.getBuffer();
                        bufferBuilder.begin(5, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder.vertex(h, i, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder.vertex(h, i, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder.vertex(h, m, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder.vertex(h, m, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        tessellator.end();
                    }

                    if (Block.isFaceFull(blockState.getCollisionShape(blockView, blockPos), Direction.SOUTH)) {
                        Tessellator tessellator2 = Tessellator.getInstance();
                        BufferBuilder bufferBuilder2 = tessellator2.getBuffer();
                        bufferBuilder2.begin(5, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder2.vertex(h, m, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder2.vertex(h, i, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder2.vertex(k, m, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder2.vertex(k, i, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        tessellator2.end();
                    }

                    if (Block.isFaceFull(blockState.getCollisionShape(blockView, blockPos), Direction.EAST)) {
                        Tessellator tessellator3 = Tessellator.getInstance();
                        BufferBuilder bufferBuilder3 = tessellator3.getBuffer();
                        bufferBuilder3.begin(5, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder3.vertex(k, i, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder3.vertex(k, i, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder3.vertex(k, m, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder3.vertex(k, m, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        tessellator3.end();
                    }

                    if (Block.isFaceFull(blockState.getCollisionShape(blockView, blockPos), Direction.NORTH)) {
                        Tessellator tessellator4 = Tessellator.getInstance();
                        BufferBuilder bufferBuilder4 = tessellator4.getBuffer();
                        bufferBuilder4.begin(5, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder4.vertex(k, m, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder4.vertex(k, i, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder4.vertex(h, m, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder4.vertex(h, i, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        tessellator4.end();
                    }

                    if (Block.isFaceFull(blockState.getCollisionShape(blockView, blockPos), Direction.DOWN)) {
                        Tessellator tessellator5 = Tessellator.getInstance();
                        BufferBuilder bufferBuilder5 = tessellator5.getBuffer();
                        bufferBuilder5.begin(5, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder5.vertex(h, i, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder5.vertex(k, i, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder5.vertex(h, i, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder5.vertex(k, i, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        tessellator5.end();
                    }

                    if (Block.isFaceFull(blockState.getCollisionShape(blockView, blockPos), Direction.UP)) {
                        Tessellator tessellator6 = Tessellator.getInstance();
                        BufferBuilder bufferBuilder6 = tessellator6.getBuffer();
                        bufferBuilder6.begin(5, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder6.vertex(h, m, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder6.vertex(h, m, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder6.vertex(k, m, j).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                        bufferBuilder6.vertex(k, m, n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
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

