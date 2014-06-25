package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class MovingBlockRenderer extends BlockEntityRenderer {
    private final BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderDispatcher();

    public void render(MovingBlockEntity var1, double var2, double var4, double var6, float var8) {
        Block var9 = var1.getMovedBlock();
        if (var9.getMaterial() != Material.AIR && !(var1.getProgress(var8) >= 1.0F)) {
            Tesselator var10 = Tesselator.INSTANCE;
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

            var10.begin();
            var10.format(DefaultVertexFormat.BLOCK);
            BlockPos var11 = var1.getPos();
            var10.offset(
                (float)var2 - var11.getX() + var1.getRenderOffsetX(var8),
                (float)var4 - var11.getY() + var1.getRenderOffsetY(var8),
                (float)var6 - var11.getZ() + var1.getRenderOffsetZ(var8)
            );
            var10.color(1.0F, 1.0F, 1.0F);
            World var12 = this.getWorld();
            if (var9 == Blocks.PISTON_HEAD && var1.getProgress(var8) < 0.5F) {
                BlockModelRenderer var16 = (BlockModelRenderer)this.blockRenderDispatcher.getRenderer(var9, var12.getBlockMetadata(var11), var12, var11);
                var16.setWorld(var12);
                var16.tesselateBlock(var9, var11);
            } else if (var1.isSource() && !var1.isExtending()) {
                BlockModelRenderer var15 = (BlockModelRenderer)this.blockRenderDispatcher
                    .getRenderer(Blocks.PISTON_HEAD, var12.getBlockMetadata(var11), var12, var11);
                var15.setWorld(var12);
                var15.tesselateBlock(Blocks.PISTON_HEAD, var11);
                var10.offset((float)var2 - var11.getX(), (float)var4 - var11.getY(), (float)var6 - var11.getZ());
                BlockModelRenderer var14 = (BlockModelRenderer)this.blockRenderDispatcher.getRenderer(var9, var12.getBlockMetadata(var11) | 8, var12, var11);
                var14.tesselateBlock(var9, var11);
            } else {
                BlockModelRenderer var13 = (BlockModelRenderer)this.blockRenderDispatcher.getRenderer(var9, var12.getBlockMetadata(var11), var12, var11);
                var13.setWorld(var12);
                var13.setRenderFaceAlways(true);
                var13.tesselateBlock(var9, var11);
                var13.setRenderFaceAlways(false);
            }

            var10.offset(0.0, 0.0, 0.0);
            var10.end();
            Lighting.turnOn();
        }
    }
}

