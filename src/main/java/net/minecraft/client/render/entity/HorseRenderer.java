package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.texture.LayeredTexture;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class HorseRenderer extends MobRenderer {
    public HorseRenderer(Model var1, float var2) {
        super(var1, var2);
    }

    protected void applyScale(HorseBaseEntity var1, float var2) {
        HorseBaseEntity var3 = var1;
        this.applyScaleForType(var3);
        super.applyScale(var1, var2);
    }

    protected void applyScaleForType(HorseBaseEntity var1) {
        float var2 = 1.0F;
        int var3 = var1.getType();
        if (var3 == 1) {
            var2 *= 0.87F;
        } else if (var3 == 2) {
            var2 *= 0.92F;
        }

        GL11.glScalef(var2, var2, var2);
    }

    protected void renderModel(HorseBaseEntity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        if (!var1.isInvisible()) {
            String var8 = var1.getTexture();
            if (var1.hasArmor()) {
                TextureManager var9 = Minecraft.getInstance().getTextureManager();
                if (var9.get(var8) != null) {
                    var9.register(var8, new LayeredTexture(var1.getArmoredTexturePaths()));
                }
            }

            this.bindTexture(var8);
            this.model.render(var1, var2, var3, var4, var5, var6, var7);
        } else {
            this.model.setupAnimation(var2, var3, var4, var5, var6, var7, var1);
        }
    }
}

