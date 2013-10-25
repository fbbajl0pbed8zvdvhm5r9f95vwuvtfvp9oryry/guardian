package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.TntEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class TntEntityRenderer extends EntityRenderer {
    private BlockRenderer field_2139 = new BlockRenderer();

    public TntEntityRenderer() {
        this.shadowSize = 0.5F;
    }

    public void render(TntEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        if (var1.fuseTimer - var9 + 1.0F < 10.0F) {
            float var10 = 1.0F - (var1.fuseTimer - var9 + 1.0F) / 10.0F;
            if (var10 < 0.0F) {
                var10 = 0.0F;
            }

            if (var10 > 1.0F) {
                var10 = 1.0F;
            }

            var10 *= var10;
            var10 *= var10;
            float var11 = 1.0F + var10 * 0.3F;
            GL11.glScalef(var11, var11, var11);
        }

        float var14 = (1.0F - (var1.fuseTimer - var9 + 1.0F) / 100.0F) * 0.8F;
        this.method_5746(var1);
        this.field_2139.method_1447(Blocks.TNT, 0, var1.getBrightnessAtEyes(var9));
        if (var1.fuseTimer / 5 % 2 == 0) {
            GL11.glDisable(3553);
            GL11.glDisable(2896);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 772);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, var14);
            this.field_2139.method_1447(Blocks.TNT, 0, 1.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDisable(3042);
            GL11.glEnable(2896);
            GL11.glEnable(3553);
        }

        GL11.glPopMatrix();
    }

    protected Identifier getTexture(TntEntity var1) {
        return SpriteAtlasTexture.BLOCK_ATLAS_TEX;
    }
}

