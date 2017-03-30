package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ParrotModel extends Model {
    ModelPart body;
    ModelPart tail;
    ModelPart leftWing;
    ModelPart rightWing;
    ModelPart head1;
    ModelPart head2;
    ModelPart beak1;
    ModelPart beak2;
    ModelPart feather;
    ModelPart leftLeg;
    ModelPart rightLeg;

    public ParrotModel() {
        this.textureWidth = 32;
        this.textureHeight = 32;
        this.body = new ModelPart(this, 2, 8);
        this.body.addBox(-1.5F, 0.0F, -1.5F, 3, 6, 3);
        this.body.setPos(0.0F, 16.5F, -3.0F);
        this.tail = new ModelPart(this, 22, 1);
        this.tail.addBox(-1.5F, -1.0F, -1.0F, 3, 4, 1);
        this.tail.setPos(0.0F, 21.07252F, 1.164379F);
        this.leftWing = new ModelPart(this, 19, 8);
        this.leftWing.addBox(-0.5F, 0.0F, -1.5F, 1, 5, 3);
        this.leftWing.setPos(1.5F, 16.94028F, -2.76304F);
        this.rightWing = new ModelPart(this, 19, 8);
        this.rightWing.addBox(-0.5F, 0.0F, -1.5F, 1, 5, 3);
        this.rightWing.setPos(-1.5F, 16.94028F, -2.76304F);
        this.head1 = new ModelPart(this, 2, 2);
        this.head1.addBox(-1.0F, -1.5F, -1.0F, 2, 3, 2);
        this.head1.setPos(0.0F, 15.69028F, -2.76304F);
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
        this.head1.y = 15.69028F + l;
        this.feather.rotationX = -0.2214267F;
        this.tail.rotationX = 1.015263F + MathHelper.cos(f * 0.6662F) * 0.3F * g;
        this.tail.y = 21.07252F + l;
        this.body.rotationX = 0.4937387F;
        this.body.y = 16.5F + l;
        this.leftWing.rotationX = (float) (-Math.PI * 2.0 / 9.0);
        this.leftWing.rotationY = (float) -Math.PI;
        this.leftWing.rotationZ = -0.08726645F - h;
        this.leftWing.y = 16.94028F + l;
        this.rightWing.rotationX = -0.6981316F;
        this.rightWing.rotationY = (float) -Math.PI;
        this.rightWing.rotationZ = 0.08726645F + h;
        this.rightWing.y = 16.94028F + l;
        this.leftLeg.rotationX = -0.0298601F;
        this.leftLeg.y = 22.0F + l;
        this.rightLeg.rotationX = -0.0298601F;
        this.rightLeg.y = 22.0F + l;
        if (entity.world.getBlockState(new BlockPos(entity.x, entity.y, entity.z).down()).isFullBlock()) {
            this.leftLeg.rotationX = this.leftLeg.rotationX + MathHelper.cos(f * 0.6662F) * 1.4F * g;
            this.rightLeg.rotationX = this.rightLeg.rotationX + MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g;
        } else {
            this.leftLeg.rotationX += (float) (Math.PI / 9);
            this.rightLeg.rotationX += (float) (Math.PI / 9);
        }
    }
}

