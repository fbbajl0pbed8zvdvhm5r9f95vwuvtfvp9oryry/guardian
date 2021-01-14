package net.minecraft.client.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.animal.PolarBear;

@Environment(EnvType.CLIENT)
public class PolarBearModel<T extends PolarBear> extends QuadrupedModel<T> {
    public PolarBearModel() {
        super(12, 0.0F, true, 16.0F, 4.0F, 2.25F, 2.0F, 24);
        this.texWidth = 128;
        this.texHeight = 64;
        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-3.5F, -3.0F, -3.0F, 7.0F, 7.0F, 7.0F, 0.0F);
        this.head.setPos(0.0F, 10.0F, -16.0F);
        this.head.texOffs(0, 44).addBox(-2.5F, 1.0F, -6.0F, 5.0F, 3.0F, 3.0F, 0.0F);
        this.head.texOffs(26, 0).addBox(-4.5F, -4.0F, -1.0F, 2.0F, 2.0F, 1.0F, 0.0F);
        ModelPart modelPart = this.head.texOffs(26, 0);
        modelPart.mirror = true;
        modelPart.addBox(2.5F, -4.0F, -1.0F, 2.0F, 2.0F, 1.0F, 0.0F);
        this.body = new ModelPart(this);
        this.body.texOffs(0, 19).addBox(-5.0F, -13.0F, -7.0F, 14.0F, 14.0F, 11.0F, 0.0F);
        this.body.texOffs(39, 0).addBox(-4.0F, -25.0F, -7.0F, 12.0F, 12.0F, 10.0F, 0.0F);
        this.body.setPos(-2.0F, 9.0F, 12.0F);
        int i = 10;
        this.leg0 = new ModelPart(this, 50, 22);
        this.leg0.addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 8.0F, 0.0F);
        this.leg0.setPos(-3.5F, 14.0F, 6.0F);
        this.leg1 = new ModelPart(this, 50, 22);
        this.leg1.addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 8.0F, 0.0F);
        this.leg1.setPos(3.5F, 14.0F, 6.0F);
        this.leg2 = new ModelPart(this, 50, 40);
        this.leg2.addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 6.0F, 0.0F);
        this.leg2.setPos(-2.5F, 14.0F, -7.0F);
        this.leg3 = new ModelPart(this, 50, 40);
        this.leg3.addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 6.0F, 0.0F);
        this.leg3.setPos(2.5F, 14.0F, -7.0F);
        this.leg0.x--;
        this.leg1.x++;
        this.leg0.z += 0.0F;
        this.leg1.z += 0.0F;
        this.leg2.x--;
        this.leg3.x++;
        this.leg2.z--;
        this.leg3.z--;
    }

    /**
     * Sets this entity's model rotation angles
     */
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        float f = ageInTicks - entity.tickCount;
        float g = entity.getStandingAnimationScale(f);
        g *= g;
        float h = 1.0F - g;
        this.body.xRot = (float) (Math.PI / 2) - g * (float) Math.PI * 0.35F;
        this.body.y = 9.0F * h + 11.0F * g;
        this.leg2.y = 14.0F * h - 6.0F * g;
        this.leg2.z = -8.0F * h - 4.0F * g;
        this.leg2.xRot -= g * (float) Math.PI * 0.45F;
        this.leg3.y = this.leg2.y;
        this.leg3.z = this.leg2.z;
        this.leg3.xRot -= g * (float) Math.PI * 0.45F;
        if (this.young) {
            this.head.y = 10.0F * h - 9.0F * g;
            this.head.z = -16.0F * h - 7.0F * g;
        } else {
            this.head.y = 10.0F * h - 14.0F * g;
            this.head.z = -16.0F * h - 3.0F * g;
        }

        this.head.xRot += g * (float) Math.PI * 0.15F;
    }
}

