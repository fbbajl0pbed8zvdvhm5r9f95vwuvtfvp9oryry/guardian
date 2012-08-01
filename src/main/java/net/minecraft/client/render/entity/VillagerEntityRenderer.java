package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.VillagerEntityModel;
import net.minecraft.entity.passive.VillagerEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class VillagerEntityRenderer extends MobEntityRenderer {
    protected VillagerEntityModel field_2142 = (VillagerEntityModel)this.field_2130;

    public VillagerEntityRenderer() {
        super(new VillagerEntityModel(0.0F), 0.5F);
    }

    protected int method_1609(VillagerEntity var1, int var2, float var3) {
        return -1;
    }

    public void render(VillagerEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected void method_1606(VillagerEntity var1, double var2, double var4, double var6) {
    }

    protected void method_1608(VillagerEntity var1, float var2) {
        super.method_1569(var1, var2);
    }

    protected void method_1610(VillagerEntity var1, float var2) {
        float var3 = 0.9375F;
        if (var1.age() < 0) {
            var3 = (float)(var3 * 0.5);
            this.shadowSize = 0.25F;
        } else {
            this.shadowSize = 0.5F;
        }

        GL11.glScalef(var3, var3, var3);
    }
}

