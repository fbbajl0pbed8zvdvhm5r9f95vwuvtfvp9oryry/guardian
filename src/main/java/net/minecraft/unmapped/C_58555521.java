package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_58555521 extends Model {
    private final ModelPart f_28410090;
    private final ModelPart f_91406442;
    private final ModelPart f_42186383;
    private final ModelPart f_01961425;
    private final ModelPart f_32992767;
    private final ModelPart f_61566889;
    private final ModelPart f_59579420;
    private final ModelPart f_65132142;

    public C_58555521() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.f_28410090 = new ModelPart(this, 0, 8);
        this.f_28410090.addBox(-3.0F, -2.0F, -8.0F, 5, 3, 9);
        this.f_59579420 = new ModelPart(this, 3, 20);
        this.f_59579420.addBox(-2.0F, 0.0F, 0.0F, 3, 2, 6);
        this.f_59579420.setPos(0.0F, -2.0F, 1.0F);
        this.f_28410090.addChild(this.f_59579420);
        this.f_65132142 = new ModelPart(this, 4, 29);
        this.f_65132142.addBox(-1.0F, 0.0F, 0.0F, 1, 1, 6);
        this.f_65132142.setPos(0.0F, 0.5F, 6.0F);
        this.f_59579420.addChild(this.f_65132142);
        this.f_91406442 = new ModelPart(this, 23, 12);
        this.f_91406442.addBox(0.0F, 0.0F, 0.0F, 6, 2, 9);
        this.f_91406442.setPos(2.0F, -2.0F, -8.0F);
        this.f_42186383 = new ModelPart(this, 16, 24);
        this.f_42186383.addBox(0.0F, 0.0F, 0.0F, 13, 1, 9);
        this.f_42186383.setPos(6.0F, 0.0F, 0.0F);
        this.f_91406442.addChild(this.f_42186383);
        this.f_01961425 = new ModelPart(this, 23, 12);
        this.f_01961425.flipped = true;
        this.f_01961425.addBox(-6.0F, 0.0F, 0.0F, 6, 2, 9);
        this.f_01961425.setPos(-3.0F, -2.0F, -8.0F);
        this.f_32992767 = new ModelPart(this, 16, 24);
        this.f_32992767.flipped = true;
        this.f_32992767.addBox(-13.0F, 0.0F, 0.0F, 13, 1, 9);
        this.f_32992767.setPos(-6.0F, 0.0F, 0.0F);
        this.f_01961425.addChild(this.f_32992767);
        this.f_91406442.rotationZ = 0.1F;
        this.f_42186383.rotationZ = 0.1F;
        this.f_01961425.rotationZ = -0.1F;
        this.f_32992767.rotationZ = -0.1F;
        this.f_28410090.rotationX = -0.1F;
        this.f_61566889 = new ModelPart(this, 0, 0);
        this.f_61566889.addBox(-4.0F, -2.0F, -5.0F, 7, 3, 5);
        this.f_61566889.setPos(0.0F, 1.0F, -7.0F);
        this.f_61566889.rotationX = 0.2F;
        this.f_28410090.addChild(this.f_61566889);
        this.f_28410090.addChild(this.f_91406442);
        this.f_28410090.addChild(this.f_01961425);
    }

    public int m_50174900() {
        return 88;
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.f_28410090.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        float l = h * 0.13F;
        float m = 16.0F;
        this.f_91406442.rotationZ = (0.0F + MathHelper.cos(l) * 16.0F) * (float) (Math.PI / 180.0);
        this.f_42186383.rotationZ = (0.0F + MathHelper.cos(l) * 16.0F) * (float) (Math.PI / 180.0);
        this.f_01961425.rotationZ = -this.f_91406442.rotationZ;
        this.f_32992767.rotationZ = -this.f_42186383.rotationZ;
        this.f_59579420.rotationX = -(5.0F + MathHelper.cos(l * 2.0F) * 5.0F) * (float) (Math.PI / 180.0);
        this.f_65132142.rotationX = -(5.0F + MathHelper.cos(l * 2.0F) * 5.0F) * (float) (Math.PI / 180.0);
    }
}

