package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.ParrotEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ParrotModel extends Model {
    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart head1;
    private final ModelPart head2;
    private final ModelPart beak1;
    private final ModelPart beak2;
    private final ModelPart feather;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private ParrotModel.State state = ParrotModel.State.STANDING;

    public ParrotModel() {
        this.textureWidth = 32;
        this.textureHeight = 32;
        this.body = new ModelPart(this, 2, 8);
        this.body.addBox(-1.5F, 0.0F, -1.5F, 3, 6, 3);
        this.body.setPos(0.0F, 16.5F, -3.0F);
        this.tail = new ModelPart(this, 22, 1);
        this.tail.addBox(-1.5F, -1.0F, -1.0F, 3, 4, 1);
        this.tail.setPos(0.0F, 21.07F, 1.16F);
        this.leftWing = new ModelPart(this, 19, 8);
        this.leftWing.addBox(-0.5F, 0.0F, -1.5F, 1, 5, 3);
        this.leftWing.setPos(1.5F, 16.94F, -2.76F);
        this.rightWing = new ModelPart(this, 19, 8);
        this.rightWing.addBox(-0.5F, 0.0F, -1.5F, 1, 5, 3);
        this.rightWing.setPos(-1.5F, 16.94F, -2.76F);
        this.head1 = new ModelPart(this, 2, 2);
        this.head1.addBox(-1.0F, -1.5F, -1.0F, 2, 3, 2);
        this.head1.setPos(0.0F, 15.69F, -2.76F);
        this.head2 = new ModelPart(this, 10, 0);
        this.head2.addBox(-1.0F, -0.5F, -2.0F, 2, 1, 4);
        this.head2.setPos(0.0F, -2.0F, -1.0F);
        this.head1.addChild(this.head2);
        this.beak1 = new ModelPart(this, 11, 7);
        this.beak1.addBox(-0.5F, -1.0F, -0.5F, 1, 2, 1);
        this.beak1.setPos(0.0F, -0.5F, -1.5F);
        this.head1.addChild(this.beak1);
        this.beak2 = new ModelPart(this, 16, 7);
        this.beak2.addBox(-0.5F, 0.0F, -0.5F, 1, 2, 1);
        this.beak2.setPos(0.0F, -1.75F, -2.45F);
        this.head1.addChild(this.beak2);
        this.feather = new ModelPart(this, 2, 18);
        this.feather.addBox(0.0F, -4.0F, -2.0F, 0, 5, 4);
        this.feather.setPos(0.0F, -2.15F, 0.15F);
        this.head1.addChild(this.feather);
        this.leftLeg = new ModelPart(this, 14, 18);
        this.leftLeg.addBox(-0.5F, 0.0F, -0.5F, 1, 2, 1);
        this.leftLeg.setPos(1.0F, 22.0F, -1.05F);
        this.rightLeg = new ModelPart(this, 14, 18);
        this.rightLeg.addBox(-0.5F, 0.0F, -0.5F, 1, 2, 1);
        this.rightLeg.setPos(-1.0F, 22.0F, -1.05F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.body.render(k);
        this.leftWing.render(k);
        this.rightWing.render(k);
        this.tail.render(k);
        this.head1.render(k);
        this.leftLeg.render(k);
        this.rightLeg.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        float l = h * 0.3F;
        this.head1.rotationX = j * (float) (Math.PI / 180.0);
        this.head1.rotationY = i * (float) (Math.PI / 180.0);
        this.head1.rotationZ = 0.0F;
        this.head1.x = 0.0F;
        this.body.x = 0.0F;
        this.tail.x = 0.0F;
        this.rightWing.x = -1.5F;
        this.leftWing.x = 1.5F;
        if (this.state != ParrotModel.State.SITTING) {
            if (this.state == ParrotModel.State.PARTY) {
                float m = MathHelper.cos(entity.ticks);
                float n = MathHelper.sin(entity.ticks);
                this.head1.x = m;
                this.head1.y = 15.69F + n;
                this.head1.rotationX = 0.0F;
                this.head1.rotationY = 0.0F;
                this.head1.rotationZ = MathHelper.sin(entity.ticks) * 0.4F;
                this.body.x = m;
                this.body.y = 16.5F + n;
                this.leftWing.rotationZ = -0.0873F - h;
                this.leftWing.x = 1.5F + m;
                this.leftWing.y = 16.94F + n;
                this.rightWing.rotationZ = 0.0873F + h;
                this.rightWing.x = -1.5F + m;
                this.rightWing.y = 16.94F + n;
                this.tail.x = m;
                this.tail.y = 21.07F + n;
            } else {
                if (this.state == ParrotModel.State.STANDING) {
                    this.leftLeg.rotationX = this.leftLeg.rotationX + MathHelper.cos(f * 0.6662F) * 1.4F * g;
                    this.rightLeg.rotationX = this.rightLeg.rotationX + MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g;
                }

                this.head1.y = 15.69F + l;
                this.tail.rotationX = 1.015F + MathHelper.cos(f * 0.6662F) * 0.3F * g;
                this.tail.y = 21.07F + l;
                this.body.y = 16.5F + l;
                this.leftWing.rotationZ = -0.0873F - h;
                this.leftWing.y = 16.94F + l;
                this.rightWing.rotationZ = 0.0873F + h;
                this.rightWing.y = 16.94F + l;
                this.leftLeg.y = 22.0F + l;
                this.rightLeg.y = 22.0F + l;
            }
        }
    }

    @Override
    public void prepare(LivingEntity livingEntity, float f, float g, float h) {
        this.feather.rotationX = -0.2214F;
        this.body.rotationX = 0.4937F;
        this.leftWing.rotationX = -0.6981F;
        this.leftWing.rotationY = (float) -Math.PI;
        this.rightWing.rotationX = -0.6981F;
        this.rightWing.rotationY = (float) -Math.PI;
        this.leftLeg.rotationX = -0.0299F;
        this.rightLeg.rotationX = -0.0299F;
        this.leftLeg.y = 22.0F;
        this.rightLeg.y = 22.0F;
        if (livingEntity instanceof ParrotEntity) {
            ParrotEntity parrotEntity = (ParrotEntity)livingEntity;
            if (parrotEntity.isPartyParrot()) {
                this.leftLeg.rotationZ = (float) (-Math.PI / 9);
                this.rightLeg.rotationZ = (float) (Math.PI / 9);
                this.state = ParrotModel.State.PARTY;
                return;
            }

            if (parrotEntity.isSitting()) {
                float i = 1.9F;
                this.head1.y = 17.59F;
                this.tail.rotationX = 1.5388988F;
                this.tail.y = 22.97F;
                this.body.y = 18.4F;
                this.leftWing.rotationZ = -0.0873F;
                this.leftWing.y = 18.84F;
                this.rightWing.rotationZ = 0.0873F;
                this.rightWing.y = 18.84F;
                this.leftLeg.y += 1.9F;
                this.rightLeg.y += 1.9F;
                this.leftLeg.rotationX += (float) (Math.PI / 2);
                this.rightLeg.rotationX += (float) (Math.PI / 2);
                this.state = ParrotModel.State.SITTING;
            } else if (parrotEntity.isFlying()) {
                this.leftLeg.rotationX += (float) (Math.PI * 2.0 / 9.0);
                this.rightLeg.rotationX += (float) (Math.PI * 2.0 / 9.0);
                this.state = ParrotModel.State.FLYING;
            } else {
                this.state = ParrotModel.State.STANDING;
            }

            this.leftLeg.rotationZ = 0.0F;
            this.rightLeg.rotationZ = 0.0F;
        } else {
            this.state = ParrotModel.State.ON_SHOULDER;
        }
    }

    @Environment(EnvType.CLIENT)
    enum State {
        FLYING,
        STANDING,
        SITTING,
        PARTY,
        ON_SHOULDER;
    }
}

