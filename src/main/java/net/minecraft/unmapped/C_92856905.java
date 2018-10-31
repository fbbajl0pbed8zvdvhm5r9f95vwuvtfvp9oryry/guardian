package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.OcelotModel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;

@Environment(EnvType.CLIENT)
public class C_92856905 extends OcelotModel {
    private float f_58301850;
    private float f_90355123;
    private float f_28257712;

    public C_92856905(float f) {
        super(f);
    }

    @Override
    public void prepare(LivingEntity livingEntity, float f, float g, float h) {
        OcelotEntity ocelotEntity = (OcelotEntity)livingEntity;
        this.f_58301850 = ocelotEntity.m_06523084(h);
        this.f_90355123 = ocelotEntity.m_33401177(h);
        this.f_28257712 = ocelotEntity.m_12470971(h);
        if (this.f_58301850 <= 0.0F) {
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
        if (this.f_58301850 > 0.0F) {
            this.head.rotationZ = this.m_95278712(this.head.rotationZ, -1.2707963F, this.f_58301850);
            this.head.rotationY = this.m_95278712(this.head.rotationY, 1.2707963F, this.f_58301850);
            this.frontLeftLeg.rotationX = -1.2707963F;
            this.frontrightLeg.rotationX = -0.47079635F;
            this.frontrightLeg.rotationZ = -0.2F;
            this.frontrightLeg.x = -0.2F;
            this.backLeftLeg.rotationX = -0.4F;
            this.backRightLeg.rotationX = 0.5F;
            this.backRightLeg.rotationZ = -0.5F;
            this.backRightLeg.x = -0.3F;
            this.backRightLeg.y = 20.0F;
            this.upperTail.rotationX = this.m_95278712(this.upperTail.rotationX, 0.8F, this.f_90355123);
            this.lowerTail.rotationX = this.m_95278712(this.lowerTail.rotationX, -0.4F, this.f_90355123);
        }

        if (this.f_28257712 > 0.0F) {
            this.head.rotationX = this.m_95278712(this.head.rotationX, -0.58177644F, this.f_28257712);
        }
    }

    protected float m_95278712(float f, float g, float h) {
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

