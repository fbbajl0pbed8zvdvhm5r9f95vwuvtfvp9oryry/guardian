package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockRenderDispatcher;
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
public class FallingBlockRenderer extends EntityRenderer {
    public FallingBlockRenderer(EntityRenderDispatcher var1) {
        super(var1);
        this.shadowSize = 0.5F;
    }

    public void render(FallingBlockEntity var1, double var2, double var4, double var6, float var8, float var9) {
        if (var1.getBlock() != null) {
            this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            BlockState var10 = var1.getBlock();
            Block var11 = var10.getBlock();
            BlockPos var12 = new BlockPos(var1);
            World var13 = var1.getWorld();
            if (var10 != var13.getBlockState(var12) && var11.getRenderType() != -1) {
                if (var11.getRenderType() == 3) {
                    GlStateManager.pushMatrix();
                    GlStateManager.translatef((float)var2, (float)var4, (float)var6);
                    GlStateManager.disableLighting();
                    Tesselator var14 = Tesselator.getInstance();
                    BufferBuilder var15 = var14.getBuffer();
                    var15.begin();
                    var15.format(DefaultVertexFormat.BLOCK);
                    int var16 = var12.getX();
                    int var17 = var12.getY();
                    int var18 = var12.getZ();
                    var15.offset(-var16 - 0.5F, -var17, -var18 - 0.5F);
                    BlockRenderDispatcher var19 = Minecraft.getInstance().getBlockRenderDispatcher();
                    BakedModel var20 = var19.getModel(var10, var13, var12);
                    var19.getModelRenderer().render(var13, var20, var10, var12, var15, false);
                    var15.offset(0.0, 0.0, 0.0);
                    var14.end();
                    GlStateManager.enableLighting();
                    GlStateManager.popMatrix();
                    super.render(var1, var2, var4, var6, var8, var9);
                }
            }
        }
    }

    protected Identifier getTextureLocation(FallingBlockEntity var1) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

