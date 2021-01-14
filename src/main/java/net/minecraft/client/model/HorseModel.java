package net.minecraft.client.model;

import com.google.common.collect.ImmutableList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.horse.AbstractHorse;

@Environment(EnvType.CLIENT)
public class HorseModel<T extends AbstractHorse> extends AgeableListModel<T> {
    protected final ModelPart body;
    protected final ModelPart headParts;
    private final ModelPart leg1;
    private final ModelPart leg2;
    private final ModelPart leg3;
    private final ModelPart leg4;
    private final ModelPart babyLeg1;
    private final ModelPart babyLeg2;
    private final ModelPart babyLeg3;
    private final ModelPart babyLeg4;
    private final ModelPart tail;
    private final ModelPart[] saddleParts;
    private final ModelPart[] ridingParts;

    public HorseModel(float f) {
        super(true, 16.2F, 1.36F, 2.7272F, 2.0F, 20.0F);
        this.texWidth = 64;
        this.texHeight = 64;
        this.body = new ModelPart(this, 0, 32);
        this.body.addBox(-5.0F, -8.0F, -17.0F, 10.0F, 10.0F, 22.0F, 0.05F);
        this.body.setPos(0.0F, 11.0F, 5.0F);
        this.headParts = new ModelPart(this, 0, 35);
        this.headParts.addBox(-2.05F, -6.0F, -2.0F, 4.0F, 12.0F, 7.0F);
        this.headParts.xRot = (float) (Math.PI / 6);
        ModelPart modelPart = new ModelPart(this, 0, 13);
        modelPart.addBox(-3.0F, -11.0F, -2.0F, 6.0F, 5.0F, 7.0F, f);
        ModelPart modelPart2 = new ModelPart(this, 56, 36);
        modelPart2.addBox(-1.0F, -11.0F, 5.01F, 2.0F, 16.0F, 2.0F, f);
        ModelPart modelPart3 = new ModelPart(this, 0, 25);
        modelPart3.addBox(-2.0F, -11.0F, -7.0F, 4.0F, 5.0F, 5.0F, f);
        this.headParts.addChild(modelPart);
        this.headParts.addChild(modelPart2);
        this.headParts.addChild(modelPart3);
        this.addEarModels(this.headParts);
        this.leg1 = new ModelPart(this, 48, 21);
        this.leg1.mirror = true;
        this.leg1.addBox(-3.0F, -1.01F, -1.0F, 4.0F, 11.0F, 4.0F, f);
        this.leg1.setPos(4.0F, 14.0F, 7.0F);
        this.leg2 = new ModelPart(this, 48, 21);
        this.leg2.addBox(-1.0F, -1.01F, -1.0F, 4.0F, 11.0F, 4.0F, f);
        this.leg2.setPos(-4.0F, 14.0F, 7.0F);
        this.leg3 = new ModelPart(this, 48, 21);
        this.leg3.mirror = true;
        this.leg3.addBox(-3.0F, -1.01F, -1.9F, 4.0F, 11.0F, 4.0F, f);
        this.leg3.setPos(4.0F, 6.0F, -12.0F);
        this.leg4 = new ModelPart(this, 48, 21);
        this.leg4.addBox(-1.0F, -1.01F, -1.9F, 4.0F, 11.0F, 4.0F, f);
        this.leg4.setPos(-4.0F, 6.0F, -12.0F);
        float g = 5.5F;
        this.babyLeg1 = new ModelPart(this, 48, 21);
        this.babyLeg1.mirror = true;
        this.babyLeg1.addBox(-3.0F, -1.01F, -1.0F, 4.0F, 11.0F, 4.0F, f, f + 5.5F, f);
        this.babyLeg1.setPos(4.0F, 14.0F, 7.0F);
        this.babyLeg2 = new ModelPart(this, 48, 21);
        this.babyLeg2.addBox(-1.0F, -1.01F, -1.0F, 4.0F, 11.0F, 4.0F, f, f + 5.5F, f);
        this.babyLeg2.setPos(-4.0F, 14.0F, 7.0F);
        this.babyLeg3 = new ModelPart(this, 48, 21);
        this.babyLeg3.mirror = true;
        this.babyLeg3.addBox(-3.0F, -1.01F, -1.9F, 4.0F, 11.0F, 4.0F, f, f + 5.5F, f);
        this.babyLeg3.setPos(4.0F, 6.0F, -12.0F);
        this.babyLeg4 = new ModelPart(this, 48, 21);
        this.babyLeg4.addBox(-1.0F, -1.01F, -1.9F, 4.0F, 11.0F, 4.0F, f, f + 5.5F, f);
        this.babyLeg4.setPos(-4.0F, 6.0F, -12.0F);
        this.tail = new ModelPart(this, 42, 36);
        this.tail.addBox(-1.5F, 0.0F, 0.0F, 3.0F, 14.0F, 4.0F, f);
        this.tail.setPos(0.0F, -5.0F, 2.0F);
        this.tail.xRot = (float) (Math.PI / 6);
        this.body.addChild(this.tail);
        ModelPart modelPart4 = new ModelPart(this, 26, 0);
        modelPart4.addBox(-5.0F, -8.0F, -9.0F, 10.0F, 9.0F, 9.0F, 0.5F);
        this.body.addChild(modelPart4);
        ModelPart modelPart5 = new ModelPart(this, 29, 5);
        modelPart5.addBox(2.0F, -9.0F, -6.0F, 1.0F, 2.0F, 2.0F, f);
        this.headParts.addChild(modelPart5);
        ModelPart modelPart6 = new ModelPart(this, 29, 5);
        modelPart6.addBox(-3.0F, -9.0F, -6.0F, 1.0F, 2.0F, 2.0F, f);
        this.headParts.addChild(modelPart6);
        ModelPart modelPart7 = new ModelPart(this, 32, 2);
        modelPart7.addBox(3.1F, -6.0F, -8.0F, 0.0F, 3.0F, 16.0F, f);
        modelPart7.xRot = (float) (-Math.PI / 6);
        this.headParts.addChild(modelPart7);
        ModelPart modelPart8 = new ModelPart(this, 32, 2);
        modelPart8.addBox(-3.1F, -6.0F, -8.0F, 0.0F, 3.0F, 16.0F, f);
        modelPart8.xRot = (float) (-Math.PI / 6);
        this.headParts.addChild(modelPart8);
        ModelPart modelPart9 = new ModelPart(this, 1, 1);
        modelPart9.addBox(-3.0F, -11.0F, -1.9F, 6.0F, 5.0F, 6.0F, 0.2F);
        this.headParts.addChild(modelPart9);
        ModelPart modelPart10 = new ModelPart(this, 19, 0);
        modelPart10.addBox(-2.0F, -11.0F, -4.0F, 4.0F, 5.0F, 2.0F, 0.2F);
        this.headParts.addChild(modelPart10);
        this.saddleParts = new ModelPart[]{modelPart4, modelPart5, modelPart6, modelPart9, modelPart10};
        this.ridingParts = new ModelPart[]{modelPart7, modelPart8};
    }

    protected void addEarModels(ModelPart modelPart) {
        ModelPart modelPart2 = new ModelPart(this, 19, 16);
        modelPart2.addBox(0.55F, -13.0F, 4.0F, 2.0F, 3.0F, 1.0F, -0.001F);
        ModelPart modelPart3 = new ModelPart(this, 19, 16);
        modelPart3.addBox(-2.55F, -13.0F, 4.0F, 2.0F, 3.0F, 1.0F, -0.001F);
        modelPart.addChild(modelPart2);
        modelPart.addChild(modelPart3);
    }

    /**
     * Sets this entity's model rotation angles
     */
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        boolean bl = entity.isSaddled();
        boolean bl2 = entity.isVehicle();

        for (ModelPart modelPart : this.saddleParts) {
            modelPart.visible = bl;
        }

        for (ModelPart modelPart2 : this.ridingParts) {
            modelPart2.visible = bl2 && bl;
        }

        this.body.y = 11.0F;
    }

    @Override
    public Iterable<ModelPart> headParts() {
        return ImmutableList.of(this.headParts);
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of(this.body, this.leg1, this.leg2, this.leg3, this.leg4, this.babyLeg1, this.babyLeg2, this.babyLeg3, this.babyLeg4);
    }

    public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
        super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
        float f = Mth.rotlerp(entity.yBodyRotO, entity.yBodyRot, partialTick);
        float g = Mth.rotlerp(entity.yHeadRotO, entity.yHeadRot, partialTick);
        float h = Mth.lerp(partialTick, entity.xRotO, entity.xRot);
        float i = g - f;
        float j = h * (float) (Math.PI / 180.0);
        if (i > 20.0F) {
            i = 20.0F;
        }

        if (i < -20.0F) {
            i = -20.0F;
        }

        if (limbSwingAmount > 0.2F) {
            j += Mth.cos(limbSwing * 0.4F) * 0.15F * limbSwingAmount;
        }

        float k = entity.getEatAnim(partialTick);
        float l = entity.getStandAnim(partialTick);
        float m = 1.0F - l;
        float n = entity.getMouthAnim(partialTick);
        boolean bl = entity.tailCounter != 0;
        float o = entity.tickCount + partialTick;
        this.headParts.y = 4.0F;
        this.headParts.z = -12.0F;
        this.body.xRot = 0.0F;
        this.headParts.xRot = (float) (Math.PI / 6) + j;
        this.headParts.yRot = i * (float) (Math.PI / 180.0);
        float p = entity.isInWater() ? 0.2F : 1.0F;
        float q = Mth.cos(p * limbSwing * 0.6662F + (float) Math.PI);
        float r = q * 0.8F * limbSwingAmount;
        float s = (1.0F - Math.max(l, k)) * ((float) (Math.PI / 6) + j + n * Mth.sin(o) * 0.05F);
        this.headParts.xRot = l * ((float) (Math.PI / 12) + j) + k * (2.1816616F + Mth.sin(o) * 0.05F) + s;
        this.headParts.yRot = l * i * (float) (Math.PI / 180.0) + (1.0F - Math.max(l, k)) * this.headParts.yRot;
        this.headParts.y = l * -4.0F + k * 11.0F + (1.0F - Math.max(l, k)) * this.headParts.y;
        this.headParts.z = l * -4.0F + k * -12.0F + (1.0F - Math.max(l, k)) * this.headParts.z;
        this.body.xRot = l * (float) (-Math.PI / 4) + m * this.body.xRot;
        float t = (float) (Math.PI / 12) * l;
        float u = Mth.cos(o * 0.6F + (float) Math.PI);
        this.leg3.y = 2.0F * l + 14.0F * m;
        this.leg3.z = -6.0F * l - 10.0F * m;
        this.leg4.y = this.leg3.y;
        this.leg4.z = this.leg3.z;
        float v = ((float) (-Math.PI / 3) + u) * l + r * m;
        float w = ((float) (-Math.PI / 3) - u) * l - r * m;
        this.leg1.xRot = t - q * 0.5F * limbSwingAmount * m;
        this.leg2.xRot = t + q * 0.5F * limbSwingAmount * m;
        this.leg3.xRot = v;
        this.leg4.xRot = w;
        this.tail.xRot = (float) (Math.PI / 6) + limbSwingAmount * 0.75F;
        this.tail.y = -5.0F + limbSwingAmount;
        this.tail.z = 2.0F + limbSwingAmount * 2.0F;
        if (bl) {
            this.tail.yRot = Mth.cos(o * 0.7F);
        } else {
            this.tail.yRot = 0.0F;
        }

        this.babyLeg1.y = this.leg1.y;
        this.babyLeg1.z = this.leg1.z;
        this.babyLeg1.xRot = this.leg1.xRot;
        this.babyLeg2.y = this.leg2.y;
        this.babyLeg2.z = this.leg2.z;
        this.babyLeg2.xRot = this.leg2.xRot;
        this.babyLeg3.y = this.leg3.y;
        this.babyLeg3.z = this.leg3.z;
        this.babyLeg3.xRot = this.leg3.xRot;
        this.babyLeg4.y = this.leg4.y;
        this.babyLeg4.z = this.leg4.z;
        this.babyLeg4.xRot = this.leg4.xRot;
        boolean bl2 = entity.isBaby();
        this.leg1.visible = !bl2;
        this.leg2.visible = !bl2;
        this.leg3.visible = !bl2;
        this.leg4.visible = !bl2;
        this.babyLeg1.visible = bl2;
        this.babyLeg2.visible = bl2;
        this.babyLeg3.visible = bl2;
        this.babyLeg4.visible = bl2;
        this.body.y = bl2 ? 10.8F : 0.0F;
    }
}

