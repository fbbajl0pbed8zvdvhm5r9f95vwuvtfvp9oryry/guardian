package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseType;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class HorseModel extends Model {
    private final ModelPart head;
    private final ModelPart topJaw;
    private final ModelPart bottomJaw;
    private final ModelPart donkeyLeftEar;
    private final ModelPart donkeyRightEar;
    private final ModelPart muleEarLeft;
    private final ModelPart muleEarRight;
    private final ModelPart neck;
    private final ModelPart halster;
    private final ModelPart mane;
    private final ModelPart mainBody;
    private final ModelPart dock;
    private final ModelPart tail;
    private final ModelPart skirt;
    private final ModelPart leftThigh;
    private final ModelPart backLeftCannon;
    private final ModelPart backLeftHoof;
    private final ModelPart rightThigh;
    private final ModelPart backRightCannon;
    private final ModelPart backRightHoof;
    private final ModelPart leftForearm;
    private final ModelPart frontLeftCannon;
    private final ModelPart frontLeftHoof;
    private final ModelPart rightForearm;
    private final ModelPart frontRightCannon;
    private final ModelPart frontRightHoof;
    private final ModelPart leftDonkeyChest;
    private final ModelPart rightDonkeyChest;
    private final ModelPart saddleSeat;
    private final ModelPart gullet;
    private final ModelPart cantle;
    private final ModelPart leftFender;
    private final ModelPart leftStirrup;
    private final ModelPart rightFender;
    private final ModelPart rightStirrup;
    private final ModelPart leftSnaffleBit;
    private final ModelPart rightSnaffleBit;
    private final ModelPart leftReign;
    private final ModelPart rightReign;

    public HorseModel() {
        this.textureWidth = 128;
        this.textureHeight = 128;
        this.mainBody = new ModelPart(this, 0, 34);
        this.mainBody.addBox(-5.0F, -8.0F, -19.0F, 10, 10, 24);
        this.mainBody.setPos(0.0F, 11.0F, 9.0F);
        this.dock = new ModelPart(this, 44, 0);
        this.dock.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 3);
        this.dock.setPos(0.0F, 3.0F, 14.0F);
        this.setModelRotation(this.dock, -1.134464F, 0.0F, 0.0F);
        this.tail = new ModelPart(this, 38, 7);
        this.tail.addBox(-1.5F, -2.0F, 3.0F, 3, 4, 7);
        this.tail.setPos(0.0F, 3.0F, 14.0F);
        this.setModelRotation(this.tail, -1.134464F, 0.0F, 0.0F);
        this.skirt = new ModelPart(this, 24, 3);
        this.skirt.addBox(-1.5F, -4.5F, 9.0F, 3, 4, 7);
        this.skirt.setPos(0.0F, 3.0F, 14.0F);
        this.setModelRotation(this.skirt, -1.40215F, 0.0F, 0.0F);
        this.leftThigh = new ModelPart(this, 78, 29);
        this.leftThigh.addBox(-2.5F, -2.0F, -2.5F, 4, 9, 5);
        this.leftThigh.setPos(4.0F, 9.0F, 11.0F);
        this.backLeftCannon = new ModelPart(this, 78, 43);
        this.backLeftCannon.addBox(-2.0F, 0.0F, -1.5F, 3, 5, 3);
        this.backLeftCannon.setPos(4.0F, 16.0F, 11.0F);
        this.backLeftHoof = new ModelPart(this, 78, 51);
        this.backLeftHoof.addBox(-2.5F, 5.1F, -2.0F, 4, 3, 4);
        this.backLeftHoof.setPos(4.0F, 16.0F, 11.0F);
        this.rightThigh = new ModelPart(this, 96, 29);
        this.rightThigh.addBox(-1.5F, -2.0F, -2.5F, 4, 9, 5);
        this.rightThigh.setPos(-4.0F, 9.0F, 11.0F);
        this.backRightCannon = new ModelPart(this, 96, 43);
        this.backRightCannon.addBox(-1.0F, 0.0F, -1.5F, 3, 5, 3);
        this.backRightCannon.setPos(-4.0F, 16.0F, 11.0F);
        this.backRightHoof = new ModelPart(this, 96, 51);
        this.backRightHoof.addBox(-1.5F, 5.1F, -2.0F, 4, 3, 4);
        this.backRightHoof.setPos(-4.0F, 16.0F, 11.0F);
        this.leftForearm = new ModelPart(this, 44, 29);
        this.leftForearm.addBox(-1.9F, -1.0F, -2.1F, 3, 8, 4);
        this.leftForearm.setPos(4.0F, 9.0F, -8.0F);
        this.frontLeftCannon = new ModelPart(this, 44, 41);
        this.frontLeftCannon.addBox(-1.9F, 0.0F, -1.6F, 3, 5, 3);
        this.frontLeftCannon.setPos(4.0F, 16.0F, -8.0F);
        this.frontLeftHoof = new ModelPart(this, 44, 51);
        this.frontLeftHoof.addBox(-2.4F, 5.1F, -2.1F, 4, 3, 4);
        this.frontLeftHoof.setPos(4.0F, 16.0F, -8.0F);
        this.rightForearm = new ModelPart(this, 60, 29);
        this.rightForearm.addBox(-1.1F, -1.0F, -2.1F, 3, 8, 4);
        this.rightForearm.setPos(-4.0F, 9.0F, -8.0F);
        this.frontRightCannon = new ModelPart(this, 60, 41);
        this.frontRightCannon.addBox(-1.1F, 0.0F, -1.6F, 3, 5, 3);
        this.frontRightCannon.setPos(-4.0F, 16.0F, -8.0F);
        this.frontRightHoof = new ModelPart(this, 60, 51);
        this.frontRightHoof.addBox(-1.6F, 5.1F, -2.1F, 4, 3, 4);
        this.frontRightHoof.setPos(-4.0F, 16.0F, -8.0F);
        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-2.5F, -10.0F, -1.5F, 5, 5, 7);
        this.head.setPos(0.0F, 4.0F, -10.0F);
        this.setModelRotation(this.head, (float) (Math.PI / 6), 0.0F, 0.0F);
        this.topJaw = new ModelPart(this, 24, 18);
        this.topJaw.addBox(-2.0F, -10.0F, -7.0F, 4, 3, 6);
        this.topJaw.setPos(0.0F, 3.95F, -10.0F);
        this.setModelRotation(this.topJaw, (float) (Math.PI / 6), 0.0F, 0.0F);
        this.bottomJaw = new ModelPart(this, 24, 27);
        this.bottomJaw.addBox(-2.0F, -7.0F, -6.5F, 4, 2, 5);
        this.bottomJaw.setPos(0.0F, 4.0F, -10.0F);
        this.setModelRotation(this.bottomJaw, (float) (Math.PI / 6), 0.0F, 0.0F);
        this.head.addChild(this.topJaw);
        this.head.addChild(this.bottomJaw);
        this.donkeyLeftEar = new ModelPart(this, 0, 0);
        this.donkeyLeftEar.addBox(0.45F, -12.0F, 4.0F, 2, 3, 1);
        this.donkeyLeftEar.setPos(0.0F, 4.0F, -10.0F);
        this.setModelRotation(this.donkeyLeftEar, (float) (Math.PI / 6), 0.0F, 0.0F);
        this.donkeyRightEar = new ModelPart(this, 0, 0);
        this.donkeyRightEar.addBox(-2.45F, -12.0F, 4.0F, 2, 3, 1);
        this.donkeyRightEar.setPos(0.0F, 4.0F, -10.0F);
        this.setModelRotation(this.donkeyRightEar, (float) (Math.PI / 6), 0.0F, 0.0F);
        this.muleEarLeft = new ModelPart(this, 0, 12);
        this.muleEarLeft.addBox(-2.0F, -16.0F, 4.0F, 2, 7, 1);
        this.muleEarLeft.setPos(0.0F, 4.0F, -10.0F);
        this.setModelRotation(this.muleEarLeft, (float) (Math.PI / 6), 0.0F, (float) (Math.PI / 12));
        this.muleEarRight = new ModelPart(this, 0, 12);
        this.muleEarRight.addBox(0.0F, -16.0F, 4.0F, 2, 7, 1);
        this.muleEarRight.setPos(0.0F, 4.0F, -10.0F);
        this.setModelRotation(this.muleEarRight, (float) (Math.PI / 6), 0.0F, (float) (-Math.PI / 12));
        this.neck = new ModelPart(this, 0, 12);
        this.neck.addBox(-2.05F, -9.8F, -2.0F, 4, 14, 8);
        this.neck.setPos(0.0F, 4.0F, -10.0F);
        this.setModelRotation(this.neck, (float) (Math.PI / 6), 0.0F, 0.0F);
        this.leftDonkeyChest = new ModelPart(this, 0, 34);
        this.leftDonkeyChest.addBox(-3.0F, 0.0F, 0.0F, 8, 8, 3);
        this.leftDonkeyChest.setPos(-7.5F, 3.0F, 10.0F);
        this.setModelRotation(this.leftDonkeyChest, 0.0F, (float) (Math.PI / 2), 0.0F);
        this.rightDonkeyChest = new ModelPart(this, 0, 47);
        this.rightDonkeyChest.addBox(-3.0F, 0.0F, 0.0F, 8, 8, 3);
        this.rightDonkeyChest.setPos(4.5F, 3.0F, 10.0F);
        this.setModelRotation(this.rightDonkeyChest, 0.0F, (float) (Math.PI / 2), 0.0F);
        this.saddleSeat = new ModelPart(this, 80, 0);
        this.saddleSeat.addBox(-5.0F, 0.0F, -3.0F, 10, 1, 8);
        this.saddleSeat.setPos(0.0F, 2.0F, 2.0F);
        this.gullet = new ModelPart(this, 106, 9);
        this.gullet.addBox(-1.5F, -1.0F, -3.0F, 3, 1, 2);
        this.gullet.setPos(0.0F, 2.0F, 2.0F);
        this.cantle = new ModelPart(this, 80, 9);
        this.cantle.addBox(-4.0F, -1.0F, 3.0F, 8, 1, 2);
        this.cantle.setPos(0.0F, 2.0F, 2.0F);
        this.leftStirrup = new ModelPart(this, 74, 0);
        this.leftStirrup.addBox(-0.5F, 6.0F, -1.0F, 1, 2, 2);
        this.leftStirrup.setPos(5.0F, 3.0F, 2.0F);
        this.leftFender = new ModelPart(this, 70, 0);
        this.leftFender.addBox(-0.5F, 0.0F, -0.5F, 1, 6, 1);
        this.leftFender.setPos(5.0F, 3.0F, 2.0F);
        this.rightStirrup = new ModelPart(this, 74, 4);
        this.rightStirrup.addBox(-0.5F, 6.0F, -1.0F, 1, 2, 2);
        this.rightStirrup.setPos(-5.0F, 3.0F, 2.0F);
        this.rightFender = new ModelPart(this, 80, 0);
        this.rightFender.addBox(-0.5F, 0.0F, -0.5F, 1, 6, 1);
        this.rightFender.setPos(-5.0F, 3.0F, 2.0F);
        this.leftSnaffleBit = new ModelPart(this, 74, 13);
        this.leftSnaffleBit.addBox(1.5F, -8.0F, -4.0F, 1, 2, 2);
        this.leftSnaffleBit.setPos(0.0F, 4.0F, -10.0F);
        this.setModelRotation(this.leftSnaffleBit, (float) (Math.PI / 6), 0.0F, 0.0F);
        this.rightSnaffleBit = new ModelPart(this, 74, 13);
        this.rightSnaffleBit.addBox(-2.5F, -8.0F, -4.0F, 1, 2, 2);
        this.rightSnaffleBit.setPos(0.0F, 4.0F, -10.0F);
        this.setModelRotation(this.rightSnaffleBit, (float) (Math.PI / 6), 0.0F, 0.0F);
        this.leftReign = new ModelPart(this, 44, 10);
        this.leftReign.addBox(2.6F, -6.0F, -6.0F, 0, 3, 16);
        this.leftReign.setPos(0.0F, 4.0F, -10.0F);
        this.rightReign = new ModelPart(this, 44, 5);
        this.rightReign.addBox(-2.6F, -6.0F, -6.0F, 0, 3, 16);
        this.rightReign.setPos(0.0F, 4.0F, -10.0F);
        this.mane = new ModelPart(this, 58, 0);
        this.mane.addBox(-1.0F, -11.5F, 5.0F, 2, 16, 4);
        this.mane.setPos(0.0F, 4.0F, -10.0F);
        this.setModelRotation(this.mane, (float) (Math.PI / 6), 0.0F, 0.0F);
        this.halster = new ModelPart(this, 80, 12);
        this.halster.addBox(-2.5F, -10.1F, -7.0F, 5, 5, 12, 0.2F);
        this.halster.setPos(0.0F, 4.0F, -10.0F);
        this.setModelRotation(this.halster, (float) (Math.PI / 6), 0.0F, 0.0F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        HorseBaseEntity horseBaseEntity = (HorseBaseEntity)entity;
        HorseType horseType = horseBaseEntity.getType();
        float l = horseBaseEntity.getGrassAnimationProgress(0.0F);
        boolean bl = horseBaseEntity.isOldEnoughForBreeding();
        boolean bl2 = bl && horseBaseEntity.isSaddled();
        boolean bl3 = bl && horseBaseEntity.hasChest();
        boolean bl4 = horseType.isVehicle();
        float m = horseBaseEntity.getSize();
        boolean bl5 = horseBaseEntity.hasPassengers();
        if (bl2) {
            this.halster.render(k);
            this.saddleSeat.render(k);
            this.gullet.render(k);
            this.cantle.render(k);
            this.leftFender.render(k);
            this.leftStirrup.render(k);
            this.rightFender.render(k);
            this.rightStirrup.render(k);
            this.leftSnaffleBit.render(k);
            this.rightSnaffleBit.render(k);
            if (bl5) {
                this.leftReign.render(k);
                this.rightReign.render(k);
            }
        }

        if (!bl) {
            GlStateManager.pushMatrix();
            GlStateManager.scalef(m, 0.5F + m * 0.5F, m);
            GlStateManager.translatef(0.0F, 0.95F * (1.0F - m), 0.0F);
        }

        this.leftThigh.render(k);
        this.backLeftCannon.render(k);
        this.backLeftHoof.render(k);
        this.rightThigh.render(k);
        this.backRightCannon.render(k);
        this.backRightHoof.render(k);
        this.leftForearm.render(k);
        this.frontLeftCannon.render(k);
        this.frontLeftHoof.render(k);
        this.rightForearm.render(k);
        this.frontRightCannon.render(k);
        this.frontRightHoof.render(k);
        if (!bl) {
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            GlStateManager.scalef(m, m, m);
            GlStateManager.translatef(0.0F, 1.35F * (1.0F - m), 0.0F);
        }

        this.mainBody.render(k);
        this.dock.render(k);
        this.tail.render(k);
        this.skirt.render(k);
        this.neck.render(k);
        this.mane.render(k);
        if (!bl) {
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            float n = 0.5F + m * m * 0.5F;
            GlStateManager.scalef(n, n, n);
            if (l <= 0.0F) {
                GlStateManager.translatef(0.0F, 1.35F * (1.0F - m), 0.0F);
            } else {
                GlStateManager.translatef(0.0F, 0.9F * (1.0F - m) * l + 1.35F * (1.0F - m) * (1.0F - l), 0.15F * (1.0F - m) * l);
            }
        }

        if (bl4) {
            this.muleEarLeft.render(k);
            this.muleEarRight.render(k);
        } else {
            this.donkeyLeftEar.render(k);
            this.donkeyRightEar.render(k);
        }

        this.head.render(k);
        if (!bl) {
            GlStateManager.popMatrix();
        }

        if (bl3) {
            this.leftDonkeyChest.render(k);
            this.rightDonkeyChest.render(k);
        }
    }

    private void setModelRotation(ModelPart modelPart, float f, float g, float h) {
        modelPart.rotationX = f;
        modelPart.rotationY = g;
        modelPart.rotationZ = h;
    }

    private float tickRotation(float f, float g, float h) {
        float i = g - f;

        while (i < -180.0F) {
            i += 360.0F;
        }

        while (i >= 180.0F) {
            i -= 360.0F;
        }

        return f + h * i;
    }

    @Override
    public void prepare(LivingEntity livingEntity, float f, float g, float h) {
        super.prepare(livingEntity, f, g, h);
        float i = this.tickRotation(livingEntity.lastBodyYaw, livingEntity.bodyYaw, h);
        float j = this.tickRotation(livingEntity.lastHeadYaw, livingEntity.headYaw, h);
        float k = livingEntity.lastPitch + (livingEntity.pitch - livingEntity.lastPitch) * h;
        float l = j - i;
        float m = k * (float) (Math.PI / 180.0);
        if (l > 20.0F) {
            l = 20.0F;
        }

        if (l < -20.0F) {
            l = -20.0F;
        }

        if (g > 0.2F) {
            m += MathHelper.cos(f * 0.4F) * 0.15F * g;
        }

        HorseBaseEntity horseBaseEntity = (HorseBaseEntity)livingEntity;
        float n = horseBaseEntity.getGrassAnimationProgress(h);
        float o = horseBaseEntity.getAngryAnimationProgress(h);
        float p = 1.0F - o;
        float q = horseBaseEntity.getEatingAnimationProgress(h);
        boolean bl = horseBaseEntity.type != 0;
        boolean bl2 = horseBaseEntity.isSaddled();
        boolean bl3 = horseBaseEntity.hasPassengers();
        float r = livingEntity.ticks + h;
        float s = MathHelper.cos(f * 0.6662F + (float) Math.PI);
        float t = s * 0.8F * g;
        this.head.y = 4.0F;
        this.head.z = -10.0F;
        this.dock.y = 3.0F;
        this.tail.z = 14.0F;
        this.rightDonkeyChest.y = 3.0F;
        this.rightDonkeyChest.z = 10.0F;
        this.mainBody.rotationX = 0.0F;
        this.head.rotationX = (float) (Math.PI / 6) + m;
        this.head.rotationY = l * (float) (Math.PI / 180.0);
        this.head.rotationX = o * ((float) (Math.PI / 12) + m) + n * 2.18166F + (1.0F - Math.max(o, n)) * this.head.rotationX;
        this.head.rotationY = o * l * (float) (Math.PI / 180.0) + (1.0F - Math.max(o, n)) * this.head.rotationY;
        this.head.y = o * -6.0F + n * 11.0F + (1.0F - Math.max(o, n)) * this.head.y;
        this.head.z = o * -1.0F + n * -10.0F + (1.0F - Math.max(o, n)) * this.head.z;
        this.dock.y = o * 9.0F + p * this.dock.y;
        this.tail.z = o * 18.0F + p * this.tail.z;
        this.rightDonkeyChest.y = o * 5.5F + p * this.rightDonkeyChest.y;
        this.rightDonkeyChest.z = o * 15.0F + p * this.rightDonkeyChest.z;
        this.mainBody.rotationX = o * -45.0F * (float) (Math.PI / 180.0) + p * this.mainBody.rotationX;
        this.donkeyLeftEar.y = this.head.y;
        this.donkeyRightEar.y = this.head.y;
        this.muleEarLeft.y = this.head.y;
        this.muleEarRight.y = this.head.y;
        this.neck.y = this.head.y;
        this.topJaw.y = 0.02F;
        this.bottomJaw.y = 0.0F;
        this.mane.y = this.head.y;
        this.donkeyLeftEar.z = this.head.z;
        this.donkeyRightEar.z = this.head.z;
        this.muleEarLeft.z = this.head.z;
        this.muleEarRight.z = this.head.z;
        this.neck.z = this.head.z;
        this.topJaw.z = 0.02F - q;
        this.bottomJaw.z = q;
        this.mane.z = this.head.z;
        this.donkeyLeftEar.rotationX = this.head.rotationX;
        this.donkeyRightEar.rotationX = this.head.rotationX;
        this.muleEarLeft.rotationX = this.head.rotationX;
        this.muleEarRight.rotationX = this.head.rotationX;
        this.neck.rotationX = this.head.rotationX;
        this.topJaw.rotationX = -0.09424778F * q;
        this.bottomJaw.rotationX = (float) (Math.PI / 20) * q;
        this.mane.rotationX = this.head.rotationX;
        this.donkeyLeftEar.rotationY = this.head.rotationY;
        this.donkeyRightEar.rotationY = this.head.rotationY;
        this.muleEarLeft.rotationY = this.head.rotationY;
        this.muleEarRight.rotationY = this.head.rotationY;
        this.neck.rotationY = this.head.rotationY;
        this.topJaw.rotationY = 0.0F;
        this.bottomJaw.rotationY = 0.0F;
        this.mane.rotationY = this.head.rotationY;
        this.leftDonkeyChest.rotationX = t / 5.0F;
        this.rightDonkeyChest.rotationX = -t / 5.0F;
        float u = (float) (Math.PI / 2);
        float v = (float) (Math.PI * 3.0 / 2.0);
        float w = (float) (-Math.PI / 3);
        float x = (float) (Math.PI / 12) * o;
        float y = MathHelper.cos(r * 0.6F + (float) Math.PI);
        this.leftForearm.y = -2.0F * o + 9.0F * p;
        this.leftForearm.z = -2.0F * o + -8.0F * p;
        this.rightForearm.y = this.leftForearm.y;
        this.rightForearm.z = this.leftForearm.z;
        this.backLeftCannon.y = this.leftThigh.y + MathHelper.sin((float) (Math.PI / 2) + x + p * -s * 0.5F * g) * 7.0F;
        this.backLeftCannon.z = this.leftThigh.z + MathHelper.cos((float) (Math.PI * 3.0 / 2.0) + x + p * -s * 0.5F * g) * 7.0F;
        this.backRightCannon.y = this.rightThigh.y + MathHelper.sin((float) (Math.PI / 2) + x + p * s * 0.5F * g) * 7.0F;
        this.backRightCannon.z = this.rightThigh.z + MathHelper.cos((float) (Math.PI * 3.0 / 2.0) + x + p * s * 0.5F * g) * 7.0F;
        float z = ((float) (-Math.PI / 3) + y) * o + t * p;
        float ab = ((float) (-Math.PI / 3) + -y) * o + -t * p;
        this.frontLeftCannon.y = this.leftForearm.y + MathHelper.sin((float) (Math.PI / 2) + z) * 7.0F;
        this.frontLeftCannon.z = this.leftForearm.z + MathHelper.cos((float) (Math.PI * 3.0 / 2.0) + z) * 7.0F;
        this.frontRightCannon.y = this.rightForearm.y + MathHelper.sin((float) (Math.PI / 2) + ab) * 7.0F;
        this.frontRightCannon.z = this.rightForearm.z + MathHelper.cos((float) (Math.PI * 3.0 / 2.0) + ab) * 7.0F;
        this.leftThigh.rotationX = x + -s * 0.5F * g * p;
        this.backLeftCannon.rotationX = -0.08726646F * o + (-s * 0.5F * g - Math.max(0.0F, s * 0.5F * g)) * p;
        this.backLeftHoof.rotationX = this.backLeftCannon.rotationX;
        this.rightThigh.rotationX = x + s * 0.5F * g * p;
        this.backRightCannon.rotationX = -0.08726646F * o + (s * 0.5F * g - Math.max(0.0F, -s * 0.5F * g)) * p;
        this.backRightHoof.rotationX = this.backRightCannon.rotationX;
        this.leftForearm.rotationX = z;
        this.frontLeftCannon.rotationX = (this.leftForearm.rotationX + (float) Math.PI * Math.max(0.0F, 0.2F + y * 0.2F)) * o
            + (t + Math.max(0.0F, s * 0.5F * g)) * p;
        this.frontLeftHoof.rotationX = this.frontLeftCannon.rotationX;
        this.rightForearm.rotationX = ab;
        this.frontRightCannon.rotationX = (this.rightForearm.rotationX + (float) Math.PI * Math.max(0.0F, 0.2F - y * 0.2F)) * o
            + (-t + Math.max(0.0F, -s * 0.5F * g)) * p;
        this.frontRightHoof.rotationX = this.frontRightCannon.rotationX;
        this.backLeftHoof.y = this.backLeftCannon.y;
        this.backLeftHoof.z = this.backLeftCannon.z;
        this.backRightHoof.y = this.backRightCannon.y;
        this.backRightHoof.z = this.backRightCannon.z;
        this.frontLeftHoof.y = this.frontLeftCannon.y;
        this.frontLeftHoof.z = this.frontLeftCannon.z;
        this.frontRightHoof.y = this.frontRightCannon.y;
        this.frontRightHoof.z = this.frontRightCannon.z;
        if (bl2) {
            this.saddleSeat.y = o * 0.5F + p * 2.0F;
            this.saddleSeat.z = o * 11.0F + p * 2.0F;
            this.gullet.y = this.saddleSeat.y;
            this.cantle.y = this.saddleSeat.y;
            this.leftFender.y = this.saddleSeat.y;
            this.rightFender.y = this.saddleSeat.y;
            this.leftStirrup.y = this.saddleSeat.y;
            this.rightStirrup.y = this.saddleSeat.y;
            this.leftDonkeyChest.y = this.rightDonkeyChest.y;
            this.gullet.z = this.saddleSeat.z;
            this.cantle.z = this.saddleSeat.z;
            this.leftFender.z = this.saddleSeat.z;
            this.rightFender.z = this.saddleSeat.z;
            this.leftStirrup.z = this.saddleSeat.z;
            this.rightStirrup.z = this.saddleSeat.z;
            this.leftDonkeyChest.z = this.rightDonkeyChest.z;
            this.saddleSeat.rotationX = this.mainBody.rotationX;
            this.gullet.rotationX = this.mainBody.rotationX;
            this.cantle.rotationX = this.mainBody.rotationX;
            this.leftReign.y = this.head.y;
            this.rightReign.y = this.head.y;
            this.halster.y = this.head.y;
            this.leftSnaffleBit.y = this.head.y;
            this.rightSnaffleBit.y = this.head.y;
            this.leftReign.z = this.head.z;
            this.rightReign.z = this.head.z;
            this.halster.z = this.head.z;
            this.leftSnaffleBit.z = this.head.z;
            this.rightSnaffleBit.z = this.head.z;
            this.leftReign.rotationX = m;
            this.rightReign.rotationX = m;
            this.halster.rotationX = this.head.rotationX;
            this.leftSnaffleBit.rotationX = this.head.rotationX;
            this.rightSnaffleBit.rotationX = this.head.rotationX;
            this.halster.rotationY = this.head.rotationY;
            this.leftSnaffleBit.rotationY = this.head.rotationY;
            this.leftReign.rotationY = this.head.rotationY;
            this.rightSnaffleBit.rotationY = this.head.rotationY;
            this.rightReign.rotationY = this.head.rotationY;
            if (bl3) {
                this.leftFender.rotationX = (float) (-Math.PI / 3);
                this.leftStirrup.rotationX = (float) (-Math.PI / 3);
                this.rightFender.rotationX = (float) (-Math.PI / 3);
                this.rightStirrup.rotationX = (float) (-Math.PI / 3);
                this.leftFender.rotationZ = 0.0F;
                this.leftStirrup.rotationZ = 0.0F;
                this.rightFender.rotationZ = 0.0F;
                this.rightStirrup.rotationZ = 0.0F;
            } else {
                this.leftFender.rotationX = t / 3.0F;
                this.leftStirrup.rotationX = t / 3.0F;
                this.rightFender.rotationX = t / 3.0F;
                this.rightStirrup.rotationX = t / 3.0F;
                this.leftFender.rotationZ = t / 5.0F;
                this.leftStirrup.rotationZ = t / 5.0F;
                this.rightFender.rotationZ = -t / 5.0F;
                this.rightStirrup.rotationZ = -t / 5.0F;
            }
        }

        u = -1.3089F + g * 1.5F;
        if (u > 0.0F) {
            u = 0.0F;
        }

        if (bl) {
            this.dock.rotationY = MathHelper.cos(r * 0.7F);
            u = 0.0F;
        } else {
            this.dock.rotationY = 0.0F;
        }

        this.tail.rotationY = this.dock.rotationY;
        this.skirt.rotationY = this.dock.rotationY;
        this.tail.y = this.dock.y;
        this.skirt.y = this.dock.y;
        this.tail.z = this.dock.z;
        this.skirt.z = this.dock.z;
        this.dock.rotationX = u;
        this.tail.rotationX = u;
        this.skirt.rotationX = -0.2618F + u;
    }
}

