package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.PistonBaseBlock;
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class MovingBlockRenderer extends BlockEntityRenderer {
    private final BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderDispatcher();

    public void render(MovingBlockEntity var1, double var2, double var4, double var6, float var8) {
        BlockPos var9 = var1.getPos();
        BlockState var10 = var1.getMovedState();
        Block var11 = var10.getBlock();
        if (var11.getMaterial() != Material.AIR && !(var1.getProgress(var8) >= 1.0F)) {
            Tesselator var12 = Tesselator.getInstance();
            BufferBuilder var13 = var12.getBuffer();
            this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            Lighting.turnOff();
            GlStateManager.blendFunc(770, 771);
            GlStateManager.enableBlend();
            GlStateManager.disableCull();
            if (Minecraft.isAmbientOcclusionEnabled()) {
                GlStateManager.shadeModel(7425);
            } else {
                GlStateManager.shadeModel(7424);
            }

            var13.begin();
            var13.format(DefaultVertexFormat.BLOCK);
            var13.offset(
                (float)var2 - var9.getX() + var1.getRenderOffsetX(var8),
                (float)var4 - var9.getY() + var1.getRenderOffsetY(var8),
                (float)var6 - var9.getZ() + var1.getRenderOffsetZ(var8)
            );
            var13.color(1.0F, 1.0F, 1.0F);
            World var14 = this.getWorld();
            if (var11 == Blocks.PISTON_HEAD && var1.getProgress(var8) < 0.5F) {
                BlockModelRenderer var18 = (BlockModelRenderer)this.blockRenderDispatcher.getRenderer(var10, var14, var9);
                var18.setWorld(var14);
                var18.tesselateBlock(var10, var9, var13);
            } else if (var1.isSource() && !var1.isExtending()) {
                BlockModelRenderer var17 = (BlockModelRenderer)this.blockRenderDispatcher
                    .getRenderer(Blocks.PISTON_HEAD.getStateFromMetadata(var10.getBlock().getMetadataFromState(var10)), var14, var9);
                var17.setWorld(var14);
                var17.tesselateBlock(Blocks.PISTON_HEAD.defaultState(), var9, var13);
                var13.offset((float)var2 - var9.getX(), (float)var4 - var9.getY(), (float)var6 - var9.getZ());
                BlockModelRenderer var16 = (BlockModelRenderer)this.blockRenderDispatcher.getRenderer(var10.set(PistonBaseBlock.EXTENDED, true), var14, var9);
                var16.tesselateBlock(var10, var9, var13);
            } else {
                BlockModelRenderer var15 = (BlockModelRenderer)this.blockRenderDispatcher.getRenderer(var10, var14, var9);
                var15.setWorld(var14);
                var15.setRenderFaceAlways(true);
                var15.tesselateBlock(var10, var9, var13);
                var15.setRenderFaceAlways(false);
            }

            var13.offset(0.0, 0.0, 0.0);
            var12.end();
            Lighting.turnOn();
        }
    }
}

