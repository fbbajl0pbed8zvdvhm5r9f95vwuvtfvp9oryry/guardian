package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.Block;
import net.minecraft.block.DragonEggBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.block.BlockRenderer;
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
            GL11.glDisable(2896);
            if (!(var11 instanceof DragonEggBlock) && !(var11 instanceof AnvilBlock)) {
                if (var11.getRenderType() != -1) {
                    BlockRenderer var19 = var16.getRenderer(var11, var1.metadata, null, null);
                    var19.prepare(var11);
                    var19.tesselateFallingBlock(var11, var10, var12, var1.metadata);
                }
            } else {
                BlockModelRenderer var17 = (BlockModelRenderer)var16.getRenderer(var11, var1.metadata, null, null);
                Tesselator var18 = Tesselator.INSTANCE;
                var18.begin();
                var18.format(DefaultVertexFormat.BLOCK);
                var18.offset(-var13 - 0.5F, -var14, -var15 - 0.5F);
                var17.setWorld(var10);
                var17.tesselateBlock(var11, var12);
                var18.offset(0.0, 0.0, 0.0);
                var18.end();
            }

            GL11.glEnable(2896);
            GL11.glPopMatrix();
            super.render(var1, var2, var4, var6, var8, var9);
        }
    }

    protected Identifier getTextureLocation(FallingBlockEntity var1) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

