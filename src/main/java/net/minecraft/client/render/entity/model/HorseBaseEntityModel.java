package net.minecraft.client.render.entity.model;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class HorseBaseEntityModel extends EntityModel {
    private ModelPart field_6415;
    private ModelPart field_6416;
    private ModelPart field_6417;
    private ModelPart field_6418;
    private ModelPart field_6419;
    private ModelPart field_6420;
    private ModelPart field_6421;
    private ModelPart field_6422;
    private ModelPart field_6423;
    private ModelPart field_6424;
    private ModelPart torso;
    private ModelPart head;
    private ModelPart field_6427;
    private ModelPart field_6428;
    private ModelPart field_6429;
    private ModelPart field_6430;
    private ModelPart field_6431;
    private ModelPart field_6432;
    private ModelPart field_6433;
    private ModelPart field_6434;
    private ModelPart field_6396;
    private ModelPart field_6397;
    private ModelPart field_6398;
    private ModelPart field_6399;
    private ModelPart field_6400;
    private ModelPart field_6401;
    private ModelPart field_6402;
    private ModelPart field_6403;
    private ModelPart field_6404;
    private ModelPart field_6405;
    private ModelPart field_6406;
    private ModelPart field_6407;
    private ModelPart field_6408;
    private ModelPart field_6409;
    private ModelPart field_6410;
    private ModelPart field_6411;
    private ModelPart field_6412;
    private ModelPart field_6413;
    private ModelPart field_6414;

    public HorseBaseEntityModel() {
        this.textureWidth = 128;
        this.textureHeight = 128;
        this.torso = new ModelPart(this, 0, 34);
        this.torso.addCuboid(-5.0F, -8.0F, -19.0F, 10, 10, 24);
        this.torso.setPivot(0.0F, 11.0F, 9.0F);
        this.head = new ModelPart(this, 44, 0);
        this.head.addCuboid(-1.0F, -1.0F, 0.0F, 2, 2, 3);
        this.head.setPivot(0.0F, 3.0F, 14.0F);
        this.method_5706(this.head, -1.134464F, 0.0F, 0.0F);
        this.field_6427 = new ModelPart(this, 38, 7);
        this.field_6427.addCuboid(-1.5F, -2.0F, 3.0F, 3, 4, 7);
        this.field_6427.setPivot(0.0F, 3.0F, 14.0F);
        this.method_5706(this.field_6427, -1.134464F, 0.0F, 0.0F);
        this.field_6428 = new ModelPart(this, 24, 3);
        this.field_6428.addCuboid(-1.5F, -4.5F, 9.0F, 3, 4, 7);
        this.field_6428.setPivot(0.0F, 3.0F, 14.0F);
        this.method_5706(this.field_6428, -1.40215F, 0.0F, 0.0F);
        this.field_6429 = new ModelPart(this, 78, 29);
        this.field_6429.addCuboid(-2.5F, -2.0F, -2.5F, 4, 9, 5);
        this.field_6429.setPivot(4.0F, 9.0F, 11.0F);
        this.field_6430 = new ModelPart(this, 78, 43);
        this.field_6430.addCuboid(-2.0F, 0.0F, -1.5F, 3, 5, 3);
        this.field_6430.setPivot(4.0F, 16.0F, 11.0F);
        this.field_6431 = new ModelPart(this, 78, 51);
        this.field_6431.addCuboid(-2.5F, 5.1F, -2.0F, 4, 3, 4);
        this.field_6431.setPivot(4.0F, 16.0F, 11.0F);
        this.field_6432 = new ModelPart(this, 96, 29);
        this.field_6432.addCuboid(-1.5F, -2.0F, -2.5F, 4, 9, 5);
        this.field_6432.setPivot(-4.0F, 9.0F, 11.0F);
        this.field_6433 = new ModelPart(this, 96, 43);
        this.field_6433.addCuboid(-1.0F, 0.0F, -1.5F, 3, 5, 3);
        this.field_6433.setPivot(-4.0F, 16.0F, 11.0F);
        this.field_6434 = new ModelPart(this, 96, 51);
        this.field_6434.addCuboid(-1.5F, 5.1F, -2.0F, 4, 3, 4);
        this.field_6434.setPivot(-4.0F, 16.0F, 11.0F);
        this.field_6396 = new ModelPart(this, 44, 29);
        this.field_6396.addCuboid(-1.9F, -1.0F, -2.1F, 3, 8, 4);
        this.field_6396.setPivot(4.0F, 9.0F, -8.0F);
        this.field_6397 = new ModelPart(this, 44, 41);
        this.field_6397.addCuboid(-1.9F, 0.0F, -1.6F, 3, 5, 3);
        this.field_6397.setPivot(4.0F, 16.0F, -8.0F);
        this.field_6398 = new ModelPart(this, 44, 51);
        this.field_6398.addCuboid(-2.4F, 5.1F, -2.1F, 4, 3, 4);
        this.field_6398.setPivot(4.0F, 16.0F, -8.0F);
        this.field_6399 = new ModelPart(this, 60, 29);
        this.field_6399.addCuboid(-1.1F, -1.0F, -2.1F, 3, 8, 4);
        this.field_6399.setPivot(-4.0F, 9.0F, -8.0F);
        this.field_6400 = new ModelPart(this, 60, 41);
        this.field_6400.addCuboid(-1.1F, 0.0F, -1.6F, 3, 5, 3);
        this.field_6400.setPivot(-4.0F, 16.0F, -8.0F);
        this.field_6401 = new ModelPart(this, 60, 51);
        this.field_6401.addCuboid(-1.6F, 5.1F, -2.1F, 4, 3, 4);
        this.field_6401.setPivot(-4.0F, 16.0F, -8.0F);
        this.field_6415 = new ModelPart(this, 0, 0);
        this.field_6415.addCuboid(-2.5F, -10.0F, -1.5F, 5, 5, 7);
        this.field_6415.setPivot(0.0F, 4.0F, -10.0F);
        this.method_5706(this.field_6415, (float) (Math.PI / 6), 0.0F, 0.0F);
        this.field_6416 = new ModelPart(this, 24, 18);
        this.field_6416.addCuboid(-2.0F, -10.0F, -7.0F, 4, 3, 6);
        this.field_6416.setPivot(0.0F, 3.95F, -10.0F);
        this.method_5706(this.field_6416, (float) (Math.PI / 6), 0.0F, 0.0F);
        this.field_6417 = new ModelPart(this, 24, 27);
        this.field_6417.addCuboid(-2.0F, -7.0F, -6.5F, 4, 2, 5);
        this.field_6417.setPivot(0.0F, 4.0F, -10.0F);
        this.method_5706(this.field_6417, (float) (Math.PI / 6), 0.0F, 0.0F);
        this.field_6415.add(this.field_6416);
        this.field_6415.add(this.field_6417);
        this.field_6418 = new ModelPart(this, 0, 0);
        this.field_6418.addCuboid(0.45F, -12.0F, 4.0F, 2, 3, 1);
        this.field_6418.setPivot(0.0F, 4.0F, -10.0F);
        this.method_5706(this.field_6418, (float) (Math.PI / 6), 0.0F, 0.0F);
        this.field_6419 = new ModelPart(this, 0, 0);
        this.field_6419.addCuboid(-2.45F, -12.0F, 4.0F, 2, 3, 1);
        this.field_6419.setPivot(0.0F, 4.0F, -10.0F);
        this.method_5706(this.field_6419, (float) (Math.PI / 6), 0.0F, 0.0F);
        this.field_6420 = new ModelPart(this, 0, 12);
        this.field_6420.addCuboid(-2.0F, -16.0F, 4.0F, 2, 7, 1);
        this.field_6420.setPivot(0.0F, 4.0F, -10.0F);
        this.method_5706(this.field_6420, (float) (Math.PI / 6), 0.0F, (float) (Math.PI / 12));
        this.field_6421 = new ModelPart(this, 0, 12);
        this.field_6421.addCuboid(0.0F, -16.0F, 4.0F, 2, 7, 1);
        this.field_6421.setPivot(0.0F, 4.0F, -10.0F);
        this.method_5706(this.field_6421, (float) (Math.PI / 6), 0.0F, (float) (-Math.PI / 12));
        this.field_6422 = new ModelPart(this, 0, 12);
        this.field_6422.addCuboid(-2.05F, -9.8F, -2.0F, 4, 14, 8);
        this.field_6422.setPivot(0.0F, 4.0F, -10.0F);
        this.method_5706(this.field_6422, (float) (Math.PI / 6), 0.0F, 0.0F);
        this.field_6402 = new ModelPart(this, 0, 34);
        this.field_6402.addCuboid(-3.0F, 0.0F, 0.0F, 8, 8, 3);
        this.field_6402.setPivot(-7.5F, 3.0F, 10.0F);
        this.method_5706(this.field_6402, 0.0F, (float) (Math.PI / 2), 0.0F);
        this.field_6403 = new ModelPart(this, 0, 47);
        this.field_6403.addCuboid(-3.0F, 0.0F, 0.0F, 8, 8, 3);
        this.field_6403.setPivot(4.5F, 3.0F, 10.0F);
        this.method_5706(this.field_6403, 0.0F, (float) (Math.PI / 2), 0.0F);
        this.field_6404 = new ModelPart(this, 80, 0);
        this.field_6404.addCuboid(-5.0F, 0.0F, -3.0F, 10, 1, 8);
        this.field_6404.setPivot(0.0F, 2.0F, 2.0F);
        this.field_6405 = new ModelPart(this, 106, 9);
        this.field_6405.addCuboid(-1.5F, -1.0F, -3.0F, 3, 1, 2);
        this.field_6405.setPivot(0.0F, 2.0F, 2.0F);
        this.field_6406 = new ModelPart(this, 80, 9);
        this.field_6406.addCuboid(-4.0F, -1.0F, 3.0F, 8, 1, 2);
        this.field_6406.setPivot(0.0F, 2.0F, 2.0F);
        this.field_6408 = new ModelPart(this, 74, 0);
        this.field_6408.addCuboid(-0.5F, 6.0F, -1.0F, 1, 2, 2);
        this.field_6408.setPivot(5.0F, 3.0F, 2.0F);
        this.field_6407 = new ModelPart(this, 70, 0);
        this.field_6407.addCuboid(-0.5F, 0.0F, -0.5F, 1, 6, 1);
        this.field_6407.setPivot(5.0F, 3.0F, 2.0F);
        this.field_6410 = new ModelPart(this, 74, 4);
        this.field_6410.addCuboid(-0.5F, 6.0F, -1.0F, 1, 2, 2);
        this.field_6410.setPivot(-5.0F, 3.0F, 2.0F);
        this.field_6409 = new ModelPart(this, 80, 0);
        this.field_6409.addCuboid(-0.5F, 0.0F, -0.5F, 1, 6, 1);
        this.field_6409.setPivot(-5.0F, 3.0F, 2.0F);
        this.field_6411 = new ModelPart(this, 74, 13);
        this.field_6411.addCuboid(1.5F, -8.0F, -4.0F, 1, 2, 2);
        this.field_6411.setPivot(0.0F, 4.0F, -10.0F);
        this.method_5706(this.field_6411, (float) (Math.PI / 6), 0.0F, 0.0F);
        this.field_6412 = new ModelPart(this, 74, 13);
        this.field_6412.addCuboid(-2.5F, -8.0F, -4.0F, 1, 2, 2);
        this.field_6412.setPivot(0.0F, 4.0F, -10.0F);
        this.method_5706(this.field_6412, (float) (Math.PI / 6), 0.0F, 0.0F);
        this.field_6413 = new ModelPart(this, 44, 10);
        this.field_6413.addCuboid(2.6F, -6.0F, -6.0F, 0, 3, 16);
        this.field_6413.setPivot(0.0F, 4.0F, -10.0F);
        this.field_6414 = new ModelPart(this, 44, 5);
        this.field_6414.addCuboid(-2.6F, -6.0F, -6.0F, 0, 3, 16);
        this.field_6414.setPivot(0.0F, 4.0F, -10.0F);
        this.field_6424 = new ModelPart(this, 58, 0);
        this.field_6424.addCuboid(-1.0F, -11.5F, 5.0F, 2, 16, 4);
        this.field_6424.setPivot(0.0F, 4.0F, -10.0F);
        this.method_5706(this.field_6424, (float) (Math.PI / 6), 0.0F, 0.0F);
        this.field_6423 = new ModelPart(this, 80, 12);
        this.field_6423.addCuboid(-2.5F, -10.1F, -7.0F, 5, 5, 12, 0.2F);
        this.field_6423.setPivot(0.0F, 4.0F, -10.0F);
        this.method_5706(this.field_6423, (float) (Math.PI / 6), 0.0F, 0.0F);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        HorseBaseEntity var8 = (HorseBaseEntity)var1;
        int var9 = var8.getType();
        float var10 = var8.method_6289(0.0F);
        boolean var11 = var8.method_6237();
        boolean var12 = var11 && var8.isSaddled();
        boolean var13 = var11 && var8.hasChest();
        boolean var14 = var9 == 1 || var9 == 2;
        float var15 = var8.method_6256();
        boolean var16 = var8.rider != null;
        if (var12) {
            this.field_6423.render(var7);
            this.field_6404.render(var7);
            this.field_6405.render(var7);
            this.field_6406.render(var7);
            this.field_6407.render(var7);
            this.field_6408.render(var7);
            this.field_6409.render(var7);
            this.field_6410.render(var7);
            this.field_6411.render(var7);
            this.field_6412.render(var7);
            if (var16) {
                this.field_6413.render(var7);
                this.field_6414.render(var7);
            }
        }

        if (!var11) {
            GlStateManager.pushMatrix();
            GlStateManager.scale(var15, 0.5F + var15 * 0.5F, var15);
            GlStateManager.translate(0.0F, 0.95F * (1.0F - var15), 0.0F);
        }

        this.field_6429.render(var7);
        this.field_6430.render(var7);
        this.field_6431.render(var7);
        this.field_6432.render(var7);
        this.field_6433.render(var7);
        this.field_6434.render(var7);
        this.field_6396.render(var7);
        this.field_6397.render(var7);
        this.field_6398.render(var7);
        this.field_6399.render(var7);
        this.field_6400.render(var7);
        this.field_6401.render(var7);
        if (!var11) {
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            GlStateManager.scale(var15, var15, var15);
            GlStateManager.translate(0.0F, 1.35F * (1.0F - var15), 0.0F);
        }

        this.torso.render(var7);
        this.head.render(var7);
        this.field_6427.render(var7);
        this.field_6428.render(var7);
        this.field_6422.render(var7);
        this.field_6424.render(var7);
        if (!var11) {
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            float var17 = 0.5F + var15 * var15 * 0.5F;
            GlStateManager.scale(var17, var17, var17);
            if (var10 <= 0.0F) {
                GlStateManager.translate(0.0F, 1.35F * (1.0F - var15), 0.0F);
            } else {
                GlStateManager.translate(0.0F, 0.9F * (1.0F - var15) * var10 + 1.35F * (1.0F - var15) * (1.0F - var10), 0.15F * (1.0F - var15) * var10);
            }
        }

        if (var14) {
            this.field_6420.render(var7);
            this.field_6421.render(var7);
        } else {
            this.field_6418.render(var7);
            this.field_6419.render(var7);
        }

        this.field_6415.render(var7);
        if (!var11) {
            GlStateManager.popMatrix();
        }

        if (var13) {
            this.field_6402.render(var7);
            this.field_6403.render(var7);
        }
    }

    private void method_5706(ModelPart var1, float var2, float var3, float var4) {
        var1.posX = var2;
        var1.posY = var3;
        var1.posZ = var4;
    }

    private float method_5705(float var1, float var2, float var3) {
        float var4 = var2 - var1;

        while (var4 < -180.0F) {
            var4 += 360.0F;
        }

        while (var4 >= 180.0F) {
            var4 -= 360.0F;
        }

        return var1 + var3 * var4;
    }

    @Override
    public void animateModel(LivingEntity var1, float var2, float var3, float var4) {
        super.animateModel(var1, var2, var3, var4);
        float var5 = this.method_5705(var1.prevBodyYaw, var1.bodyYaw, var4);
        float var6 = this.method_5705(var1.prevHeadYaw, var1.headYaw, var4);
        float var7 = var1.prevPitch + (var1.pitch - var1.prevPitch) * var4;
        float var8 = var6 - var5;
        float var9 = var7 / (180.0F / (float)Math.PI);
        if (var8 > 20.0F) {
            var8 = 20.0F;
        }

        if (var8 < -20.0F) {
            var8 = -20.0F;
        }

        if (var3 > 0.2F) {
            var9 += MathHelper.cos(var2 * 0.4F) * 0.15F * var3;
        }

        HorseBaseEntity var10 = (HorseBaseEntity)var1;
        float var11 = var10.method_6289(var4);
        float var12 = var10.getAngryAnimationProgress(var4);
        float var13 = 1.0F - var12;
        float var14 = var10.getEatingAnimationProgress(var4);
        boolean var15 = var10.field_6897 != 0;
        boolean var16 = var10.isSaddled();
        boolean var17 = var10.rider != null;
        float var18 = var1.ticksAlive + var4;
        float var19 = MathHelper.cos(var2 * 0.6662F + (float) Math.PI);
        float var20 = var19 * 0.8F * var3;
        this.field_6415.pivotY = 4.0F;
        this.field_6415.pivotZ = -10.0F;
        this.head.pivotY = 3.0F;
        this.field_6427.pivotZ = 14.0F;
        this.field_6403.pivotY = 3.0F;
        this.field_6403.pivotZ = 10.0F;
        this.torso.posX = 0.0F;
        this.field_6415.posX = (float) (Math.PI / 6) + var9;
        this.field_6415.posY = var8 / (180.0F / (float)Math.PI);
        this.field_6415.posX = var12 * ((float) (Math.PI / 12) + var9) + var11 * 2.18166F + (1.0F - Math.max(var12, var11)) * this.field_6415.posX;
        this.field_6415.posY = var12 * var8 / (180.0F / (float)Math.PI) + (1.0F - Math.max(var12, var11)) * this.field_6415.posY;
        this.field_6415.pivotY = var12 * -6.0F + var11 * 11.0F + (1.0F - Math.max(var12, var11)) * this.field_6415.pivotY;
        this.field_6415.pivotZ = var12 * -1.0F + var11 * -10.0F + (1.0F - Math.max(var12, var11)) * this.field_6415.pivotZ;
        this.head.pivotY = var12 * 9.0F + var13 * this.head.pivotY;
        this.field_6427.pivotZ = var12 * 18.0F + var13 * this.field_6427.pivotZ;
        this.field_6403.pivotY = var12 * 5.5F + var13 * this.field_6403.pivotY;
        this.field_6403.pivotZ = var12 * 15.0F + var13 * this.field_6403.pivotZ;
        this.torso.posX = var12 * -45.0F / (180.0F / (float)Math.PI) + var13 * this.torso.posX;
        this.field_6418.pivotY = this.field_6415.pivotY;
        this.field_6419.pivotY = this.field_6415.pivotY;
        this.field_6420.pivotY = this.field_6415.pivotY;
        this.field_6421.pivotY = this.field_6415.pivotY;
        this.field_6422.pivotY = this.field_6415.pivotY;
        this.field_6416.pivotY = 0.02F;
        this.field_6417.pivotY = 0.0F;
        this.field_6424.pivotY = this.field_6415.pivotY;
        this.field_6418.pivotZ = this.field_6415.pivotZ;
        this.field_6419.pivotZ = this.field_6415.pivotZ;
        this.field_6420.pivotZ = this.field_6415.pivotZ;
        this.field_6421.pivotZ = this.field_6415.pivotZ;
        this.field_6422.pivotZ = this.field_6415.pivotZ;
        this.field_6416.pivotZ = 0.02F - var14 * 1.0F;
        this.field_6417.pivotZ = 0.0F + var14 * 1.0F;
        this.field_6424.pivotZ = this.field_6415.pivotZ;
        this.field_6418.posX = this.field_6415.posX;
        this.field_6419.posX = this.field_6415.posX;
        this.field_6420.posX = this.field_6415.posX;
        this.field_6421.posX = this.field_6415.posX;
        this.field_6422.posX = this.field_6415.posX;
        this.field_6416.posX = 0.0F - 0.09424778F * var14;
        this.field_6417.posX = 0.0F + (float) (Math.PI / 20) * var14;
        this.field_6424.posX = this.field_6415.posX;
        this.field_6418.posY = this.field_6415.posY;
        this.field_6419.posY = this.field_6415.posY;
        this.field_6420.posY = this.field_6415.posY;
        this.field_6421.posY = this.field_6415.posY;
        this.field_6422.posY = this.field_6415.posY;
        this.field_6416.posY = 0.0F;
        this.field_6417.posY = 0.0F;
        this.field_6424.posY = this.field_6415.posY;
        this.field_6402.posX = var20 / 5.0F;
        this.field_6403.posX = -var20 / 5.0F;
        float var21 = (float) (Math.PI / 2);
        float var22 = (float) (Math.PI * 3.0 / 2.0);
        float var23 = (float) (-Math.PI / 3);
        float var24 = (float) (Math.PI / 12) * var12;
        float var25 = MathHelper.cos(var18 * 0.6F + (float) Math.PI);
        this.field_6396.pivotY = -2.0F * var12 + 9.0F * var13;
        this.field_6396.pivotZ = -2.0F * var12 + -8.0F * var13;
        this.field_6399.pivotY = this.field_6396.pivotY;
        this.field_6399.pivotZ = this.field_6396.pivotZ;
        this.field_6430.pivotY = this.field_6429.pivotY + MathHelper.sin((float) (Math.PI / 2) + var24 + var13 * -var19 * 0.5F * var3) * 7.0F;
        this.field_6430.pivotZ = this.field_6429.pivotZ + MathHelper.cos((float) (Math.PI * 3.0 / 2.0) + var24 + var13 * -var19 * 0.5F * var3) * 7.0F;
        this.field_6433.pivotY = this.field_6432.pivotY + MathHelper.sin((float) (Math.PI / 2) + var24 + var13 * var19 * 0.5F * var3) * 7.0F;
        this.field_6433.pivotZ = this.field_6432.pivotZ + MathHelper.cos((float) (Math.PI * 3.0 / 2.0) + var24 + var13 * var19 * 0.5F * var3) * 7.0F;
        float var26 = ((float) (-Math.PI / 3) + var25) * var12 + var20 * var13;
        float var27 = ((float) (-Math.PI / 3) + -var25) * var12 + -var20 * var13;
        this.field_6397.pivotY = this.field_6396.pivotY + MathHelper.sin((float) (Math.PI / 2) + var26) * 7.0F;
        this.field_6397.pivotZ = this.field_6396.pivotZ + MathHelper.cos((float) (Math.PI * 3.0 / 2.0) + var26) * 7.0F;
        this.field_6400.pivotY = this.field_6399.pivotY + MathHelper.sin((float) (Math.PI / 2) + var27) * 7.0F;
        this.field_6400.pivotZ = this.field_6399.pivotZ + MathHelper.cos((float) (Math.PI * 3.0 / 2.0) + var27) * 7.0F;
        this.field_6429.posX = var24 + -var19 * 0.5F * var3 * var13;
        this.field_6430.posX = -0.08726646F * var12 + (-var19 * 0.5F * var3 - Math.max(0.0F, var19 * 0.5F * var3)) * var13;
        this.field_6431.posX = this.field_6430.posX;
        this.field_6432.posX = var24 + var19 * 0.5F * var3 * var13;
        this.field_6433.posX = -0.08726646F * var12 + (var19 * 0.5F * var3 - Math.max(0.0F, -var19 * 0.5F * var3)) * var13;
        this.field_6434.posX = this.field_6433.posX;
        this.field_6396.posX = var26;
        this.field_6397.posX = (this.field_6396.posX + (float) Math.PI * Math.max(0.0F, 0.2F + var25 * 0.2F)) * var12
            + (var20 + Math.max(0.0F, var19 * 0.5F * var3)) * var13;
        this.field_6398.posX = this.field_6397.posX;
        this.field_6399.posX = var27;
        this.field_6400.posX = (this.field_6399.posX + (float) Math.PI * Math.max(0.0F, 0.2F - var25 * 0.2F)) * var12
            + (-var20 + Math.max(0.0F, -var19 * 0.5F * var3)) * var13;
        this.field_6401.posX = this.field_6400.posX;
        this.field_6431.pivotY = this.field_6430.pivotY;
        this.field_6431.pivotZ = this.field_6430.pivotZ;
        this.field_6434.pivotY = this.field_6433.pivotY;
        this.field_6434.pivotZ = this.field_6433.pivotZ;
        this.field_6398.pivotY = this.field_6397.pivotY;
        this.field_6398.pivotZ = this.field_6397.pivotZ;
        this.field_6401.pivotY = this.field_6400.pivotY;
        this.field_6401.pivotZ = this.field_6400.pivotZ;
        if (var16) {
            this.field_6404.pivotY = var12 * 0.5F + var13 * 2.0F;
            this.field_6404.pivotZ = var12 * 11.0F + var13 * 2.0F;
            this.field_6405.pivotY = this.field_6404.pivotY;
            this.field_6406.pivotY = this.field_6404.pivotY;
            this.field_6407.pivotY = this.field_6404.pivotY;
            this.field_6409.pivotY = this.field_6404.pivotY;
            this.field_6408.pivotY = this.field_6404.pivotY;
            this.field_6410.pivotY = this.field_6404.pivotY;
            this.field_6402.pivotY = this.field_6403.pivotY;
            this.field_6405.pivotZ = this.field_6404.pivotZ;
            this.field_6406.pivotZ = this.field_6404.pivotZ;
            this.field_6407.pivotZ = this.field_6404.pivotZ;
            this.field_6409.pivotZ = this.field_6404.pivotZ;
            this.field_6408.pivotZ = this.field_6404.pivotZ;
            this.field_6410.pivotZ = this.field_6404.pivotZ;
            this.field_6402.pivotZ = this.field_6403.pivotZ;
            this.field_6404.posX = this.torso.posX;
            this.field_6405.posX = this.torso.posX;
            this.field_6406.posX = this.torso.posX;
            this.field_6413.pivotY = this.field_6415.pivotY;
            this.field_6414.pivotY = this.field_6415.pivotY;
            this.field_6423.pivotY = this.field_6415.pivotY;
            this.field_6411.pivotY = this.field_6415.pivotY;
            this.field_6412.pivotY = this.field_6415.pivotY;
            this.field_6413.pivotZ = this.field_6415.pivotZ;
            this.field_6414.pivotZ = this.field_6415.pivotZ;
            this.field_6423.pivotZ = this.field_6415.pivotZ;
            this.field_6411.pivotZ = this.field_6415.pivotZ;
            this.field_6412.pivotZ = this.field_6415.pivotZ;
            this.field_6413.posX = var9;
            this.field_6414.posX = var9;
            this.field_6423.posX = this.field_6415.posX;
            this.field_6411.posX = this.field_6415.posX;
            this.field_6412.posX = this.field_6415.posX;
            this.field_6423.posY = this.field_6415.posY;
            this.field_6411.posY = this.field_6415.posY;
            this.field_6413.posY = this.field_6415.posY;
            this.field_6412.posY = this.field_6415.posY;
            this.field_6414.posY = this.field_6415.posY;
            if (var17) {
                this.field_6407.posX = (float) (-Math.PI / 3);
                this.field_6408.posX = (float) (-Math.PI / 3);
                this.field_6409.posX = (float) (-Math.PI / 3);
                this.field_6410.posX = (float) (-Math.PI / 3);
                this.field_6407.posZ = 0.0F;
                this.field_6408.posZ = 0.0F;
                this.field_6409.posZ = 0.0F;
                this.field_6410.posZ = 0.0F;
            } else {
                this.field_6407.posX = var20 / 3.0F;
                this.field_6408.posX = var20 / 3.0F;
                this.field_6409.posX = var20 / 3.0F;
                this.field_6410.posX = var20 / 3.0F;
                this.field_6407.posZ = var20 / 5.0F;
                this.field_6408.posZ = var20 / 5.0F;
                this.field_6409.posZ = -var20 / 5.0F;
                this.field_6410.posZ = -var20 / 5.0F;
            }
        }

        var21 = -1.3089F + var3 * 1.5F;
        if (var21 > 0.0F) {
            var21 = 0.0F;
        }

        if (var15) {
            this.head.posY = MathHelper.cos(var18 * 0.7F);
            var21 = 0.0F;
        } else {
            this.head.posY = 0.0F;
        }

        this.field_6427.posY = this.head.posY;
        this.field_6428.posY = this.head.posY;
        this.field_6427.pivotY = this.head.pivotY;
        this.field_6428.pivotY = this.head.pivotY;
        this.field_6427.pivotZ = this.head.pivotZ;
        this.field_6428.pivotZ = this.head.pivotZ;
        this.head.posX = var21;
        this.field_6427.posX = var21;
        this.field_6428.posX = -0.2618F + var21;
    }
}

