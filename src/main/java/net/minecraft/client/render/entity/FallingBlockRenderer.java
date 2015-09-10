package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.model.BakedModel;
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
            this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            BlockState blockState = fallingBlockEntity.getBlock();
            Block block = blockState.getBlock();
            BlockPos blockPos = new BlockPos(fallingBlockEntity);
            World world = fallingBlockEntity.getWorld();
            if (blockState != world.getBlockState(blockPos) && blockState.getRenderType() != RenderType.INVISIBLE) {
                if (blockState.getRenderType() == RenderType.MODEL) {
                    GlStateManager.pushMatrix();
                    GlStateManager.translatef((float)d, (float)e, (float)f);
                    GlStateManager.disableLighting();
                    Tesselator tesselator = Tesselator.getInstance();
                    BufferBuilder bufferBuilder = tesselator.getBuffer();
                    bufferBuilder.begin(7, DefaultVertexFormat.BLOCK);
                    int i = blockPos.getX();
                    int j = blockPos.getY();
                    int k = blockPos.getZ();
                    bufferBuilder.offset(-i - 0.5F, -j, -k - 0.5F);
                    BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderDispatcher();
                    BakedModel bakedModel = blockRenderDispatcher.getModel(blockState, world, null);
                    blockRenderDispatcher.getModelRenderer().render(world, bakedModel, blockState, blockPos, bufferBuilder, false);
                    bufferBuilder.offset(0.0, 0.0, 0.0);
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

