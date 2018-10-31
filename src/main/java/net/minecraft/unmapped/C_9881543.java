package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.OcelotModel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;

@Environment(EnvType.CLIENT)
public class C_9881543 extends OcelotModel {
    private float f_9081190;
    private float f_1632958;
    private float f_4777581;

    public C_9881543(float f) {
        super(f);
    }

    @Override
    public void prepare(LivingEntity livingEntity, float f, float g, float h) {
        OcelotEntity ocelotEntity = (OcelotEntity)livingEntity;
        this.f_9081190 = ocelotEntity.m_7213306(h);
        this.f_1632958 = ocelotEntity.m_7937406(h);
        this.f_4777581 = ocelotEntity.m_7499363(h);
        if (this.f_9081190 <= 0.0F) {
            this.head.rotationX = 0.0F;
            this.head.rotationZ = 0.0F;
            this.frontLeftLeg.rotationX = 0.0F;
            this.frontLeftLeg.rotationZ = 0.0F;
            this.frontrightLeg.rotationX = 0.0F;
            this.frontrightLeg.rotationZ = 0.0F;
            this.frontrightLeg.x = -1.2F;
            this.backLeftLeg.rotationX = 0.0F;
            this.backRightLeg.rotationX = 0.0F;
            this.backRightLeg.rotationZ = 0.0F;
            this.backRightLeg.x = -1.1F;
            this.backRightLeg.y = 18.0F;
        }

        super.prepare(livingEntity, f, g, h);
        if (ocelotEntity.isSitting()) {
            this.body.rotationX = (float) (Math.PI / 4);
            this.body.y += -4.0F;
            this.body.z += 5.0F;
            this.head.y += -3.3F;
            this.head.z++;
            this.upperTail.y += 8.0F;
            this.upperTail.z += -2.0F;
            this.lowerTail.y += 2.0F;
            this.lowerTail.z += -0.8F;
            this.upperTail.rotationX = 1.7278761F;
            this.lowerTail.rotationX = 2.670354F;
            this.frontLeftLeg.rotationX = (float) (-Math.PI / 20);
            this.frontLeftLeg.y = 15.8F;
            this.frontLeftLeg.z = -7.0F;
            this.frontrightLeg.rotationX = (float) (-Math.PI / 20);
            this.frontrightLeg.y = 15.8F;
            this.frontrightLeg.z = -7.0F;
            this.backLeftLeg.rotationX = (float) (-Math.PI / 2);
            this.backLeftLeg.y = 21.0F;
            this.backLeftLeg.z = 1.0F;
            this.backRightLeg.rotationX = (float) (-Math.PI / 2);
            this.backRightLeg.y = 21.0F;
            this.backRightLeg.z = 1.0F;
            this.state = 3;
        }
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        super.setupAnimation(f, g, h, i, j, k, entity);
        if (this.f_9081190 > 0.0F) {
            this.head.rotationZ = this.m_0789111(this.head.rotationZ, -1.2707963F, this.f_9081190);
            this.head.rotationY = this.m_0789111(this.head.rotationY, 1.2707963F, this.f_9081190);
            this.frontLeftLeg.rotationX = -1.2707963F;
            this.frontrightLeg.rotationX = -0.47079635F;
            this.frontrightLeg.rotationZ = -0.2F;
            this.frontrightLeg.x = -0.2F;
            this.backLeftLeg.rotationX = -0.4F;
            this.backRightLeg.rotationX = 0.5F;
            this.backRightLeg.rotationZ = -0.5F;
            this.backRightLeg.x = -0.3F;
            this.backRightLeg.y = 20.0F;
            this.upperTail.rotationX = this.m_0789111(this.upperTail.rotationX, 0.8F, this.f_1632958);
            this.lowerTail.rotationX = this.m_0789111(this.lowerTail.rotationX, -0.4F, this.f_1632958);
        }

        if (this.f_4777581 > 0.0F) {
            this.head.rotationX = this.m_0789111(this.head.rotationX, -0.58177644F, this.f_4777581);
        }
    }

    protected float m_0789111(float f, float g, float h) {
        float i = g - f;

        while (i < (float) -Math.PI) {
            i += (float) (Math.PI * 2);
        }

        while (i >= (float) Math.PI) {
            i -= (float) (Math.PI * 2);
        }

        return f + h * i;
    }
}

