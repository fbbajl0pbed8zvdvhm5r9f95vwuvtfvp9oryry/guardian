package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BatEntityModel extends EntityModel {
    private ModelPart head;
    private ModelPart body;
    private ModelPart rightWing;
    private ModelPart leftWing;
    private ModelPart rightWingTip;
    private ModelPart leftWingTip;

    public BatEntityModel() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.head = new ModelPart(this, 0, 0);
        this.head.addCuboid(-3.0F, -3.0F, -3.0F, 6, 6, 6);
        ModelPart var1 = new ModelPart(this, 24, 0);
        var1.addCuboid(-4.0F, -6.0F, -2.0F, 3, 4, 1);
        this.head.add(var1);
        ModelPart var2 = new ModelPart(this, 24, 0);
        var2.mirror = true;
        var2.addCuboid(1.0F, -6.0F, -2.0F, 3, 4, 1);
        this.head.add(var2);
        this.body = new ModelPart(this, 0, 16);
        this.body.addCuboid(-3.0F, 4.0F, -3.0F, 6, 12, 6);
        this.body.setTextureOffset(0, 34).addCuboid(-5.0F, 16.0F, 0.0F, 10, 6, 1);
        this.rightWing = new ModelPart(this, 42, 0);
        this.rightWing.addCuboid(-12.0F, 1.0F, 1.5F, 10, 16, 1);
        this.rightWingTip = new ModelPart(this, 24, 16);
        this.rightWingTip.setPivot(-12.0F, 1.0F, 1.5F);
        this.rightWingTip.addCuboid(-8.0F, 1.0F, 0.0F, 8, 12, 1);
        this.leftWing = new ModelPart(this, 42, 0);
        this.leftWing.mirror = true;
        this.leftWing.addCuboid(2.0F, 1.0F, 1.5F, 10, 16, 1);
        this.leftWingTip = new ModelPart(this, 24, 16);
        this.leftWingTip.mirror = true;
        this.leftWingTip.setPivot(12.0F, 1.0F, 1.5F);
        this.leftWingTip.addCuboid(0.0F, 1.0F, 0.0F, 8, 12, 1);
        this.body.add(this.rightWing);
        this.body.add(this.leftWing);
        this.rightWing.add(this.rightWingTip);
        this.leftWing.add(this.leftWingTip);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setAngles(var2, var3, var4, var5, var6, var7, var1);
        this.head.render(var7);
        this.body.render(var7);
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        if (((BatEntity)var7).isRoosting()) {
            float var8 = 180.0F / (float)Math.PI;
            this.head.posX = var5 / (180.0F / (float)Math.PI);
            this.head.posY = (float) Math.PI - var4 / (180.0F / (float)Math.PI);
            this.head.posZ = (float) Math.PI;
            this.head.setPivot(0.0F, -2.0F, 0.0F);
            this.rightWing.setPivot(-3.0F, 0.0F, 3.0F);
            this.leftWing.setPivot(3.0F, 0.0F, 3.0F);
            this.body.posX = (float) Math.PI;
            this.rightWing.posX = (float) (-Math.PI / 20);
            this.rightWing.posY = (float) (-Math.PI * 2.0 / 5.0);
            this.rightWingTip.posY = -1.7278761F;
            this.leftWing.posX = this.rightWing.posX;
            this.leftWing.posY = -this.rightWing.posY;
            this.leftWingTip.posY = -this.rightWingTip.posY;
        } else {
            float var9 = 180.0F / (float)Math.PI;
            this.head.posX = var5 / (180.0F / (float)Math.PI);
            this.head.posY = var4 / (180.0F / (float)Math.PI);
            this.head.posZ = 0.0F;
            this.head.setPivot(0.0F, 0.0F, 0.0F);
            this.rightWing.setPivot(0.0F, 0.0F, 0.0F);
            this.leftWing.setPivot(0.0F, 0.0F, 0.0F);
            this.body.posX = (float) (Math.PI / 4) + MathHelper.cos(var3 * 0.1F) * 0.15F;
            this.body.posY = 0.0F;
            this.rightWing.posY = MathHelper.cos(var3 * 1.3F) * (float) Math.PI * 0.25F;
            this.leftWing.posY = -this.rightWing.posY;
            this.rightWingTip.posY = this.rightWing.posY * 0.5F;
            this.leftWingTip.posY = -this.rightWing.posY * 0.5F;
        }
    }
}

