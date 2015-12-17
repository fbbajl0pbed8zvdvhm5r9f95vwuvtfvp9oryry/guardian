package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BoatModel extends Model {
    public ModelPart[] parts = new ModelPart[5];
    public ModelPart[] paddles = new ModelPart[2];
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
        this.m_62941647(k, m);
    }

    private void m_62941647(int i, int j) {
        GlStateManager.newList(this.f_77194246, 4864);
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION);
        int k = j / 2;
        int l = (i - 4) / 2;
        bufferBuilder.vertex(k / 16.0F, -0.1875, l / 16.0F).nextVertex();
        bufferBuilder.vertex(-k / 16.0F, -0.1875, l / 16.0F).nextVertex();
        bufferBuilder.vertex(-k / 16.0F, -0.1875, -l / 16.0F).nextVertex();
        bufferBuilder.vertex(k / 16.0F, -0.1875, -l / 16.0F).nextVertex();
        Tesselator.getInstance().end();
        GlStateManager.endList();
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        BoatEntity boatEntity = (BoatEntity)entity;
        this.setupAnimation(f, g, h, i, j, k, entity);

        for (int l = 0; l < 5; l++) {
            this.parts[l].render(k);
        }

        GlStateManager.colorMask(false, false, false, false);
        GlStateManager.callList(this.f_77194246);
        GlStateManager.colorMask(true, true, true, true);
        this.animatePaddle(boatEntity, Arm.LEFT, k, f);
        this.animatePaddle(boatEntity, Arm.RIGHT, k, f);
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

    void animatePaddle(BoatEntity boatEntity, Arm arm, float f, float g) {
        float h = 40.0F;
        float i = boatEntity.interpolatePaddlePhase(arm, g) * h;
        ModelPart modelPart = this.paddles[arm.ordinal()];
        modelPart.rotationX = (float)MathHelper.clampedLerp((float) (-Math.PI / 3), (float) (-Math.PI / 12), (MathHelper.sin(-i) + 1.0F) / 2.0F);
        modelPart.rotationY = (float)MathHelper.clampedLerp((float) (-Math.PI / 4), (float) (Math.PI / 4), (MathHelper.sin(-i + 1.0F) + 1.0F) / 2.0F);
        if (arm == Arm.RIGHT) {
            modelPart.rotationY = (float) Math.PI - modelPart.rotationY;
        }

        modelPart.render(f);
    }
}

