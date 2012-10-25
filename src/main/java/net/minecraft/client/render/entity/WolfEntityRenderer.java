package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.passive.WolfEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WolfEntityRenderer extends MobEntityRenderer {
    public WolfEntityRenderer(EntityModel var1, EntityModel var2, float var3) {
        super(var1, var3);
        this.method_1556(var2);
    }

    protected float method_1612(WolfEntity var1, float var2) {
        return var1.method_2882();
    }

    protected int method_4355(WolfEntity var1, int var2, float var3) {
        if (var2 == 0 && var1.method_2881()) {
            float var6 = var1.getBrightnessAtEyes(var3) * var1.method_2879(var3);
            this.method_1529(var1.getTexture());
            GL11.glColor3f(var6, var6, var6);
            return 1;
        } else if (var2 == 1 && var1.isTamed()) {
            this.method_1529("/mob/wolf_collar.png");
            float var4 = 1.0F;
            int var5 = var1.method_4528();
            GL11.glColor3f(var4 * SheepEntity.field_3706[var5][0], var4 * SheepEntity.field_3706[var5][1], var4 * SheepEntity.field_3706[var5][2]);
            return 1;
        } else {
            return -1;
        }
    }
}

