package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WolfRenderer extends MobRenderer {
    public WolfRenderer(Model var1, Model var2, float var3) {
        super(var1, var3);
        this.setDecorationModel(var2);
    }

    protected float getBob(WolfEntity var1, float var2) {
        return var1.getTailBob();
    }

    protected int bindTexture(WolfEntity var1, int var2, float var3) {
        if (var2 == 0 && var1.isWet()) {
            float var6 = var1.getBrightness(var3) * var1.getShakeProgress(var3);
            this.bindTexture(var1.getTexture());
            GL11.glColor3f(var6, var6, var6);
            return 1;
        } else if (var2 == 1 && var1.isTamed()) {
            this.bindTexture("/mob/wolf_collar.png");
            float var4 = 1.0F;
            int var5 = var1.getCollarColor();
            GL11.glColor3f(var4 * SheepEntity.DYE_COLORS[var5][0], var4 * SheepEntity.DYE_COLORS[var5][1], var4 * SheepEntity.DYE_COLORS[var5][2]);
            return 1;
        } else {
            return -1;
        }
    }
}

