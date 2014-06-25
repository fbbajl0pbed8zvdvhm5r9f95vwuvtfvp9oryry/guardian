package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class FallingBlockRenderer extends EntityRenderer {
    public FallingBlockRenderer(EntityRenderDispatcher var1) {
        super(var1);
        this.shadowSize = 0.5F;
    }

    public void render(FallingBlockEntity var1, double var2, double var4, double var6, float var8, float var9) {
        World var10 = var1.getWorld();
        Block var11 = var1.getBlock();
        BlockPos var12 = new BlockPos(var1);
        int var13 = var12.getX();
        int var14 = var12.getY();
        int var15 = var12.getZ();
        if (var11 != null && var11 != var10.getBlock(var12)) {
            BlockRenderDispatcher var16 = Minecraft.getInstance().getBlockRenderDispatcher();
            GL11.glPushMatrix();
            GL11.glTranslatef((float)var2, (float)var4, (float)var6);
            this.bindTexture(var1);
            GlStateManager.disableLighting();
            if (var11.getRenderType() != -1) {
                BlockRenderer var17 = var16.getRenderer(var11, var1.metadata, null, null);
                if (!(var17 instanceof BlockModelRenderer)) {
                    GlStateManager.enableLighting();
                    GL11.glPopMatrix();
                    return;
                }

                BlockModelRenderer var18 = (BlockModelRenderer)var17;
                Tesselator var19 = Tesselator.INSTANCE;
                var19.begin();
                var19.format(DefaultVertexFormat.BLOCK);
                var19.offset(-var13 - 0.5F, -var14, -var15 - 0.5F);
                var18.setWorld(var10);
                var18.setRenderFaceAlways(true);
                var18.tesselateBlock(var11, var12);
                var18.setRenderFaceAlways(false);
                var19.offset(0.0, 0.0, 0.0);
                var19.end();
            }

            GlStateManager.enableLighting();
            GL11.glPopMatrix();
            super.render(var1, var2, var4, var6, var8, var9);
        }
    }

    protected Identifier getTextureLocation(FallingBlockEntity var1) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

