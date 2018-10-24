package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_1698288 extends Model {
    private final ModelPart f_6333478;
    private final ModelPart f_3370997;
    private final ModelPart f_6868526;
    private final ModelPart f_7752370;
    private final ModelPart f_5339563;
    private final ModelPart f_7778224;
    private final ModelPart f_1288094;
    private final ModelPart f_1471080;

    public C_1698288() {
        this.textureWidth = 128;
        this.textureHeight = 128;
        int i = 16;
        float f = 0.0F;
        this.f_1471080 = new ModelPart(this);
        this.f_1471080.setPos(0.0F, -7.0F, -1.5F);
        this.f_1471080.setTextureCoords(68, 73).addBox(-5.0F, -1.0F, -18.0F, 10, 10, 18, 0.0F);
        this.f_6333478 = new ModelPart(this);
        this.f_6333478.setPos(0.0F, 16.0F, -17.0F);
        this.f_6333478.setTextureCoords(0, 0).addBox(-8.0F, -20.0F, -14.0F, 16, 20, 16, 0.0F);
        this.f_6333478.setTextureCoords(0, 0).addBox(-2.0F, -6.0F, -18.0F, 4, 8, 4, 0.0F);
        ModelPart modelPart = new ModelPart(this);
        modelPart.setPos(-10.0F, -14.0F, -8.0F);
        modelPart.setTextureCoords(74, 55).addBox(0.0F, -14.0F, -2.0F, 2, 14, 4, 0.0F);
        modelPart.rotationX = 1.0995574F;
        this.f_6333478.addChild(modelPart);
        ModelPart modelPart2 = new ModelPart(this);
        modelPart2.flipped = true;
        modelPart2.setPos(8.0F, -14.0F, -8.0F);
        modelPart2.setTextureCoords(74, 55).addBox(0.0F, -14.0F, -2.0F, 2, 14, 4, 0.0F);
        modelPart2.rotationX = 1.0995574F;
        this.f_6333478.addChild(modelPart2);
        this.f_3370997 = new ModelPart(this);
        this.f_3370997.setPos(0.0F, -2.0F, 2.0F);
        this.f_3370997.setTextureCoords(0, 36).addBox(-8.0F, 0.0F, -16.0F, 16, 3, 16, 0.0F);
        this.f_6333478.addChild(this.f_3370997);
        this.f_1471080.addChild(this.f_6333478);
        this.f_6868526 = new ModelPart(this);
        this.f_6868526.setTextureCoords(0, 55).addBox(-7.0F, -10.0F, -7.0F, 14, 16, 20, 0.0F);
        this.f_6868526.setTextureCoords(0, 91).addBox(-6.0F, 6.0F, -7.0F, 12, 13, 18, 0.0F);
        this.f_6868526.setPos(0.0F, 1.0F, 2.0F);
        this.f_7752370 = new ModelPart(this, 96, 0);
        this.f_7752370.addBox(-4.0F, 0.0F, -4.0F, 8, 37, 8, 0.0F);
        this.f_7752370.setPos(-8.0F, -13.0F, 18.0F);
        this.f_5339563 = new ModelPart(this, 96, 0);
        this.f_5339563.flipped = true;
        this.f_5339563.addBox(-4.0F, 0.0F, -4.0F, 8, 37, 8, 0.0F);
        this.f_5339563.setPos(8.0F, -13.0F, 18.0F);
        this.f_7778224 = new ModelPart(this, 64, 0);
        this.f_7778224.addBox(-4.0F, 0.0F, -4.0F, 8, 37, 8, 0.0F);
        this.f_7778224.setPos(-8.0F, -13.0F, -5.0F);
        this.f_1288094 = new ModelPart(this, 64, 0);
        this.f_1288094.flipped = true;
        this.f_1288094.addBox(-4.0F, 0.0F, -4.0F, 8, 37, 8, 0.0F);
        this.f_1288094.setPos(8.0F, -13.0F, -5.0F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        this.f_1471080.render(k);
        this.f_6868526.render(k);
        this.f_7752370.render(k);
        this.f_5339563.render(k);
        this.f_7778224.render(k);
        this.f_1288094.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        this.f_6333478.rotationX = j * (float) (Math.PI / 180.0);
        this.f_6333478.rotationY = i * (float) (Math.PI / 180.0);
        this.f_6868526.rotationX = (float) (Math.PI / 2);
        float l = 0.4F * g;
        this.f_7752370.rotationX = MathHelper.cos(f * 0.6662F) * l;
        this.f_5339563.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * l;
        this.f_7778224.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * l;
        this.f_1288094.rotationX = MathHelper.cos(f * 0.6662F) * l;
    }

    @Override
    public void prepare(LivingEntity livingEntity, float f, float g, float h) {
        super.prepare(livingEntity, f, g, h);
        C_9609197 c_9609197 = (C_9609197)livingEntity;
        int i = c_9609197.m_8736531();
        int j = c_9609197.m_8706204();
        int k = 20;
        int l = c_9609197.m_0393997();
        int m = 10;
        if (l > 0) {
            float n = this.m_0129739(l - h, 10.0F);
            float o = (1.0F + n) * 0.5F;
            float p = o * o * o * 12.0F;
            float q = p * MathHelper.sin(this.f_1471080.rotationX);
            this.f_1471080.z = -6.5F + p;
            this.f_1471080.y = -7.0F - q;
            float r = MathHelper.sin((l - h) / 10.0F * (float) Math.PI * 0.25F);
            this.f_3370997.rotationX = (float) (Math.PI / 2) * r;
            if (l > 5) {
                this.f_3370997.rotationX = MathHelper.sin((-4 + l - h) / 4.0F) * (float) Math.PI * 0.4F;
            } else {
                this.f_3370997.rotationX = (float) (Math.PI / 20) * MathHelper.sin((float) Math.PI * (l - h) / 10.0F);
            }
        } else {
            float s = -1.0F;
            float t = -1.0F * MathHelper.sin(this.f_1471080.rotationX);
            this.f_1471080.x = 0.0F;
            this.f_1471080.y = -7.0F - t;
            this.f_1471080.z = 5.5F;
            boolean bl = i > 0;
            this.f_1471080.rotationX = bl ? 0.21991149F : 0.0F;
            this.f_3370997.rotationX = (float) Math.PI * (bl ? 0.05F : 0.01F);
            if (bl) {
                double d = i / 40.0;
                this.f_1471080.x = (float)Math.sin(d * 10.0) * 3.0F;
            } else if (j > 0) {
                float u = MathHelper.sin((20 - j - h) / 20.0F * (float) Math.PI * 0.25F);
                this.f_3370997.rotationX = (float) (Math.PI / 2) * u;
            }
        }
    }

    private float m_0129739(float f, float g) {
        return (Math.abs(f % g - g * 0.5F) - g * 0.25F) / (g * 0.25F);
    }
}

