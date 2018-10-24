package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_59460553 extends Model {
    private final ModelPart f_38577124;
    private final ModelPart f_53043714;
    private final ModelPart f_11897445;
    private final ModelPart f_13242401;
    private final ModelPart f_45402796;
    private final ModelPart f_49408410;
    private final ModelPart f_32436880;
    private final ModelPart f_93775410;

    public C_59460553() {
        this.textureWidth = 128;
        this.textureHeight = 128;
        int i = 16;
        float f = 0.0F;
        this.f_93775410 = new ModelPart(this);
        this.f_93775410.setPos(0.0F, -7.0F, -1.5F);
        this.f_93775410.setTextureCoords(68, 73).addBox(-5.0F, -1.0F, -18.0F, 10, 10, 18, 0.0F);
        this.f_38577124 = new ModelPart(this);
        this.f_38577124.setPos(0.0F, 16.0F, -17.0F);
        this.f_38577124.setTextureCoords(0, 0).addBox(-8.0F, -20.0F, -14.0F, 16, 20, 16, 0.0F);
        this.f_38577124.setTextureCoords(0, 0).addBox(-2.0F, -6.0F, -18.0F, 4, 8, 4, 0.0F);
        ModelPart modelPart = new ModelPart(this);
        modelPart.setPos(-10.0F, -14.0F, -8.0F);
        modelPart.setTextureCoords(74, 55).addBox(0.0F, -14.0F, -2.0F, 2, 14, 4, 0.0F);
        modelPart.rotationX = 1.0995574F;
        this.f_38577124.addChild(modelPart);
        ModelPart modelPart2 = new ModelPart(this);
        modelPart2.flipped = true;
        modelPart2.setPos(8.0F, -14.0F, -8.0F);
        modelPart2.setTextureCoords(74, 55).addBox(0.0F, -14.0F, -2.0F, 2, 14, 4, 0.0F);
        modelPart2.rotationX = 1.0995574F;
        this.f_38577124.addChild(modelPart2);
        this.f_53043714 = new ModelPart(this);
        this.f_53043714.setPos(0.0F, -2.0F, 2.0F);
        this.f_53043714.setTextureCoords(0, 36).addBox(-8.0F, 0.0F, -16.0F, 16, 3, 16, 0.0F);
        this.f_38577124.addChild(this.f_53043714);
        this.f_93775410.addChild(this.f_38577124);
        this.f_11897445 = new ModelPart(this);
        this.f_11897445.setTextureCoords(0, 55).addBox(-7.0F, -10.0F, -7.0F, 14, 16, 20, 0.0F);
        this.f_11897445.setTextureCoords(0, 91).addBox(-6.0F, 6.0F, -7.0F, 12, 13, 18, 0.0F);
        this.f_11897445.setPos(0.0F, 1.0F, 2.0F);
        this.f_13242401 = new ModelPart(this, 96, 0);
        this.f_13242401.addBox(-4.0F, 0.0F, -4.0F, 8, 37, 8, 0.0F);
        this.f_13242401.setPos(-8.0F, -13.0F, 18.0F);
        this.f_45402796 = new ModelPart(this, 96, 0);
        this.f_45402796.flipped = true;
        this.f_45402796.addBox(-4.0F, 0.0F, -4.0F, 8, 37, 8, 0.0F);
        this.f_45402796.setPos(8.0F, -13.0F, 18.0F);
        this.f_49408410 = new ModelPart(this, 64, 0);
        this.f_49408410.addBox(-4.0F, 0.0F, -4.0F, 8, 37, 8, 0.0F);
        this.f_49408410.setPos(-8.0F, -13.0F, -5.0F);
        this.f_32436880 = new ModelPart(this, 64, 0);
        this.f_32436880.flipped = true;
        this.f_32436880.addBox(-4.0F, 0.0F, -4.0F, 8, 37, 8, 0.0F);
        this.f_32436880.setPos(8.0F, -13.0F, -5.0F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        this.f_93775410.render(k);
        this.f_11897445.render(k);
        this.f_13242401.render(k);
        this.f_45402796.render(k);
        this.f_49408410.render(k);
        this.f_32436880.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        this.f_38577124.rotationX = j * (float) (Math.PI / 180.0);
        this.f_38577124.rotationY = i * (float) (Math.PI / 180.0);
        this.f_11897445.rotationX = (float) (Math.PI / 2);
        float l = 0.4F * g;
        this.f_13242401.rotationX = MathHelper.cos(f * 0.6662F) * l;
        this.f_45402796.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * l;
        this.f_49408410.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * l;
        this.f_32436880.rotationX = MathHelper.cos(f * 0.6662F) * l;
    }

    @Override
    public void prepare(LivingEntity livingEntity, float f, float g, float h) {
        super.prepare(livingEntity, f, g, h);
        C_22685453 c_22685453 = (C_22685453)livingEntity;
        int i = c_22685453.m_00235517();
        int j = c_22685453.m_27642725();
        int k = 20;
        int l = c_22685453.m_63953220();
        int m = 10;
        if (l > 0) {
            float n = this.m_90431506(l - h, 10.0F);
            float o = (1.0F + n) * 0.5F;
            float p = o * o * o * 12.0F;
            float q = p * MathHelper.sin(this.f_93775410.rotationX);
            this.f_93775410.z = -6.5F + p;
            this.f_93775410.y = -7.0F - q;
            float r = MathHelper.sin((l - h) / 10.0F * (float) Math.PI * 0.25F);
            this.f_53043714.rotationX = (float) (Math.PI / 2) * r;
            if (l > 5) {
                this.f_53043714.rotationX = MathHelper.sin((-4 + l - h) / 4.0F) * (float) Math.PI * 0.4F;
            } else {
                this.f_53043714.rotationX = (float) (Math.PI / 20) * MathHelper.sin((float) Math.PI * (l - h) / 10.0F);
            }
        } else {
            float s = -1.0F;
            float t = -1.0F * MathHelper.sin(this.f_93775410.rotationX);
            this.f_93775410.x = 0.0F;
            this.f_93775410.y = -7.0F - t;
            this.f_93775410.z = 5.5F;
            boolean bl = i > 0;
            this.f_93775410.rotationX = bl ? 0.21991149F : 0.0F;
            this.f_53043714.rotationX = (float) Math.PI * (bl ? 0.05F : 0.01F);
            if (bl) {
                double d = i / 40.0;
                this.f_93775410.x = (float)Math.sin(d * 10.0) * 3.0F;
            } else if (j > 0) {
                float u = MathHelper.sin((20 - j - h) / 20.0F * (float) Math.PI * 0.25F);
                this.f_53043714.rotationX = (float) (Math.PI / 2) * u;
            }
        }
    }

    private float m_90431506(float f, float g) {
        return (Math.abs(f % g - g * 0.5F) - g * 0.25F) / (g * 0.25F);
    }
}

