package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class FallingBlockRenderer extends EntityRenderer<FallingBlockEntity> {
    public FallingBlockRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
        this.shadowSize = 0.5F;
    }

    public void render(FallingBlockEntity fallingBlockEntity, double d, double e, double f, float g, float h) {
        if (fallingBlockEntity.getBlock() != null) {
            BlockState blockState = fallingBlockEntity.getBlock();
            if (blockState.getRenderType() == RenderType.MODEL) {
                World world = fallingBlockEntity.getWorld();
                BlockPos blockPos = new BlockPos(fallingBlockEntity);
                if (blockState != world.getBlockState(blockPos) && blockState.getRenderType() != RenderType.INVISIBLE) {
                    this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
                    GlStateManager.pushMatrix();
                    GlStateManager.disableLighting();
                    Tesselator tesselator = Tesselator.getInstance();
                    BufferBuilder bufferBuilder = tesselator.getBuffer();
                    bufferBuilder.begin(7, DefaultVertexFormat.BLOCK);
                    GlStateManager.translatef(
                        (float)(d - fallingBlockEntity.x), (float)(e - fallingBlockEntity.getStartPos().getY()), (float)(f - fallingBlockEntity.z)
                    );
                    BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderDispatcher();
                    blockRenderDispatcher.getModelRenderer()
                        .render(world, blockRenderDispatcher.getModel(blockState), blockState, fallingBlockEntity.getStartPos(), bufferBuilder, false);
                    tesselator.end();
                    GlStateManager.enableLighting();
                    GlStateManager.popMatrix();
                    super.render(fallingBlockEntity, d, e, f, g, h);
                }
            }
        }
    }

    protected Identifier getTextureLocation(FallingBlockEntity fallingBlockEntity) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

