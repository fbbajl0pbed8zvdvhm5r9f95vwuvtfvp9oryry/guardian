package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.passive.SheepEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SheepEntityRenderer extends MobEntityRenderer {
    public SheepEntityRenderer(EntityModel var1, EntityModel var2, float var3) {
        super(var1, var3);
        this.method_1556(var2);
    }

    protected int method_1589(SheepEntity var1, int var2, float var3) {
        if (var2 == 0 && !var1.isSheared()) {
            this.method_1529("/mob/sheep_fur.png");
            float var4 = 1.0F;
            int var5 = var1.method_2866();
            GL11.glColor3f(var4 * SheepEntity.field_3706[var5][0], var4 * SheepEntity.field_3706[var5][1], var4 * SheepEntity.field_3706[var5][2]);
            return 1;
        } else {
            return -1;
        }
    }

    public void render(SheepEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }
}

