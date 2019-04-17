package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_84763372<T extends C_39394311> extends Model<T> {
    public final ModelPart f_98017839;
    private final ModelPart f_04750955;
    private final ModelPart f_59747623;
    private final ModelPart f_42069929;
    private final ModelPart f_12938980;
    private final ModelPart f_83207324;
    private final ModelPart f_68801826;
    private final ModelPart f_63325472;
    private final ModelPart f_25563282;
    private final ModelPart f_39178534;
    private float f_49176996;

    public C_84763372() {
        this.f_35376783 = 48;
        this.f_50207596 = 32;
        this.f_98017839 = new ModelPart(this, 1, 5);
        this.f_98017839.addBox(-3.0F, -2.0F, -5.0F, 8, 6, 6);
        this.f_98017839.setPos(-1.0F, 16.5F, -3.0F);
        this.f_04750955 = new ModelPart(this, 8, 1);
        this.f_04750955.addBox(-3.0F, -4.0F, -4.0F, 2, 2, 1);
        this.f_59747623 = new ModelPart(this, 15, 1);
        this.f_59747623.addBox(3.0F, -4.0F, -4.0F, 2, 2, 1);
        this.f_42069929 = new ModelPart(this, 6, 18);
        this.f_42069929.addBox(-1.0F, 2.01F, -8.0F, 4, 2, 3);
        this.f_98017839.addChild(this.f_04750955);
        this.f_98017839.addChild(this.f_59747623);
        this.f_98017839.addChild(this.f_42069929);
        this.f_12938980 = new ModelPart(this, 24, 15);
        this.f_12938980.addBox(-3.0F, 3.999F, -3.5F, 6, 11, 6);
        this.f_12938980.setPos(0.0F, 16.0F, -6.0F);
        float f = 0.001F;
        this.f_83207324 = new ModelPart(this, 13, 24);
        this.f_83207324.addBox(2.0F, 0.5F, -1.0F, 2, 6, 2, 0.001F);
        this.f_83207324.setPos(-5.0F, 17.5F, 7.0F);
        this.f_68801826 = new ModelPart(this, 4, 24);
        this.f_68801826.addBox(2.0F, 0.5F, -1.0F, 2, 6, 2, 0.001F);
        this.f_68801826.setPos(-1.0F, 17.5F, 7.0F);
        this.f_63325472 = new ModelPart(this, 13, 24);
        this.f_63325472.addBox(2.0F, 0.5F, -1.0F, 2, 6, 2, 0.001F);
        this.f_63325472.setPos(-5.0F, 17.5F, 0.0F);
        this.f_25563282 = new ModelPart(this, 4, 24);
        this.f_25563282.addBox(2.0F, 0.5F, -1.0F, 2, 6, 2, 0.001F);
        this.f_25563282.setPos(-1.0F, 17.5F, 0.0F);
        this.f_39178534 = new ModelPart(this, 30, 0);
        this.f_39178534.addBox(2.0F, 0.0F, -1.0F, 4, 9, 5);
        this.f_39178534.setPos(-4.0F, 15.0F, -1.0F);
        this.f_12938980.addChild(this.f_39178534);
    }

    public void m_49059789(T c_39394311, float f, float g, float h) {
        this.f_12938980.rotationX = (float) (Math.PI / 2);
        this.f_39178534.rotationX = -0.05235988F;
        this.f_83207324.rotationX = MathHelper.cos(f * 0.6662F) * 1.4F * g;
        this.f_68801826.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g;
        this.f_63325472.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g;
        this.f_25563282.rotationX = MathHelper.cos(f * 0.6662F) * 1.4F * g;
        this.f_98017839.setPos(-1.0F, 16.5F, -3.0F);
        this.f_98017839.rotationY = 0.0F;
        this.f_98017839.rotationZ = c_39394311.m_44641234(h);
        this.f_83207324.visible = true;
        this.f_68801826.visible = true;
        this.f_63325472.visible = true;
        this.f_25563282.visible = true;
        this.f_12938980.setPos(0.0F, 16.0F, -6.0F);
        this.f_12938980.rotationZ = 0.0F;
        this.f_83207324.setPos(-5.0F, 17.5F, 7.0F);
        this.f_68801826.setPos(-1.0F, 17.5F, 7.0F);
        if (c_39394311.m_58217862()) {
            this.f_12938980.rotationX = 1.6755161F;
            float i = c_39394311.m_75739102(h);
            this.f_12938980.setPos(0.0F, 16.0F + c_39394311.m_75739102(h), -6.0F);
            this.f_98017839.setPos(-1.0F, 16.5F + i, -3.0F);
            this.f_98017839.rotationY = 0.0F;
        } else if (c_39394311.isSleeping()) {
            this.f_12938980.rotationZ = (float) (-Math.PI / 2);
            this.f_12938980.setPos(0.0F, 21.0F, -6.0F);
            this.f_39178534.rotationX = (float) (-Math.PI * 5.0 / 6.0);
            if (this.isBaby) {
                this.f_39178534.rotationX = -2.1816616F;
                this.f_12938980.setPos(0.0F, 21.0F, -2.0F);
            }

            this.f_98017839.setPos(1.0F, 19.49F, -3.0F);
            this.f_98017839.rotationX = 0.0F;
            this.f_98017839.rotationY = (float) (-Math.PI * 2.0 / 3.0);
            this.f_98017839.rotationZ = 0.0F;
            this.f_83207324.visible = false;
            this.f_68801826.visible = false;
            this.f_63325472.visible = false;
            this.f_25563282.visible = false;
        } else if (c_39394311.m_51714212()) {
            this.f_12938980.rotationX = (float) (Math.PI / 6);
            this.f_12938980.setPos(0.0F, 9.0F, -3.0F);
            this.f_39178534.rotationX = (float) (Math.PI / 4);
            this.f_39178534.setPos(-4.0F, 15.0F, -2.0F);
            this.f_98017839.setPos(-1.0F, 10.0F, -0.25F);
            this.f_98017839.rotationX = 0.0F;
            this.f_98017839.rotationY = 0.0F;
            if (this.isBaby) {
                this.f_98017839.setPos(-1.0F, 13.0F, -3.75F);
            }

            this.f_83207324.rotationX = (float) (-Math.PI * 5.0 / 12.0);
            this.f_83207324.setPos(-5.0F, 21.5F, 6.75F);
            this.f_68801826.rotationX = (float) (-Math.PI * 5.0 / 12.0);
            this.f_68801826.setPos(-1.0F, 21.5F, 6.75F);
            this.f_63325472.rotationX = (float) (-Math.PI / 12);
            this.f_25563282.rotationX = (float) (-Math.PI / 12);
        }
    }

    public void m_05104280(T c_39394311, float f, float g, float h, float i, float j, float k) {
        super.render(c_39394311, f, g, h, i, j, k);
        this.m_84915892(c_39394311, f, g, h, i, j, k);
        if (this.isBaby) {
            GlStateManager.pushMatrix();
            float l = 0.75F;
            GlStateManager.scale(0.75F, 0.75F, 0.75F);
            GlStateManager.translate(0.0F, 8.0F * k, 3.35F * k);
            this.f_98017839.render(k);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            float m = 0.5F;
            GlStateManager.scale(0.5F, 0.5F, 0.5F);
            GlStateManager.translate(0.0F, 24.0F * k, 0.0F);
            this.f_12938980.render(k);
            this.f_83207324.render(k);
            this.f_68801826.render(k);
            this.f_63325472.render(k);
            this.f_25563282.render(k);
            GlStateManager.popMatrix();
        } else {
            GlStateManager.pushMatrix();
            this.f_98017839.render(k);
            this.f_12938980.render(k);
            this.f_83207324.render(k);
            this.f_68801826.render(k);
            this.f_63325472.render(k);
            this.f_25563282.render(k);
            GlStateManager.popMatrix();
        }
    }

    public void m_84915892(T c_39394311, float f, float g, float h, float i, float j, float k) {
        super.setup(c_39394311, f, g, h, i, j, k);
        if (!c_39394311.isSleeping() && !c_39394311.m_38387856() && !c_39394311.m_58217862()) {
            this.f_98017839.rotationX = j * (float) (Math.PI / 180.0);
            this.f_98017839.rotationY = i * (float) (Math.PI / 180.0);
        }

        if (c_39394311.isSleeping()) {
            this.f_98017839.rotationX = 0.0F;
            this.f_98017839.rotationY = (float) (-Math.PI * 2.0 / 3.0);
            this.f_98017839.rotationZ = MathHelper.cos(h * 0.027F) / 22.0F;
        }

        if (c_39394311.m_58217862()) {
            float l = MathHelper.cos(h) * 0.01F;
            this.f_12938980.rotationY = l;
            this.f_83207324.rotationZ = l;
            this.f_68801826.rotationZ = l;
            this.f_63325472.rotationZ = l / 2.0F;
            this.f_25563282.rotationZ = l / 2.0F;
        }

        if (c_39394311.m_38387856()) {
            float m = 0.1F;
            this.f_49176996 += 0.67F;
            this.f_83207324.rotationX = MathHelper.cos(this.f_49176996 * 0.4662F) * 0.1F;
            this.f_68801826.rotationX = MathHelper.cos(this.f_49176996 * 0.4662F + (float) Math.PI) * 0.1F;
            this.f_63325472.rotationX = MathHelper.cos(this.f_49176996 * 0.4662F + (float) Math.PI) * 0.1F;
            this.f_25563282.rotationX = MathHelper.cos(this.f_49176996 * 0.4662F) * 0.1F;
        }
    }
}

