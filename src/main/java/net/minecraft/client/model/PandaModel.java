package net.minecraft.client.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Panda;

@Environment(EnvType.CLIENT)
public class PandaModel<T extends Panda> extends QuadrupedModel<T> {
    private float sitAmount;
    private float lieOnBackAmount;
    private float rollAmount;

    public PandaModel(int i, float f) {
        super(i, f, true, 23.0F, 4.8F, 2.7F, 3.0F, 49);
        this.texWidth = 64;
        this.texHeight = 64;
        this.head = new ModelPart(this, 0, 6);
        this.head.addBox(-6.5F, -5.0F, -4.0F, 13.0F, 10.0F, 9.0F);
        this.head.setPos(0.0F, 11.5F, -17.0F);
        this.head.texOffs(45, 16).addBox(-3.5F, 0.0F, -6.0F, 7.0F, 5.0F, 2.0F);
        this.head.texOffs(52, 25).addBox(-8.5F, -8.0F, -1.0F, 5.0F, 4.0F, 1.0F);
        this.head.texOffs(52, 25).addBox(3.5F, -8.0F, -1.0F, 5.0F, 4.0F, 1.0F);
        this.body = new ModelPart(this, 0, 25);
        this.body.addBox(-9.5F, -13.0F, -6.5F, 19.0F, 26.0F, 13.0F);
        this.body.setPos(0.0F, 10.0F, 0.0F);
        int j = 9;
        int k = 6;
        this.leg0 = new ModelPart(this, 40, 0);
        this.leg0.addBox(-3.0F, 0.0F, -3.0F, 6.0F, 9.0F, 6.0F);
        this.leg0.setPos(-5.5F, 15.0F, 9.0F);
        this.leg1 = new ModelPart(this, 40, 0);
        this.leg1.addBox(-3.0F, 0.0F, -3.0F, 6.0F, 9.0F, 6.0F);
        this.leg1.setPos(5.5F, 15.0F, 9.0F);
        this.leg2 = new ModelPart(this, 40, 0);
        this.leg2.addBox(-3.0F, 0.0F, -3.0F, 6.0F, 9.0F, 6.0F);
        this.leg2.setPos(-5.5F, 15.0F, -9.0F);
        this.leg3 = new ModelPart(this, 40, 0);
        this.leg3.addBox(-3.0F, 0.0F, -3.0F, 6.0F, 9.0F, 6.0F);
        this.leg3.setPos(5.5F, 15.0F, -9.0F);
    }

    public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
        super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
        this.sitAmount = entity.getSitAmount(partialTick);
        this.lieOnBackAmount = entity.getLieOnBackAmount(partialTick);
        this.rollAmount = entity.isBaby() ? 0.0F : entity.getRollAmount(partialTick);
    }

    /**
     * Sets this entity's model rotation angles
     */
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        boolean bl = entity.getUnhappyCounter() > 0;
        boolean bl2 = entity.isSneezing();
        int i = entity.getSneezeCounter();
        boolean bl3 = entity.isEating();
        boolean bl4 = entity.isScared();
        if (bl) {
            this.head.yRot = 0.35F * Mth.sin(0.6F * ageInTicks);
            this.head.zRot = 0.35F * Mth.sin(0.6F * ageInTicks);
            this.leg2.xRot = -0.75F * Mth.sin(0.3F * ageInTicks);
            this.leg3.xRot = 0.75F * Mth.sin(0.3F * ageInTicks);
        } else {
            this.head.zRot = 0.0F;
        }

        if (bl2) {
            if (i < 15) {
                this.head.xRot = (float) (-Math.PI / 4) * i / 14.0F;
            } else if (i < 20) {
                float f = (i - 15) / 5;
                this.head.xRot = (float) (-Math.PI / 4) + (float) (Math.PI / 4) * f;
            }
        }

        if (this.sitAmount > 0.0F) {
            this.body.xRot = ModelUtils.rotlerpRad(this.body.xRot, 1.7407963F, this.sitAmount);
            this.head.xRot = ModelUtils.rotlerpRad(this.head.xRot, (float) (Math.PI / 2), this.sitAmount);
            this.leg2.zRot = -0.27079642F;
            this.leg3.zRot = 0.27079642F;
            this.leg0.zRot = 0.5707964F;
            this.leg1.zRot = -0.5707964F;
            if (bl3) {
                this.head.xRot = (float) (Math.PI / 2) + 0.2F * Mth.sin(ageInTicks * 0.6F);
                this.leg2.xRot = -0.4F - 0.2F * Mth.sin(ageInTicks * 0.6F);
                this.leg3.xRot = -0.4F - 0.2F * Mth.sin(ageInTicks * 0.6F);
            }

            if (bl4) {
                this.head.xRot = 2.1707964F;
                this.leg2.xRot = -0.9F;
                this.leg3.xRot = -0.9F;
            }
        } else {
            this.leg0.zRot = 0.0F;
            this.leg1.zRot = 0.0F;
            this.leg2.zRot = 0.0F;
            this.leg3.zRot = 0.0F;
        }

        if (this.lieOnBackAmount > 0.0F) {
            this.leg0.xRot = -0.6F * Mth.sin(ageInTicks * 0.15F);
            this.leg1.xRot = 0.6F * Mth.sin(ageInTicks * 0.15F);
            this.leg2.xRot = 0.3F * Mth.sin(ageInTicks * 0.25F);
            this.leg3.xRot = -0.3F * Mth.sin(ageInTicks * 0.25F);
            this.head.xRot = ModelUtils.rotlerpRad(this.head.xRot, (float) (Math.PI / 2), this.lieOnBackAmount);
        }

        if (this.rollAmount > 0.0F) {
            this.head.xRot = ModelUtils.rotlerpRad(this.head.xRot, 2.0561945F, this.rollAmount);
            this.leg0.xRot = -0.5F * Mth.sin(ageInTicks * 0.5F);
            this.leg1.xRot = 0.5F * Mth.sin(ageInTicks * 0.5F);
            this.leg2.xRot = 0.5F * Mth.sin(ageInTicks * 0.5F);
            this.leg3.xRot = -0.5F * Mth.sin(ageInTicks * 0.5F);
        }
    }
}

