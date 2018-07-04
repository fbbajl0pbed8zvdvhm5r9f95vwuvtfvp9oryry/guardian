package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.water.DolphinEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class DolphinModel extends Model {
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart fin;

    public DolphinModel() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        float f = 18.0F;
        float g = -8.0F;
        this.body = new ModelPart(this, 22, 0);
        this.body.addBox(-4.0F, -7.0F, 0.0F, 8, 7, 13);
        this.body.setPos(0.0F, 22.0F, -5.0F);
        ModelPart modelPart = new ModelPart(this, 51, 0);
        modelPart.addBox(-0.5F, 0.0F, 8.0F, 1, 4, 5);
        modelPart.rotationX = (float) (Math.PI / 3);
        this.body.addChild(modelPart);
        ModelPart modelPart2 = new ModelPart(this, 48, 20);
        modelPart2.flipped = true;
        modelPart2.addBox(-0.5F, -4.0F, 0.0F, 1, 4, 7);
        modelPart2.setPos(2.0F, -2.0F, 4.0F);
        modelPart2.rotationX = (float) (Math.PI / 3);
        modelPart2.rotationZ = (float) (Math.PI * 2.0 / 3.0);
        this.body.addChild(modelPart2);
        ModelPart modelPart3 = new ModelPart(this, 48, 20);
        modelPart3.addBox(-0.5F, -4.0F, 0.0F, 1, 4, 7);
        modelPart3.setPos(-2.0F, -2.0F, 4.0F);
        modelPart3.rotationX = (float) (Math.PI / 3);
        modelPart3.rotationZ = (float) (-Math.PI * 2.0 / 3.0);
        this.body.addChild(modelPart3);
        this.tail = new ModelPart(this, 0, 19);
        this.tail.addBox(-2.0F, -2.5F, 0.0F, 4, 5, 11);
        this.tail.setPos(0.0F, -2.5F, 11.0F);
        this.tail.rotationX = -0.10471976F;
        this.body.addChild(this.tail);
        this.fin = new ModelPart(this, 19, 20);
        this.fin.addBox(-5.0F, -0.5F, 0.0F, 10, 1, 6);
        this.fin.setPos(0.0F, 0.0F, 9.0F);
        this.fin.rotationX = 0.0F;
        this.tail.addChild(this.fin);
        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-4.0F, -3.0F, -3.0F, 8, 7, 6);
        this.head.setPos(0.0F, -4.0F, -3.0F);
        ModelPart modelPart4 = new ModelPart(this, 0, 13);
        modelPart4.addBox(-1.0F, 2.0F, -7.0F, 2, 2, 4);
        this.head.addChild(modelPart4);
        this.body.addChild(this.head);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.body.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        this.body.rotationX = j * (float) (Math.PI / 180.0);
        this.body.rotationY = i * (float) (Math.PI / 180.0);
        if (entity instanceof DolphinEntity) {
            DolphinEntity dolphinEntity = (DolphinEntity)entity;
            if (dolphinEntity.velocityX != 0.0 || dolphinEntity.velocityZ != 0.0) {
                this.body.rotationX = this.body.rotationX + (-0.05F + -0.05F * MathHelper.cos(h * 0.3F));
                this.tail.rotationX = -0.1F * MathHelper.cos(h * 0.3F);
                this.fin.rotationX = -0.2F * MathHelper.cos(h * 0.3F);
            }
        }
    }
}

