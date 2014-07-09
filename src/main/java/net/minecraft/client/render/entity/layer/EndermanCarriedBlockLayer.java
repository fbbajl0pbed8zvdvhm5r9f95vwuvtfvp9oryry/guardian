package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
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
        Block var10 = var9.getBlock();
        if (var10.getMaterial() != Material.AIR) {
            BlockRenderDispatcher var11 = Minecraft.getInstance().getBlockRenderDispatcher();
            GlStateManager.enableRescaleNormal();
            GlStateManager.pushMatrix();
            GlStateManager.translatef(0.0F, 0.6875F, -0.75F);
            GlStateManager.rotatef(20.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.translatef(0.25F, 0.1875F, 0.25F);
            float var12 = 0.5F;
            GlStateManager.scalef(-var12, -var12, var12);
            int var13 = var1.getLightLevel(var4);
            int var14 = var13 % 65536;
            int var15 = var13 / 65536;
            GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var14 / 1.0F, var15 / 1.0F);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.parent.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            var11.renderAsItem(var10, var10.getMetadataFromState(var9), 1.0F);
            GlStateManager.popMatrix();
            GlStateManager.disableRescaleNormal();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

