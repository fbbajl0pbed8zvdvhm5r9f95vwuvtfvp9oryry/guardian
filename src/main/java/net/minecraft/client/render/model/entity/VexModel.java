package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.mob.monster.illager.VexEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class VexModel extends HumanoidModel {
    protected ModelPart leftWing;
    protected ModelPart rightWing;

    public VexModel() {
        this(0.0F);
    }

    public VexModel(float f) {
        super(f, 0.0F, 64, 64);
        this.leftLeg.visible = false;
        this.hat.visible = false;
        this.rightLeg = new ModelPart(this, 32, 0);
        this.rightLeg.addBox(-1.0F, -1.0F, -2.0F, 6, 10, 4, 0.0F);
        this.rightLeg.setPos(-1.9F, 12.0F, 0.0F);
        this.rightWing = new ModelPart(this, 0, 32);
        this.rightWing.addBox(-20.0F, 0.0F, 0.0F, 20, 12, 1);
        this.leftWing = new ModelPart(this, 0, 32);
        this.leftWing.flipped = true;
        this.leftWing.addBox(0.0F, 0.0F, 0.0F, 20, 12, 1);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        super.render(entity, f, g, h, i, j, k);
        this.rightWing.render(k);
        this.leftWing.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        super.setupAnimation(f, g, h, i, j, k, entity);
        VexEntity vexEntity = (VexEntity)entity;
        if (vexEntity.isCharging()) {
            if (vexEntity.getMainArm() == Arm.RIGHT) {
                this.rightArm.rotationX = 3.7699115F;
            } else {
                this.leftArm.rotationX = 3.7699115F;
            }
        }

        this.rightLeg.rotationX += (float) (Math.PI / 5);
        this.rightWing.z = 2.0F;
        this.leftWing.z = 2.0F;
        this.rightWing.y = 1.0F;
        this.leftWing.y = 1.0F;
        this.rightWing.rotationY = 0.47123894F + MathHelper.cos(h * 0.8F) * (float) Math.PI * 0.05F;
        this.leftWing.rotationY = -this.rightWing.rotationY;
        this.leftWing.rotationZ = -0.47123894F;
        this.leftWing.rotationX = 0.47123894F;
        this.rightWing.rotationX = 0.47123894F;
        this.rightWing.rotationZ = 0.47123894F;
    }

    public int getVersion() {
        return 23;
    }
}

