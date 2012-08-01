package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WolfEntityModel extends EntityModel {
    public ModelPart field_1562;
    public ModelPart field_1563;
    public ModelPart field_1564;
    public ModelPart field_1565;
    public ModelPart field_1566;
    public ModelPart field_1567;
    ModelPart field_1568;
    ModelPart field_1569;

    public WolfEntityModel() {
        float var1 = 0.0F;
        float var2 = 13.5F;
        this.field_1562 = new ModelPart(this, 0, 0);
        this.field_1562.addCuboid(-3.0F, -3.0F, -2.0F, 6, 6, 4, var1);
        this.field_1562.setPivot(-1.0F, var2, -7.0F);
        this.field_1563 = new ModelPart(this, 18, 14);
        this.field_1563.addCuboid(-4.0F, -2.0F, -3.0F, 6, 9, 6, var1);
        this.field_1563.setPivot(0.0F, 14.0F, 2.0F);
        this.field_1569 = new ModelPart(this, 21, 0);
        this.field_1569.addCuboid(-4.0F, -3.0F, -3.0F, 8, 6, 7, var1);
        this.field_1569.setPivot(-1.0F, 14.0F, 2.0F);
        this.field_1564 = new ModelPart(this, 0, 18);
        this.field_1564.addCuboid(-1.0F, 0.0F, -1.0F, 2, 8, 2, var1);
        this.field_1564.setPivot(-2.5F, 16.0F, 7.0F);
        this.field_1565 = new ModelPart(this, 0, 18);
        this.field_1565.addCuboid(-1.0F, 0.0F, -1.0F, 2, 8, 2, var1);
        this.field_1565.setPivot(0.5F, 16.0F, 7.0F);
        this.field_1566 = new ModelPart(this, 0, 18);
        this.field_1566.addCuboid(-1.0F, 0.0F, -1.0F, 2, 8, 2, var1);
        this.field_1566.setPivot(-2.5F, 16.0F, -4.0F);
        this.field_1567 = new ModelPart(this, 0, 18);
        this.field_1567.addCuboid(-1.0F, 0.0F, -1.0F, 2, 8, 2, var1);
        this.field_1567.setPivot(0.5F, 16.0F, -4.0F);
        this.field_1568 = new ModelPart(this, 9, 18);
        this.field_1568.addCuboid(-1.0F, 0.0F, -1.0F, 2, 8, 2, var1);
        this.field_1568.setPivot(-1.0F, 12.0F, 8.0F);
        this.field_1562.setTextureOffset(16, 14).addCuboid(-3.0F, -5.0F, 0.0F, 2, 2, 1, var1);
        this.field_1562.setTextureOffset(16, 14).addCuboid(1.0F, -5.0F, 0.0F, 2, 2, 1, var1);
        this.field_1562.setTextureOffset(0, 10).addCuboid(-1.5F, 0.0F, -5.0F, 3, 3, 4, var1);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        super.render(var1, var2, var3, var4, var5, var6, var7);
        this.method_1173(var2, var3, var4, var5, var6, var7);
        if (this.child) {
            float var8 = 2.0F;
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 5.0F * var7, 2.0F * var7);
            this.field_1562.rotateAndRender(var7);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glScalef(1.0F / var8, 1.0F / var8, 1.0F / var8);
            GL11.glTranslatef(0.0F, 24.0F * var7, 0.0F);
            this.field_1563.render(var7);
            this.field_1564.render(var7);
            this.field_1565.render(var7);
            this.field_1566.render(var7);
            this.field_1567.render(var7);
            this.field_1568.rotateAndRender(var7);
            this.field_1569.render(var7);
            GL11.glPopMatrix();
        } else {
            this.field_1562.rotateAndRender(var7);
            this.field_1563.render(var7);
            this.field_1564.render(var7);
            this.field_1565.render(var7);
            this.field_1566.render(var7);
            this.field_1567.render(var7);
            this.field_1568.rotateAndRender(var7);
            this.field_1569.render(var7);
        }
    }

    @Override
    public void method_1177(MobEntity var1, float var2, float var3, float var4) {
        WolfEntity var5 = (WolfEntity)var1;
        if (var5.isAngry()) {
            this.field_1568.posY = 0.0F;
        } else {
            this.field_1568.posY = MathHelper.cos(var2 * 0.6662F) * 1.4F * var3;
        }

        if (var5.isSitting()) {
            this.field_1569.setPivot(-1.0F, 16.0F, -3.0F);
            this.field_1569.posX = (float) (Math.PI * 2.0 / 5.0);
            this.field_1569.posY = 0.0F;
            this.field_1563.setPivot(0.0F, 18.0F, 0.0F);
            this.field_1563.posX = (float) (Math.PI / 4);
            this.field_1568.setPivot(-1.0F, 21.0F, 6.0F);
            this.field_1564.setPivot(-2.5F, 22.0F, 2.0F);
            this.field_1564.posX = (float) (Math.PI * 3.0 / 2.0);
            this.field_1565.setPivot(0.5F, 22.0F, 2.0F);
            this.field_1565.posX = (float) (Math.PI * 3.0 / 2.0);
            this.field_1566.posX = 5.811947F;
            this.field_1566.setPivot(-2.49F, 17.0F, -4.0F);
            this.field_1567.posX = 5.811947F;
            this.field_1567.setPivot(0.51F, 17.0F, -4.0F);
        } else {
            this.field_1563.setPivot(0.0F, 14.0F, 2.0F);
            this.field_1563.posX = (float) (Math.PI / 2);
            this.field_1569.setPivot(-1.0F, 14.0F, -3.0F);
            this.field_1569.posX = this.field_1563.posX;
            this.field_1568.setPivot(-1.0F, 12.0F, 8.0F);
            this.field_1564.setPivot(-2.5F, 16.0F, 7.0F);
            this.field_1565.setPivot(0.5F, 16.0F, 7.0F);
            this.field_1566.setPivot(-2.5F, 16.0F, -4.0F);
            this.field_1567.setPivot(0.5F, 16.0F, -4.0F);
            this.field_1564.posX = MathHelper.cos(var2 * 0.6662F) * 1.4F * var3;
            this.field_1565.posX = MathHelper.cos(var2 * 0.6662F + (float) Math.PI) * 1.4F * var3;
            this.field_1566.posX = MathHelper.cos(var2 * 0.6662F + (float) Math.PI) * 1.4F * var3;
            this.field_1567.posX = MathHelper.cos(var2 * 0.6662F) * 1.4F * var3;
        }

        this.field_1562.posZ = var5.method_2880(var4) + var5.method_2876(var4, 0.0F);
        this.field_1569.posZ = var5.method_2876(var4, -0.08F);
        this.field_1563.posZ = var5.method_2876(var4, -0.16F);
        this.field_1568.posZ = var5.method_2876(var4, -0.2F);
        if (var5.method_2881()) {
            float var6 = var5.getBrightnessAtEyes(var4) * var5.method_2879(var4);
            GL11.glColor3f(var6, var6, var6);
        }
    }

    @Override
    public void method_1173(float var1, float var2, float var3, float var4, float var5, float var6) {
        super.method_1173(var1, var2, var3, var4, var5, var6);
        this.field_1562.posX = var5 / (180.0F / (float)Math.PI);
        this.field_1562.posY = var4 / (180.0F / (float)Math.PI);
        this.field_1568.posX = var3;
    }
}

