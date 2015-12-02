package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.ShulkerEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ShulkerModel extends Model {
    private ModelPart base;
    private ModelPart lid;
    public ModelPart head;

    public ShulkerModel() {
        this.textureHeight = 64;
        this.textureWidth = 64;
        this.lid = new ModelPart(this);
        this.base = new ModelPart(this);
        this.head = new ModelPart(this);
        this.lid.setTextureCoords(0, 0).addBox(-8.0F, -16.0F, -8.0F, 16, 12, 16);
        this.lid.setPos(0.0F, 24.0F, 0.0F);
        this.base.setTextureCoords(0, 28).addBox(-8.0F, -8.0F, -8.0F, 16, 8, 16);
        this.base.setPos(0.0F, 24.0F, 0.0F);
        this.head.setTextureCoords(0, 52).addBox(-3.0F, 0.0F, -3.0F, 6, 6, 6);
        this.head.setPos(0.0F, 12.0F, 0.0F);
    }

    public int m_23612629() {
        return 28;
    }

    @Override
    public void prepare(LivingEntity livingEntity, float f, float g, float h) {
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        ShulkerEntity shulkerEntity = (ShulkerEntity)entity;
        float l = h - shulkerEntity.ticks;
        float m = (0.5F + shulkerEntity.getOpenProgress(l)) * (float) Math.PI;
        float n = -1.0F + MathHelper.sin(m);
        float o = 0.0F;
        if (m > (float) Math.PI) {
            o = MathHelper.sin(h * 0.1F) * 0.7F;
        }

        this.lid.setPos(0.0F, 16.0F + MathHelper.sin(m) * 8.0F + o, 0.0F);
        if (shulkerEntity.getOpenProgress(l) > 0.3F) {
            this.lid.rotationY = n * n * n * n * (float) Math.PI * 0.125F;
        } else {
            this.lid.rotationY = 0.0F;
        }

        float p = 180.0F / (float)Math.PI;
        this.head.rotationX = j / (180.0F / (float)Math.PI);
        this.head.rotationY = i / (180.0F / (float)Math.PI);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.base.render(k);
        this.lid.render(k);
    }
}

