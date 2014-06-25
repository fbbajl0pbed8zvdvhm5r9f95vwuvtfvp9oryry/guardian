package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.entity.EndermanRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class EndermanCarriedBlockLayer implements EntityRenderLayer {
    private final EndermanRenderer parent;

    public EndermanCarriedBlockLayer(EndermanRenderer var1) {
        this.parent = var1;
    }

    public void render(EndermanEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        Block var9 = var1.getCarriedBlock();
        if (var9.getMaterial() != Material.AIR) {
            BlockRenderDispatcher var10 = Minecraft.getInstance().getBlockRenderDispatcher();
            GlStateManager.enableRescaleNormal();
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.6875F, -0.75F);
            GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(0.25F, 0.1875F, 0.25F);
            float var11 = 0.5F;
            GL11.glScalef(-var11, -var11, var11);
            int var12 = var1.getLightLevel(var4);
            int var13 = var12 % 65536;
            int var14 = var12 / 65536;
            GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var13 / 1.0F, var14 / 1.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.parent.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            var10.renderAsItem(var9, var1.getCarriedBlockMetadata(), 1.0F);
            GL11.glPopMatrix();
            GlStateManager.disableRescaleNormal();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

