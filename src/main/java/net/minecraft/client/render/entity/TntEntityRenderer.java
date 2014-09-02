package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.TntEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class TntEntityRenderer extends EntityRenderer {
    public TntEntityRenderer(EntityRenderDispatcher var1) {
        super(var1);
        this.shadowSize = 0.5F;
    }

    public void render(TntEntity var1, double var2, double var4, double var6, float var8, float var9) {
        BlockRenderManager var10 = MinecraftClient.getInstance().getBlockRenderManager();
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)var2, (float)var4 + 0.5F, (float)var6);
        if (var1.fuseTimer - var9 + 1.0F < 10.0F) {
            float var11 = 1.0F - (var1.fuseTimer - var9 + 1.0F) / 10.0F;
            var11 = MathHelper.clamp(var11, 0.0F, 1.0F);
            var11 *= var11;
            var11 *= var11;
            float var12 = 1.0F + var11 * 0.3F;
            GlStateManager.scale(var12, var12, var12);
        }

        float var16 = (1.0F - (var1.fuseTimer - var9 + 1.0F) / 100.0F) * 0.8F;
        this.bindTexture(var1);
        GlStateManager.translate(-0.5F, -0.5F, 0.5F);
        var10.renderBlockEntity(Blocks.TNT.getDefaultState(), var1.getBrightnessAtEyes(var9));
        GlStateManager.translate(0.0F, 0.0F, 1.0F);
        if (var1.fuseTimer / 5 % 2 == 0) {
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 772);
            GlStateManager.color(1.0F, 1.0F, 1.0F, var16);
            GlStateManager.polygonOffset(-3.0F, -3.0F);
            GlStateManager.enablePolyOffset();
            var10.renderBlockEntity(Blocks.TNT.getDefaultState(), 1.0F);
            GlStateManager.polygonOffset(0.0F, 0.0F);
            GlStateManager.disablePolyOffset();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableBlend();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
        }

        GlStateManager.popMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(TntEntity var1) {
        return SpriteAtlasTexture.BLOCK_ATLAS_TEX;
    }
}

