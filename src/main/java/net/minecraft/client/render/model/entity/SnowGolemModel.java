package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class SnowGolemModel extends Model {
    private final ModelPart top;
    private final ModelPart bottom;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;

    public SnowGolemModel() {
        float f = 4.0F;
        float g = 0.0F;
        this.head = new ModelPart(this, 0, 0).setTextureSize(64, 64);
        this.head.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, -0.5F);
        this.head.setPos(0.0F, 4.0F, 0.0F);
        this.rightArm = new ModelPart(this, 32, 0).setTextureSize(64, 64);
        this.rightArm.addBox(-1.0F, 0.0F, -1.0F, 12, 2, 2, -0.5F);
        this.rightArm.setPos(0.0F, 6.0F, 0.0F);
        this.leftArm = new ModelPart(this, 32, 0).setTextureSize(64, 64);
        this.leftArm.addBox(-1.0F, 0.0F, -1.0F, 12, 2, 2, -0.5F);
        this.leftArm.setPos(0.0F, 6.0F, 0.0F);
        this.top = new ModelPart(this, 0, 16).setTextureSize(64, 64);
        this.top.addBox(-5.0F, -10.0F, -5.0F, 10, 10, 10, -0.5F);
        this.top.setPos(0.0F, 13.0F, 0.0F);
        this.bottom = new ModelPart(this, 0, 36).setTextureSize(64, 64);
        this.bottom.addBox(-6.0F, -12.0F, -6.0F, 12, 12, 12, -0.5F);
        this.bottom.setPos(0.0F, 24.0F, 0.0F);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        super.setupAnimation(f, g, h, i, j, k, entity);
        this.head.rotationY = i * (float) (Math.PI / 180.0);
        this.head.rotationX = j * (float) (Math.PI / 180.0);
        this.top.rotationY = i * (float) (Math.PI / 180.0) * 0.25F;
        float l = MathHelper.sin(this.top.rotationY);
        float m = MathHelper.cos(this.top.rotationY);
        this.rightArm.rotationZ = 1.0F;
        this.leftArm.rotationZ = -1.0F;
        this.rightArm.rotationY = 0.0F + this.top.rotationY;
        this.leftArm.rotationY = (float) Math.PI + this.top.rotationY;
        this.rightArm.x = m * 5.0F;
        this.rightArm.z = -l * 5.0F;
        this.leftArm.x = -m * 5.0F;
        this.leftArm.z = l * 5.0F;
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        this.top.render(k);
        this.bottom.render(k);
        this.head.render(k);
        this.rightArm.render(k);
        this.leftArm.render(k);
    }

    public ModelPart getHead() {
        return this.head;
    }
}

