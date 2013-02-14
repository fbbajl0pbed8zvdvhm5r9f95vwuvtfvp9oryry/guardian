package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.entity.mob.monster.GiantEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class GiantRenderer extends MobRenderer<GiantEntity> {
    private float scale;

    public GiantRenderer(Model var1, float var2, float var3) {
        super(var1, var2 * var3);
        this.scale = var3;
    }

    protected void applyScale(GiantEntity var1, float var2) {
        GL11.glScalef(this.scale, this.scale, this.scale);
    }
}

