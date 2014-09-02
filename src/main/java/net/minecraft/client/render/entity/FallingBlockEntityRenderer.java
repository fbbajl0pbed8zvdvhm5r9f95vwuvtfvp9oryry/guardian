package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class FallingBlockEntityRenderer extends EntityRenderer {
    public FallingBlockEntityRenderer(EntityRenderDispatcher var1) {
        super(var1);
        this.shadowSize = 0.5F;
    }

    public void render(FallingBlockEntity var1, double var2, double var4, double var6, float var8, float var9) {
        if (var1.getBlockState() != null) {
            this.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
            BlockState var10 = var1.getBlockState();
            Block var11 = var10.getBlock();
            BlockPos var12 = new BlockPos(var1);
            World var13 = var1.method_3056();
            if (var10 != var13.getBlockState(var12) && var11.getBlockType() != -1) {
                if (var11.getBlockType() == 3) {
                    GlStateManager.pushMatrix();
                    GlStateManager.translate((float)var2, (float)var4, (float)var6);
                    GlStateManager.disableLighting();
                    Tessellator var14 = Tessellator.getInstance();
                    BufferBuilder var15 = var14.getBuffer();
                    var15.method_21806();
                    var15.method_21802(VertexFormats.BLOCK);
                    int var16 = var12.getX();
                    int var17 = var12.getY();
                    int var18 = var12.getZ();
                    var15.offset(-var16 - 0.5F, -var17, -var18 - 0.5F);
                    BlockRenderManager var19 = MinecraftClient.getInstance().getBlockRenderManager();
                    BakedModel var20 = var19.getModel(var10, var13, null);
                    var19.getModelRenderer().render(var13, var20, var10, var12, var15, false);
                    var15.offset(0.0, 0.0, 0.0);
                    var14.method_9927();
                    GlStateManager.enableLighting();
                    GlStateManager.popMatrix();
                    super.render(var1, var2, var4, var6, var8, var9);
                }
            }
        }
    }

    protected Identifier getTexture(FallingBlockEntity var1) {
        return SpriteAtlasTexture.BLOCK_ATLAS_TEX;
    }
}

