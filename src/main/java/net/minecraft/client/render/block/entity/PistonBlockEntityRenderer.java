package net.minecraft.client.render.block.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.PistonBlock;
import net.minecraft.block.PistonHeadBlock;
import net.minecraft.block.entity.PistonBlockEntity;
import net.minecraft.block.enums.PistonType;
import net.minecraft.block.material.Material;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class PistonBlockEntityRenderer extends BlockEntityRenderer {
    private final BlockRenderManager renderManager = MinecraftClient.getInstance().getBlockRenderManager();

    public void render(PistonBlockEntity var1, double var2, double var4, double var6, float var8, int var9) {
        BlockPos var10 = var1.getPos();
        BlockState var11 = var1.getPushedBlock();
        Block var12 = var11.getBlock();
        if (var12.getMaterial() != Material.AIR && !(var1.getAmountExtended(var8) >= 1.0F)) {
            Tessellator var13 = Tessellator.getInstance();
            BufferBuilder var14 = var13.getBuffer();
            this.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
            DiffuseLighting.disable();
            GlStateManager.blendFunc(770, 771);
            GlStateManager.enableBlend();
            GlStateManager.disableCull();
            if (MinecraftClient.isAmbientOcclusionEnabled()) {
                GlStateManager.shadeModel(7425);
            } else {
                GlStateManager.shadeModel(7424);
            }

            var14.method_21806();
            var14.method_21802(VertexFormats.BLOCK);
            var14.offset(
                (float)var2 - var10.getX() + var1.getRenderOffsetX(var8),
                (float)var4 - var10.getY() + var1.getRenderOffsetY(var8),
                (float)var6 - var10.getZ() + var1.getRenderOffsetZ(var8)
            );
            var14.method_21803(1.0F, 1.0F, 1.0F);
            World var15 = this.getWorld();
            if (var12 == Blocks.PISTON_HEAD && var1.getAmountExtended(var8) < 0.5F) {
                var11 = var11.with(PistonHeadBlock.SHORT, true);
                this.renderManager.getModelRenderer().render(var15, this.renderManager.getModel(var11, var15, var10), var11, var10, var14, true);
            } else if (var1.isSource() && !var1.isExtending()) {
                PistonType var16 = var12 == Blocks.STICKY_PISTON ? PistonType.STICKY : PistonType.DEFAULT;
                BlockState var17 = Blocks.PISTON_HEAD
                    .getDefaultState()
                    .with(PistonHeadBlock.TYPE, var16)
                    .with(PistonHeadBlock.FACING, var11.get(PistonBlock.DIRECTION));
                var17 = var17.with(PistonHeadBlock.SHORT, var1.getAmountExtended(var8) >= 0.5F);
                this.renderManager.getModelRenderer().render(var15, this.renderManager.getModel(var17, var15, var10), var17, var10, var14, true);
                var14.offset((float)var2 - var10.getX(), (float)var4 - var10.getY(), (float)var6 - var10.getZ());
                var11.with(PistonBlock.EXTENDED, true);
                this.renderManager.getModelRenderer().render(var15, this.renderManager.getModel(var11, var15, var10), var11, var10, var14, true);
            } else {
                this.renderManager.getModelRenderer().render(var15, this.renderManager.getModel(var11, var15, var10), var11, var10, var14, false);
            }

            var14.offset(0.0, 0.0, 0.0);
            var13.method_9927();
            DiffuseLighting.enableNormally();
        }
    }
}

