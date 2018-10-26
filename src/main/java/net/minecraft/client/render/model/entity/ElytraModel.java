package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class ElytraModel extends Model {
    private final ModelPart leftWing;
    private final ModelPart rightWing = new ModelPart(this, 22, 0);

    public ElytraModel() {
        this.rightWing.addBox(-10.0F, 0.0F, 0.0F, 10, 20, 2, 1.0F);
        this.leftWing = new ModelPart(this, 22, 0);
        this.leftWing.flipped = true;
        this.leftWing.addBox(0.0F, 0.0F, 0.0F, 10, 20, 2, 1.0F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableCull();
        if (entity instanceof LivingEntity && ((LivingEntity)entity).isBaby()) {
            GlStateManager.m_55305366();
            GlStateManager.m_77345436(0.5F, 0.5F, 0.5F);
            GlStateManager.m_36201038(0.0F, 1.5F, -0.1F);
            this.rightWing.render(k);
            this.leftWing.render(k);
            GlStateManager.m_23590488();
        } else {
            this.rightWing.render(k);
            this.leftWing.render(k);
        }
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        super.setupAnimation(f, g, h, i, j, k, entity);
        float l = (float) (Math.PI / 12);
        float m = (float) (-Math.PI / 12);
        float n = 0.0F;
        float o = 0.0F;
        if (entity instanceof LivingEntity && ((LivingEntity)entity).isFallFlying()) {
            float p = 1.0F;
            if (entity.velocityY < 0.0) {
                Vec3d vec3d = new Vec3d(entity.velocityX, entity.velocityY, entity.velocityZ).normalize();
                p = 1.0F - (float)Math.pow(-vec3d.y, 1.5);
            }

            l = p * (float) (Math.PI / 9) + (1.0F - p) * l;
            m = p * (float) (-Math.PI / 2) + (1.0F - p) * m;
        } else if (entity.isSneaking()) {
            l = (float) (Math.PI * 2.0 / 9.0);
            m = (float) (-Math.PI / 4);
            n = 3.0F;
            o = 0.08726646F;
        }

        this.rightWing.x = 5.0F;
        this.rightWing.y = n;
        if (entity instanceof ClientPlayerEntity) {
            ClientPlayerEntity clientPlayerEntity = (ClientPlayerEntity)entity;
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

