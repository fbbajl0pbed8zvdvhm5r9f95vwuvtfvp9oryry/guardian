package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.entity.mob.passive.animal.tameable.OcelotEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class OcelotRenderer extends MobRenderer<OcelotEntity> {
    public OcelotRenderer(Model var1, float var2) {
        super(var1, var2);
    }

    public void render(OcelotEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected void applyScale(OcelotEntity var1, float var2) {
        super.applyScale(var1, var2);
        if (var1.isTamed()) {
            GL11.glScalef(0.8F, 0.8F, 0.8F);
        }
    }
}

