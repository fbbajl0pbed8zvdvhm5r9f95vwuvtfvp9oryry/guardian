package net.minecraft.client.render.model.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class ElytraModel<T extends LivingEntity> extends Model<T> {
    private final ModelPart leftWing;
    private final ModelPart rightWing = new ModelPart(this, 22, 0);

    public ElytraModel() {
        this.rightWing.addBox(-10.0F, 0.0F, 0.0F, 10, 20, 2, 1.0F);
        this.leftWing = new ModelPart(this, 22, 0);
        this.leftWing.flipped = true;
        this.leftWing.addBox(0.0F, 0.0F, 0.0F, 10, 20, 2, 1.0F);
    }

    public void render(T livingEntity, float f, float g, float h, float i, float j, float k) {
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableCull();
        if (livingEntity.isBaby()) {
            GlStateManager.pushMatrix();
            GlStateManager.scalef(0.5F, 0.5F, 0.5F);
            GlStateManager.translatef(0.0F, 1.5F, -0.1F);
            this.rightWing.render(k);
            this.leftWing.render(k);
            GlStateManager.popMatrix();
        } else {
            this.rightWing.render(k);
            this.leftWing.render(k);
        }
    }

    public void setup(T livingEntity, float f, float g, float h, float i, float j, float k) {
        super.setup(livingEntity, f, g, h, i, j, k);
        float l = (float) (Math.PI / 12);
        float m = (float) (-Math.PI / 12);
        float n = 0.0F;
        float o = 0.0F;
        if (livingEntity.isFallFlying()) {
            float p = 1.0F;
            if (livingEntity.velocityY < 0.0) {
                Vec3d vec3d = new Vec3d(livingEntity.velocityX, livingEntity.velocityY, livingEntity.velocityZ).normalize();
                p = 1.0F - (float)Math.pow(-vec3d.y, 1.5);
            }

            l = p * (float) (Math.PI / 9) + (1.0F - p) * l;
            m = p * (float) (-Math.PI / 2) + (1.0F - p) * m;
        } else if (livingEntity.isSneaking()) {
            l = (float) (Math.PI * 2.0 / 9.0);
            m = (float) (-Math.PI / 4);
            n = 3.0F;
            o = 0.08726646F;
        }

        this.rightWing.x = 5.0F;
        this.rightWing.y = n;
        if (livingEntity instanceof ClientPlayerEntity) {
            ClientPlayerEntity clientPlayerEntity = (ClientPlayerEntity)livingEntity;
            clientPlayerEntity.elytraPitch = (float)(clientPlayerEntity.elytraPitch + (l - clientPlayerEntity.elytraPitch) * 0.1);
            clientPlayerEntity.elytraYaw = (float)(clientPlayerEntity.elytraYaw + (o - clientPlayerEntity.elytraYaw) * 0.1);
            clientPlayerEntity.elytraRoll = (float)(clientPlayerEntity.elytraRoll + (m - clientPlayerEntity.elytraRoll) * 0.1);
            this.rightWing.rotationX = clientPlayerEntity.elytraPitch;
            this.rightWing.rotationY = clientPlayerEntity.elytraYaw;
            this.rightWing.rotationZ = clientPlayerEntity.elytraRoll;
        } else {
            this.rightWing.rotationX = l;
            this.rightWing.rotationZ = m;
            this.rightWing.rotationY = o;
        }

        this.leftWing.x = -this.rightWing.x;
        this.leftWing.rotationY = -this.rightWing.rotationY;
        this.leftWing.y = this.rightWing.y;
        this.leftWing.rotationX = this.rightWing.rotationX;
        this.leftWing.rotationZ = -this.rightWing.rotationZ;
    }
}

