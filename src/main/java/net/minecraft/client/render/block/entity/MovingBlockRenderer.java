package net.minecraft.client.render.block.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.PistonBaseBlock;
import net.minecraft.block.PistonHeadBlock;
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.PistonType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class MovingBlockRenderer extends BlockEntityRenderer<MovingBlockEntity> {
    private final BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderDispatcher();

    public void render(MovingBlockEntity movingBlockEntity, double d, double e, double f, float g, int i) {
        BlockPos blockPos = movingBlockEntity.getPos().offset(movingBlockEntity.getMoveDirection().getOpposite());
        BlockState blockState = movingBlockEntity.getMovedState();
        if (!blockState.isAir() && !(movingBlockEntity.getProgress(g) >= 1.0F)) {
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBuffer();
            this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            Lighting.turnOff();
            GlStateManager.blendFactor(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            GlStateManager.enableBlend();
            GlStateManager.disableCull();
            if (Minecraft.isAmbientOcclusionEnabled()) {
                GlStateManager.shadeModel(7425);
            } else {
                GlStateManager.shadeModel(7424);
            }

            BlockModelRenderer.m_17600867();
            bufferBuilder.begin(7, DefaultVertexFormat.BLOCK);
            bufferBuilder.offset(
                d - blockPos.getX() + movingBlockEntity.getRenderOffsetX(g),
                e - blockPos.getY() + movingBlockEntity.getRenderOffsetY(g),
                f - blockPos.getZ() + movingBlockEntity.getRenderOffsetZ(g)
            );
            World world = this.getWorld();
            if (blockState.getBlock() == Blocks.PISTON_HEAD && movingBlockEntity.getProgress(g) <= 4.0F) {
                blockState = blockState.set(PistonHeadBlock.SHORT, true);
                this.renderBlock(blockPos, blockState, bufferBuilder, world, false);
            } else if (movingBlockEntity.isSource() && !movingBlockEntity.isExtending()) {
                PistonType pistonType = blockState.getBlock() == Blocks.STICKY_PISTON ? PistonType.STICKY : PistonType.NORMAL;
                BlockState blockState2 = Blocks.PISTON_HEAD
                    .defaultState()
                    .set(PistonHeadBlock.TYPE, pistonType)
                    .set(PistonHeadBlock.FACING, blockState.get(PistonBaseBlock.FACING));
                blockState2 = blockState2.set(PistonHeadBlock.SHORT, movingBlockEntity.getProgress(g) >= 0.5F);
                this.renderBlock(blockPos, blockState2, bufferBuilder, world, false);
                BlockPos blockPos2 = blockPos.offset(movingBlockEntity.getMoveDirection());
                bufferBuilder.offset(d - blockPos2.getX(), e - blockPos2.getY(), f - blockPos2.getZ());
                blockState = blockState.set(PistonBaseBlock.EXTENDED, true);
                this.renderBlock(blockPos2, blockState, bufferBuilder, world, true);
            } else {
                this.renderBlock(blockPos, blockState, bufferBuilder, world, false);
            }

            bufferBuilder.offset(0.0, 0.0, 0.0);
            tessellator.end();
            BlockModelRenderer.m_91452343();
            Lighting.turnOn();
        }
    }

    private boolean renderBlock(BlockPos blockPos, BlockState blockState, BufferBuilder bufferBuilder, World world, boolean bl) {
        return this.blockRenderDispatcher
            .getModelRenderer()
            .render(world, this.blockRenderDispatcher.getModel(blockState), blockState, blockPos, bufferBuilder, bl, new Random(), blockState.getSeed(blockPos));
    }
}

