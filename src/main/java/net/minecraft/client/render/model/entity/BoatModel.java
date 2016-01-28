package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BoatModel extends Model implements WaterEffect {
    public ModelPart[] parts = new ModelPart[5];
    public ModelPart[] paddles = new ModelPart[2];
    public ModelPart water;
    private int f_77194246 = MemoryTracker.getLists(1);

    public BoatModel() {
        this.parts[0] = new ModelPart(this, 0, 0).setTextureSize(128, 64);
        this.parts[1] = new ModelPart(this, 0, 19).setTextureSize(128, 64);
        this.parts[2] = new ModelPart(this, 0, 27).setTextureSize(128, 64);
        this.parts[3] = new ModelPart(this, 0, 35).setTextureSize(128, 64);
        this.parts[4] = new ModelPart(this, 0, 43).setTextureSize(128, 64);
        int i = 32;
        int j = 6;
        int k = 20;
        int l = 4;
        int m = 28;
        this.parts[0].addBox(-m / 2, -k / 2 + 1, -3.0F, m, k - 4, 3, 0.0F);
        this.parts[0].setPos(0.0F, l - 1, 1.0F);
        this.parts[1].addBox(-i / 2 + 3, -j - 1, -1.0F, k - 2, j, 2, 0.0F);
        this.parts[1].setPos(-i / 2 + 1, l, 4.0F);
        this.parts[2].addBox(-i / 2 + 8, -j - 1, -1.0F, k - 4, j, 2, 0.0F);
        this.parts[2].setPos(i / 2 - 1, l, 0.0F);
        this.parts[3].addBox(-i / 2 + 2, -j - 1, -1.0F, i - 4, j, 2, 0.0F);
        this.parts[3].setPos(0.0F, l, -k / 2 + 1);
        this.parts[4].addBox(-i / 2 + 2, -j - 1, -1.0F, i - 4, j, 2, 0.0F);
        this.parts[4].setPos(0.0F, l, k / 2 - 1);
        this.parts[0].rotationX = (float) (Math.PI / 2);
        this.parts[1].rotationY = (float) (Math.PI * 3.0 / 2.0);
        this.parts[2].rotationY = (float) (Math.PI / 2);
        this.parts[3].rotationY = (float) Math.PI;
        this.paddles[0] = this.makePaddle(true);
        this.paddles[0].setPos(3.0F, -5.0F, 9.0F);
        this.paddles[1] = this.makePaddle(false);
        this.paddles[1].setPos(3.0F, -5.0F, -9.0F);
        this.paddles[1].rotationY = (float) Math.PI;
        this.paddles[0].rotationZ = this.paddles[1].rotationZ = (float) (Math.PI / 16);
        this.water = new ModelPart(this, 0, 0).setTextureSize(128, 64);
        this.water.addBox(-m / 2, -k / 2 + 1, -3.0F, m, k - 4, 3, 0.0F);
        this.water.setPos(0.0F, l - 7, 1.0F);
        this.water.rotationX = (float) (Math.PI / 2);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        GlStateManager.rotatef(90.0F, 0.0F, 1.0F, 0.0F);
        BoatEntity boatEntity = (BoatEntity)entity;
        this.setupAnimation(f, g, h, i, j, k, entity);

        for (int l = 0; l < 5; l++) {
            this.parts[l].render(k);
        }

        this.animatePaddle(boatEntity, 0, k, f);
        this.animatePaddle(boatEntity, 1, k, f);
    }

    @Override
    public void renderSecondPass(Entity entity, float f, float g, float h, float i, float j, float k) {
        GlStateManager.rotatef(90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.colorMask(false, false, false, false);
        this.water.render(k);
        GlStateManager.colorMask(true, true, true, true);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
    }

    ModelPart makePaddle(boolean bl) {
        ModelPart modelPart = new ModelPart(this, 62, bl ? 0 : 20).setTextureSize(128, 64);
        int i = 20;
        int j = 7;
        int k = 6;
        float f = -5.0F;
        modelPart.addBox(-1.0F, 0.0F, f, 2, 2, i - 2);
        modelPart.addBox(bl ? -1.001F : 0.001F, -k / 2, i - j + f, 1, k, j);
        return modelPart;
    }

    void animatePaddle(BoatEntity boatEntity, int i, float f, float g) {
        float h = 40.0F;
        float j = boatEntity.interpolatePaddlePhase(i, g) * h;
        ModelPart modelPart = this.paddles[i];
        modelPart.rotationX = (float)MathHelper.clampedLerp((float) (-Math.PI / 3), (float) (-Math.PI / 12), (MathHelper.sin(-j) + 1.0F) / 2.0F);
        modelPart.rotationY = (float)MathHelper.clampedLerp((float) (-Math.PI / 4), (float) (Math.PI / 4), (MathHelper.sin(-j + 1.0F) + 1.0F) / 2.0F);
        if (i == 1) {
            modelPart.rotationY = (float) Math.PI - modelPart.rotationY;
        }

        modelPart.render(f);
    }
}

