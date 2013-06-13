package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.SlimeEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SlimeRenderer extends MobRenderer {
    private static final Identifier SLIME_LOCATION = new Identifier("textures/entity/slime/slime.png");
    private Model innerModel;

    public SlimeRenderer(Model var1, Model var2, float var3) {
        super(var1, var3);
        this.innerModel = var2;
    }

    protected int bindTexture(SlimeEntity var1, int var2, float var3) {
        if (var1.isInvisible()) {
            return 0;
        }

        if (var2 == 0) {
            this.setDecorationModel(this.innerModel);
            GL11.glEnable(2977);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            return 1;
        }

        if (var2 == 1) {
            GL11.glDisable(3042);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }

        return -1;
    }

    protected void applyScale(SlimeEntity var1, float var2) {
        float var3 = var1.getSize();
        float var4 = (var1.lastStretch + (var1.stretch - var1.lastStretch) * var2) / (var3 * 0.5F + 1.0F);
        float var5 = 1.0F / (var4 + 1.0F);
        GL11.glScalef(var5 * var3, 1.0F / var5 * var3, var5 * var3);
    }

    protected Identifier getTextureLocation(SlimeEntity var1) {
        return SLIME_LOCATION;
    }
}

