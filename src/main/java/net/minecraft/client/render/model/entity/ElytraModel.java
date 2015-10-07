package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class ElytraModel extends Model {
    private ModelPart leftWing;
    private ModelPart rightWing = new ModelPart(this, 22, 0);

    public ElytraModel() {
        this.rightWing.addBox(-10.0F, 0.0F, 0.0F, 10, 20, 2, 1.0F);
        this.leftWing = new ModelPart(this, 22, 0);
        this.leftWing.flipped = true;
        this.leftWing.addBox(0.0F, 0.0F, 0.0F, 10, 20, 2, 1.0F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.rightWing.render(k);
        this.leftWing.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        super.setupAnimation(f, g, h, i, j, k, entity);
        float l = (float) (Math.PI / 12);
        float m = (float) (-Math.PI / 12);
        if (entity instanceof LivingEntity && ((LivingEntity)entity).isFallFlying()) {
            float n = 1.0F;
            if (entity.velocityY < 0.0) {
                Vec3d vec3d = new Vec3d(entity.velocityX, entity.velocityY, entity.velocityZ).normalize();
                n = 1.0F - (float)Math.pow(-vec3d.y, 1.5);
            }

            l = n * 0.34906587F + (1.0F - n) * l;
            m = n * (float) (-Math.PI / 2) + (1.0F - n) * m;
        }

        this.rightWing.x = 5.0F;
        this.rightWing.rotationY = 0.0F;
        this.rightWing.rotationX = (float)(this.rightWing.rotationX + (l - this.rightWing.rotationX) * 0.1);
        this.rightWing.rotationZ = (float)(this.rightWing.rotationZ + (m - this.rightWing.rotationZ) * 0.1);
        this.leftWing.x = -this.rightWing.x;
        this.leftWing.z = 0.0F;
        this.leftWing.rotationX = this.rightWing.rotationX;
        this.leftWing.rotationY = 0.0F;
        this.leftWing.rotationZ = -this.rightWing.rotationZ;
    }

    @Override
    public void prepare(LivingEntity livingEntity, float f, float g, float h) {
        super.prepare(livingEntity, f, g, h);
    }
}

