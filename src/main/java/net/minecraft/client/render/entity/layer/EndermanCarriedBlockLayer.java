package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.entity.EndermanRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.entity.living.mob.monster.EndermanEntity;

@Environment(EnvType.CLIENT)
public class EndermanCarriedBlockLayer implements EntityRenderLayer {
    private final EndermanRenderer parent;

    public EndermanCarriedBlockLayer(EndermanRenderer var1) {
        this.parent = var1;
    }

    public void render(EndermanEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        BlockState var9 = var1.getCarriedBlock();
        if (var9.getBlock().getMaterial() != Material.AIR) {
            BlockRenderDispatcher var10 = Minecraft.getInstance().getBlockRenderDispatcher();
            GlStateManager.enableRescaleNormal();
            GlStateManager.pushMatrix();
            GlStateManager.translatef(0.0F, 0.6875F, -0.75F);
            GlStateManager.rotatef(20.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.translatef(0.25F, 0.1875F, 0.25F);
            float var11 = 0.5F;
            GlStateManager.scalef(-var11, -var11, var11);
            int var12 = var1.getLightLevel(var4);
            int var13 = var12 % 65536;
            int var14 = var12 / 65536;
            GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var13 / 1.0F, var14 / 1.0F);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.parent.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            var10.renderAsItem(var9, 1.0F);
            GlStateManager.popMatrix();
            GlStateManager.disableRescaleNormal();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

