package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.EnderCrystalEntityModel;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.EndCrystalEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class EnderCrystalEntityRenderer extends EntityRenderer {
    private int field_2087 = -1;
    private EntityModel model;

    public EnderCrystalEntityRenderer() {
        this.shadowSize = 0.5F;
    }

    public void render(EndCrystalEntity var1, double var2, double var4, double var6, float var8, float var9) {
        if (this.field_2087 != 1) {
            this.model = new EnderCrystalEntityModel(0.0F, true);
            this.field_2087 = 1;
        }

        float var10 = var1.endCrystalAge + var9;
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        this.method_1529("/mob/enderdragon/crystal.png");
        float var11 = MathHelper.sin(var10 * 0.2F) / 2.0F + 0.5F;
        var11 = var11 * var11 + var11;
        this.model.render(var1, 0.0F, var10 * 3.0F, var11 * 0.2F, 0.0F, 0.0F, 0.0625F);
        GL11.glPopMatrix();
    }
}

