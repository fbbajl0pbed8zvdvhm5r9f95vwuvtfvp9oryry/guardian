package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.BatEntityModel;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BatEntityRenderer extends MobEntityRenderer {
    private int field_5191 = ((BatEntityModel)this.field_2130).method_4267();

    public BatEntityRenderer() {
        super(new BatEntityModel(), 0.25F);
    }

    public void render(BatEntity var1, double var2, double var4, double var6, float var8, float var9) {
        int var10 = ((BatEntityModel)this.field_2130).method_4267();
        if (var10 != this.field_5191) {
            this.field_5191 = var10;
            this.field_2130 = new BatEntityModel();
        }

        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected void method_4326(BatEntity var1, float var2) {
        GL11.glScalef(0.35F, 0.35F, 0.35F);
    }

    protected void method_4324(BatEntity var1, double var2, double var4, double var6) {
        super.method_1558(var1, var2, var4, var6);
    }

    protected void method_4327(BatEntity var1, float var2, float var3, float var4) {
        if (!var1.isRoosting()) {
            GL11.glTranslatef(0.0F, MathHelper.cos(var2 * 0.3F) * 0.1F, 0.0F);
        } else {
            GL11.glTranslatef(0.0F, -0.1F, 0.0F);
        }

        super.method_1562(var1, var2, var3, var4);
    }
}

