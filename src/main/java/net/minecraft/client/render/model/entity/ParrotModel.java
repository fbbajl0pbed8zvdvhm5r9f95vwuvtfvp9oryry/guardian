package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.living.mob.passive.animal.tameable.ParrotEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ParrotModel extends Model<ParrotEntity> {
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

    public ParrotModel() {
        this.f_9972380 = 32;
        this.f_9233444 = 32;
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

    public void render(ParrotEntity parrotEntity, float f, float g, float h, float i, float j, float k) {
        this.m_6833993(k);
    }

    public void setup(ParrotEntity parrotEntity, float f, float g, float h, float i, float j, float k) {
        this.m_2318653(m_0192207(parrotEntity), parrotEntity.ticks, f, g, h, i, j);
    }

    public void prepare(ParrotEntity parrotEntity, float f, float g, float h) {
        this.m_6857409(m_0192207(parrotEntity));
    }

    public void m_8306649(float f, float g, float h, float i, float j, int k) {
        this.m_6857409(ParrotModel.State.f_4994253);
        this.m_2318653(ParrotModel.State.f_4994253, k, f, g, 0.0F, h, i);
        this.m_6833993(j);
    }

    private void m_6833993(float f) {
        this.body.render(f);
        this.leftWing.render(f);
        this.rightWing.render(f);
        this.tail.render(f);
        this.head1.render(f);
        this.leftLeg.render(f);
        this.rightLeg.render(f);
    }

    private void m_2318653(ParrotModel.State state, int i, float f, float g, float h, float j, float k) {
        this.head1.rotationX = k * (float) (Math.PI / 180.0);
        this.head1.rotationY = j * (float) (Math.PI / 180.0);
        this.head1.rotationZ = 0.0F;
        this.head1.x = 0.0F;
        this.body.x = 0.0F;
        this.tail.x = 0.0F;
        this.rightWing.x = -1.5F;
        this.leftWing.x = 1.5F;
        switch (state) {
            case SITTING:
                break;
            case PARTY:
                float l = MathHelper.cos(i);
                float m = MathHelper.sin(i);
                this.head1.x = l;
                this.head1.y = 15.69F + m;
                this.head1.rotationX = 0.0F;
                this.head1.rotationY = 0.0F;
                this.head1.rotationZ = MathHelper.sin(i) * 0.4F;
                this.body.x = l;
                this.body.y = 16.5F + m;
                this.leftWing.rotationZ = -0.0873F - h;
                this.leftWing.x = 1.5F + l;
                this.leftWing.y = 16.94F + m;
                this.rightWing.rotationZ = 0.0873F + h;
                this.rightWing.x = -1.5F + l;
                this.rightWing.y = 16.94F + m;
                this.tail.x = l;
                this.tail.y = 21.07F + m;
                break;
            case STANDING:
                this.leftLeg.rotationX = this.leftLeg.rotationX + MathHelper.cos(f * 0.6662F) * 1.4F * g;
                this.rightLeg.rotationX = this.rightLeg.rotationX + MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g;
            case FLYING:
            case f_4994253:
            default:
                float n = h * 0.3F;
                this.head1.y = 15.69F + n;
                this.tail.rotationX = 1.015F + MathHelper.cos(f * 0.6662F) * 0.3F * g;
                this.tail.y = 21.07F + n;
                this.body.y = 16.5F + n;
                this.leftWing.rotationZ = -0.0873F - h;
                this.leftWing.y = 16.94F + n;
                this.rightWing.rotationZ = 0.0873F + h;
                this.rightWing.y = 16.94F + n;
                this.leftLeg.y = 22.0F + n;
                this.rightLeg.y = 22.0F + n;
        }
    }

    private void m_6857409(ParrotModel.State state) {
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
        this.leftLeg.rotationZ = 0.0F;
        this.rightLeg.rotationZ = 0.0F;
        switch (state) {
            case SITTING:
                float f = 1.9F;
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
                break;
            case PARTY:
                this.leftLeg.rotationZ = (float) (-Math.PI / 9);
                this.rightLeg.rotationZ = (float) (Math.PI / 9);
            case STANDING:
            case f_4994253:
            default:
                break;
            case FLYING:
                this.leftLeg.rotationX += (float) (Math.PI * 2.0 / 9.0);
                this.rightLeg.rotationX += (float) (Math.PI * 2.0 / 9.0);
        }
    }

    private static ParrotModel.State m_0192207(ParrotEntity parrotEntity) {
        if (parrotEntity.isPartyParrot()) {
            return ParrotModel.State.PARTY;
        } else if (parrotEntity.isSitting()) {
            return ParrotModel.State.SITTING;
        } else {
            return parrotEntity.isFlying() ? ParrotModel.State.FLYING : ParrotModel.State.STANDING;
        }
    }

    @Environment(EnvType.CLIENT)
    public enum State {
        FLYING,
        STANDING,
        SITTING,
        PARTY,
        f_4994253;
    }
}

