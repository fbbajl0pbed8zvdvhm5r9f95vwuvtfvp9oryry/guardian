package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.PistonBaseBlock;
import net.minecraft.block.PistonHeadBlock;
import net.minecraft.block.PistonHeadBlock__Type;
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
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

    public void render(MovingBlockEntity var1, double var2, double var4, double var6, float var8, int var9) {
        BlockPos var10 = var1.getPos();
        BlockState var11 = var1.getMovedState();
        Block var12 = var11.getBlock();
        if (var12.getMaterial() != Material.AIR && !(var1.getProgress(var8) >= 1.0F)) {
            Tesselator var13 = Tesselator.getInstance();
            BufferBuilder var14 = var13.getBuffer();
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

            var14.begin();
            var14.format(DefaultVertexFormat.BLOCK);
            var14.offset(
                (float)var2 - var10.getX() + var1.getRenderOffsetX(var8),
                (float)var4 - var10.getY() + var1.getRenderOffsetY(var8),
                (float)var6 - var10.getZ() + var1.getRenderOffsetZ(var8)
            );
            var14.color(1.0F, 1.0F, 1.0F);
            World var15 = this.getWorld();
            if (var12 == Blocks.PISTON_HEAD && var1.getProgress(var8) < 0.5F) {
                var11 = var11.set(PistonHeadBlock.SHORT, true);
                this.blockRenderDispatcher
                    .getModelRenderer()
                    .render(var15, this.blockRenderDispatcher.getModel(var11, var15, var10), var11, var10, var14, true);
            } else if (var1.isSource() && !var1.isExtending()) {
                PistonHeadBlock__Type var16 = var12 == Blocks.STICKY_PISTON ? PistonHeadBlock__Type.STICKY : PistonHeadBlock__Type.DEFAULT;
                BlockState var17 = Blocks.PISTON_HEAD
                    .defaultState()
                    .set(PistonHeadBlock.TYPE, var16)
                    .set(PistonHeadBlock.FACING, var11.get(PistonBaseBlock.FACING));
                var17 = var17.set(PistonHeadBlock.SHORT, var1.getProgress(var8) >= 0.5F);
                this.blockRenderDispatcher
                    .getModelRenderer()
                    .render(var15, this.blockRenderDispatcher.getModel(var17, var15, var10), var17, var10, var14, true);
                var14.offset((float)var2 - var10.getX(), (float)var4 - var10.getY(), (float)var6 - var10.getZ());
                var11.set(PistonBaseBlock.EXTENDED, true);
                this.blockRenderDispatcher
                    .getModelRenderer()
                    .render(var15, this.blockRenderDispatcher.getModel(var11, var15, var10), var11, var10, var14, true);
            } else {
                this.blockRenderDispatcher
                    .getModelRenderer()
                    .render(var15, this.blockRenderDispatcher.getModel(var11, var15, var10), var11, var10, var14, false);
            }

            var14.offset(0.0, 0.0, 0.0);
            var13.end();
            Lighting.turnOn();
        }
    }
}

