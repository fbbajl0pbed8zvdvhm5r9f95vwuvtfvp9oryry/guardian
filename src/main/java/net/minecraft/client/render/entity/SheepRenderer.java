package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.entity.mob.passive.animal.SheepEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SheepRenderer extends MobRenderer {
    public SheepRenderer(Model var1, Model var2, float var3) {
        super(var1, var3);
        this.setDecorationModel(var2);
    }

    protected int bindTexture(SheepEntity var1, int var2, float var3) {
        if (var2 == 0 && !var1.isSheared()) {
            this.bindTexture("/mob/sheep_fur.png");
            float var4 = 1.0F;
            int var5 = var1.getColor();
            GL11.glColor3f(var4 * SheepEntity.DYE_COLORS[var5][0], var4 * SheepEntity.DYE_COLORS[var5][1], var4 * SheepEntity.DYE_COLORS[var5][2]);
            return 1;
        } else {
            return -1;
        }
    }

    public void render(SheepEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }
}

