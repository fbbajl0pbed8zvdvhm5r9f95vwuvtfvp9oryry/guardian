package net.minecraft.client.render.entity;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.renderer.system.GlStateManager;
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
        BlockState blockState = fallingBlockEntity.getBlock();
        if (blockState.getRenderType() == RenderType.MODEL) {
            World world = fallingBlockEntity.getWorld();
            if (blockState != world.getBlockState(new BlockPos(fallingBlockEntity)) && blockState.getRenderType() != RenderType.INVISIBLE) {
                this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
                GlStateManager.m_55305366();
                GlStateManager.disableLighting();
                Tesselator tesselator = Tesselator.getInstance();
                BufferBuilder bufferBuilder = tesselator.getBuffer();
                if (this.solidRender) {
                    GlStateManager.enableColorMaterial();
                    GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(fallingBlockEntity));
                }

                bufferBuilder.begin(7, DefaultVertexFormat.BLOCK);
                BlockPos blockPos = new BlockPos(fallingBlockEntity.x, fallingBlockEntity.getShape().maxY, fallingBlockEntity.z);
                GlStateManager.m_36201038((float)(d - blockPos.getX() - 0.5), (float)(e - blockPos.getY()), (float)(f - blockPos.getZ() - 0.5));
                BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderDispatcher();
                blockRenderDispatcher.getModelRenderer()
                    .render(
                        world,
                        blockRenderDispatcher.getModel(blockState),
                        blockState,
                        blockPos,
                        bufferBuilder,
                        false,
                        new Random(),
                        blockState.getSeed(fallingBlockEntity.getStartPos())
                    );
                tesselator.end();
                if (this.solidRender) {
                    GlStateManager.tearDownSolidRenderingTextureCombine();
                    GlStateManager.disableColorMaterial();
                }

                GlStateManager.enableLighting();
                GlStateManager.m_23590488();
                super.render(fallingBlockEntity, d, e, f, g, h);
            }
        }
    }

    protected Identifier getTextureLocation(FallingBlockEntity fallingBlockEntity) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

