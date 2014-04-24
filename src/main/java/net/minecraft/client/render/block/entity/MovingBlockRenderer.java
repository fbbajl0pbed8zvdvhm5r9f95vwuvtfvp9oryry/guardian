package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.PistonBaseBlock;
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class MovingBlockRenderer extends BlockEntityRenderer {
    private final BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderDispatcher();

    public void render(MovingBlockEntity var1, double var2, double var4, double var6, float var8) {
        Block var9 = var1.getMovedBlock();
        if (var9.getMaterial() != Material.AIR && !(var1.getProgress(var8) >= 1.0F)) {
            Tesselator var10 = Tesselator.INSTANCE;
            this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            Lighting.turnOff();
            GL11.glBlendFunc(770, 771);
            GL11.glEnable(3042);
            GL11.glDisable(2884);
            if (Minecraft.isAmbientOcclusionEnabled()) {
                GL11.glShadeModel(7425);
            } else {
                GL11.glShadeModel(7424);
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
            if (var9 == Blocks.PISTON_HEAD && var1.getProgress(var8) < 0.5F) {
                BlockModelRenderer var15 = (BlockModelRenderer)this.blockRenderDispatcher
                    .getRenderer(Blocks.PISTON_HEAD, this.getWorld().getBlockMetadata(var11), null, null);
                var15.setWorld(this.getWorld());
                var15.tesselateBlock(var9, var11);
            } else if (var1.isSource() && !var1.isExtending()) {
                Blocks.PISTON_HEAD.setForcedSprite(((PistonBaseBlock)var9).getTopSprite());
                BlockModelRenderer var14 = (BlockModelRenderer)this.blockRenderDispatcher
                    .getRenderer(Blocks.PISTON_HEAD, this.getWorld().getBlockMetadata(var11), null, null);
                var14.setWorld(this.getWorld());
                var14.tesselateBlock(Blocks.PISTON_HEAD, var11);
                Blocks.PISTON_HEAD.clearForcedSprite();
                var10.offset((float)var2 - var11.getX(), (float)var4 - var11.getY(), (float)var6 - var11.getZ());
                BlockModelRenderer var13 = (BlockModelRenderer)this.blockRenderDispatcher
                    .getRenderer(Blocks.PISTON, this.getWorld().getBlockMetadata(var11) | 8, null, null);
                var13.tesselateBlock(var9, var11);
            } else {
                BlockModelRenderer var12 = (BlockModelRenderer)this.blockRenderDispatcher
                    .getRenderer(Blocks.PISTON, this.getWorld().getBlockMetadata(var11), null, null);
                var12.setWorld(this.getWorld());
                var12.setRenderFaceAlways(true);
                var12.tesselateBlock(var9, var11);
                var12.setRenderFaceAlways(false);
            }

            var10.offset(0.0, 0.0, 0.0);
            var10.end();
            Lighting.turnOn();
        }
    }
}

