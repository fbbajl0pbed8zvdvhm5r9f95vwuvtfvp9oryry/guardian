package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_9183063<T extends C_6710431> extends Model<T> {
    public final ModelPart f_1547975;
    private final ModelPart f_3207963;
    private final ModelPart f_1983893;
    private final ModelPart f_2555857;
    private final ModelPart f_4833096;
    private final ModelPart f_4735858;
    private final ModelPart f_0303943;
    private final ModelPart f_7000396;
    private final ModelPart f_8713184;
    private final ModelPart f_5260967;
    private float f_0908548;

    public C_9183063() {
        this.f_9972380 = 48;
        this.f_9233444 = 32;
        this.f_1547975 = new ModelPart(this, 1, 5);
        this.f_1547975.addBox(-3.0F, -2.0F, -5.0F, 8, 6, 6);
        this.f_1547975.setPos(-1.0F, 16.5F, -3.0F);
        this.f_3207963 = new ModelPart(this, 8, 1);
        this.f_3207963.addBox(-3.0F, -4.0F, -4.0F, 2, 2, 1);
        this.f_1983893 = new ModelPart(this, 15, 1);
        this.f_1983893.addBox(3.0F, -4.0F, -4.0F, 2, 2, 1);
        this.f_2555857 = new ModelPart(this, 6, 18);
        this.f_2555857.addBox(-1.0F, 2.01F, -8.0F, 4, 2, 3);
        this.f_1547975.addChild(this.f_3207963);
        this.f_1547975.addChild(this.f_1983893);
        this.f_1547975.addChild(this.f_2555857);
        this.f_4833096 = new ModelPart(this, 24, 15);
        this.f_4833096.addBox(-3.0F, 3.999F, -3.5F, 6, 11, 6);
        this.f_4833096.setPos(0.0F, 16.0F, -6.0F);
        float f = 0.001F;
        this.f_4735858 = new ModelPart(this, 13, 24);
        this.f_4735858.addBox(2.0F, 0.5F, -1.0F, 2, 6, 2, 0.001F);
        this.f_4735858.setPos(-5.0F, 17.5F, 7.0F);
        this.f_0303943 = new ModelPart(this, 4, 24);
        this.f_0303943.addBox(2.0F, 0.5F, -1.0F, 2, 6, 2, 0.001F);
        this.f_0303943.setPos(-1.0F, 17.5F, 7.0F);
        this.f_7000396 = new ModelPart(this, 13, 24);
        this.f_7000396.addBox(2.0F, 0.5F, -1.0F, 2, 6, 2, 0.001F);
        this.f_7000396.setPos(-5.0F, 17.5F, 0.0F);
        this.f_8713184 = new ModelPart(this, 4, 24);
        this.f_8713184.addBox(2.0F, 0.5F, -1.0F, 2, 6, 2, 0.001F);
        this.f_8713184.setPos(-1.0F, 17.5F, 0.0F);
        this.f_5260967 = new ModelPart(this, 30, 0);
        this.f_5260967.addBox(2.0F, 0.0F, -1.0F, 4, 9, 5);
        this.f_5260967.setPos(-4.0F, 15.0F, -1.0F);
        this.f_4833096.addChild(this.f_5260967);
    }

    public void prepare(T c_6710431, float f, float g, float h) {
        this.f_4833096.rotationX = (float) (Math.PI / 2);
        this.f_5260967.rotationX = -0.05235988F;
        this.f_4735858.rotationX = MathHelper.cos(f * 0.6662F) * 1.4F * g;
        this.f_0303943.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g;
        this.f_7000396.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g;
        this.f_8713184.rotationX = MathHelper.cos(f * 0.6662F) * 1.4F * g;
        this.f_1547975.setPos(-1.0F, 16.5F, -3.0F);
        this.f_1547975.rotationY = 0.0F;
        this.f_1547975.rotationZ = c_6710431.m_0745143(h);
        this.f_4735858.visible = true;
        this.f_0303943.visible = true;
        this.f_7000396.visible = true;
        this.f_8713184.visible = true;
        this.f_4833096.setPos(0.0F, 16.0F, -6.0F);
        this.f_4833096.rotationZ = 0.0F;
        this.f_4735858.setPos(-5.0F, 17.5F, 7.0F);
        this.f_0303943.setPos(-1.0F, 17.5F, 7.0F);
        if (c_6710431.m_5214707()) {
            this.f_4833096.rotationX = 1.6755161F;
            float i = c_6710431.m_3828221(h);
            this.f_4833096.setPos(0.0F, 16.0F + c_6710431.m_3828221(h), -6.0F);
            this.f_1547975.setPos(-1.0F, 16.5F + i, -3.0F);
            this.f_1547975.rotationY = 0.0F;
        } else if (c_6710431.isSleeping()) {
            this.f_4833096.rotationZ = (float) (-Math.PI / 2);
            this.f_4833096.setPos(0.0F, 21.0F, -6.0F);
            this.f_5260967.rotationX = (float) (-Math.PI * 5.0 / 6.0);
            if (this.isBaby) {
                this.f_5260967.rotationX = -2.1816616F;
                this.f_4833096.setPos(0.0F, 21.0F, -2.0F);
            }

            this.f_1547975.setPos(1.0F, 19.49F, -3.0F);
            this.f_1547975.rotationX = 0.0F;
            this.f_1547975.rotationY = (float) (-Math.PI * 2.0 / 3.0);
            this.f_1547975.rotationZ = 0.0F;
            this.f_4735858.visible = false;
            this.f_0303943.visible = false;
            this.f_7000396.visible = false;
            this.f_8713184.visible = false;
        } else if (c_6710431.m_6056360()) {
            this.f_4833096.rotationX = (float) (Math.PI / 6);
            this.f_4833096.setPos(0.0F, 9.0F, -3.0F);
            this.f_5260967.rotationX = (float) (Math.PI / 4);
            this.f_5260967.setPos(-4.0F, 15.0F, -2.0F);
            this.f_1547975.setPos(-1.0F, 10.0F, -0.25F);
            this.f_1547975.rotationX = 0.0F;
            this.f_1547975.rotationY = 0.0F;
            if (this.isBaby) {
                this.f_1547975.setPos(-1.0F, 13.0F, -3.75F);
            }

            this.f_4735858.rotationX = (float) (-Math.PI * 5.0 / 12.0);
            this.f_4735858.setPos(-5.0F, 21.5F, 6.75F);
            this.f_0303943.rotationX = (float) (-Math.PI * 5.0 / 12.0);
            this.f_0303943.setPos(-1.0F, 21.5F, 6.75F);
            this.f_7000396.rotationX = (float) (-Math.PI / 12);
            this.f_8713184.rotationX = (float) (-Math.PI / 12);
        }
    }

    public void render(T c_6710431, float f, float g, float h, float i, float j, float k) {
        super.render(c_6710431, f, g, h, i, j, k);
        this.setup(c_6710431, f, g, h, i, j, k);
        if (this.isBaby) {
            GlStateManager.pushMatrix();
            float l = 0.75F;
            GlStateManager.scalef(0.75F, 0.75F, 0.75F);
            GlStateManager.translatef(0.0F, 8.0F * k, 3.35F * k);
            this.f_1547975.render(k);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            float m = 0.5F;
            GlStateManager.scalef(0.5F, 0.5F, 0.5F);
            GlStateManager.translatef(0.0F, 24.0F * k, 0.0F);
            this.f_4833096.render(k);
            this.f_4735858.render(k);
            this.f_0303943.render(k);
            this.f_7000396.render(k);
            this.f_8713184.render(k);
            GlStateManager.popMatrix();
        } else {
            GlStateManager.pushMatrix();
            this.f_1547975.render(k);
            this.f_4833096.render(k);
            this.f_4735858.render(k);
            this.f_0303943.render(k);
            this.f_7000396.render(k);
            this.f_8713184.render(k);
            GlStateManager.popMatrix();
        }
    }

    public void setup(T c_6710431, float f, float g, float h, float i, float j, float k) {
        super.setup(c_6710431, f, g, h, i, j, k);
        if (!c_6710431.isSleeping() && !c_6710431.m_2799996() && !c_6710431.m_5214707()) {
            this.f_1547975.rotationX = j * (float) (Math.PI / 180.0);
            this.f_1547975.rotationY = i * (float) (Math.PI / 180.0);
        }

        if (c_6710431.isSleeping()) {
            this.f_1547975.rotationX = 0.0F;
            this.f_1547975.rotationY = (float) (-Math.PI * 2.0 / 3.0);
            this.f_1547975.rotationZ = MathHelper.cos(h * 0.027F) / 22.0F;
        }

        if (c_6710431.m_5214707()) {
            float l = MathHelper.cos(h) * 0.01F;
            this.f_4833096.rotationY = l;
            this.f_4735858.rotationZ = l;
            this.f_0303943.rotationZ = l;
            this.f_7000396.rotationZ = l / 2.0F;
            this.f_8713184.rotationZ = l / 2.0F;
        }

        if (c_6710431.m_2799996()) {
            float m = 0.1F;
            this.f_0908548 += 0.67F;
            this.f_4735858.rotationX = MathHelper.cos(this.f_0908548 * 0.4662F) * 0.1F;
            this.f_0303943.rotationX = MathHelper.cos(this.f_0908548 * 0.4662F + (float) Math.PI) * 0.1F;
            this.f_7000396.rotationX = MathHelper.cos(this.f_0908548 * 0.4662F + (float) Math.PI) * 0.1F;
            this.f_8713184.rotationX = MathHelper.cos(this.f_0908548 * 0.4662F) * 0.1F;
        }
    }
}

