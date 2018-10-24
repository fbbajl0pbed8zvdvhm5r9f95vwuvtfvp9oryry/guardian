package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.MobRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_1534221 extends MobRenderer<C_5999260> {
    public C_1534221(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new C_7387076(9, 0.0F), 0.5F);
        this.addLayer(new C_0153810(this));
    }

    @Nullable
    protected Identifier getTextureLocation(C_5999260 c_5999260) {
        return c_5999260.m_6212121().m_6156236();
    }

    protected void applyRotation(C_5999260 c_5999260, float f, float g, float h) {
        super.applyRotation(c_5999260, f, g, h);
        if (c_5999260.f_3220230 > 0) {
            int i = c_5999260.f_3220230;
            int j = i + 1;
            float k = 7.0F;
            float l = c_5999260.isBaby() ? 0.3F : 0.8F;
            if (i < 8) {
                float m = 90 * i / 7.0F;
                float n = 90 * j / 7.0F;
                float o = this.m_3981836(m, n, j, h, 8.0F);
                GlStateManager.translatef(0.0F, (l + 0.2F) * (o / 90.0F), 0.0F);
                GlStateManager.rotatef(-o, 1.0F, 0.0F, 0.0F);
            } else if (i < 16) {
                float p = (i - 8.0F) / 7.0F;
                float q = 90.0F + 90.0F * p;
                float r = 90.0F + 90.0F * (j - 8.0F) / 7.0F;
                float s = this.m_3981836(q, r, j, h, 16.0F);
                GlStateManager.translatef(0.0F, l + 0.2F + (l - 0.2F) * (s - 90.0F) / 90.0F, 0.0F);
                GlStateManager.rotatef(-s, 1.0F, 0.0F, 0.0F);
            } else if (i < 24.0F) {
                float t = (i - 16.0F) / 7.0F;
                float u = 180.0F + 90.0F * t;
                float v = 180.0F + 90.0F * (j - 16.0F) / 7.0F;
                float w = this.m_3981836(u, v, j, h, 24.0F);
                GlStateManager.translatef(0.0F, l + l * (270.0F - w) / 90.0F, 0.0F);
                GlStateManager.rotatef(-w, 1.0F, 0.0F, 0.0F);
            } else if (i < 32) {
                float x = (i - 24.0F) / 7.0F;
                float y = 270.0F + 90.0F * x;
                float z = 270.0F + 90.0F * (j - 24.0F) / 7.0F;
                float ab = this.m_3981836(y, z, j, h, 32.0F);
                GlStateManager.translatef(0.0F, l * ((360.0F - ab) / 90.0F), 0.0F);
                GlStateManager.rotatef(-ab, 1.0F, 0.0F, 0.0F);
            }
        } else {
            GlStateManager.rotatef(0.0F, 1.0F, 0.0F, 0.0F);
        }

        float bb = c_5999260.m_3565618(h);
        if (bb > 0.0F) {
            GlStateManager.translatef(0.0F, 0.8F * bb, 0.0F);
            GlStateManager.rotatef(this.m_6437017(c_5999260.pitch, c_5999260.pitch + 90.0F, bb), 1.0F, 0.0F, 0.0F);
            GlStateManager.translatef(0.0F, -1.0F * bb, 0.0F);
            if (c_5999260.m_9307756()) {
                float cb = (float)(Math.cos(c_5999260.ticks * 1.25) * Math.PI * 0.05F);
                GlStateManager.rotatef(cb, 0.0F, 1.0F, 0.0F);
                if (c_5999260.isBaby()) {
                    GlStateManager.translatef(0.0F, 0.8F, 0.55F);
                }
            }
        }

        float db = c_5999260.m_1783007(h);
        if (db > 0.0F) {
            float eb = c_5999260.isBaby() ? 0.5F : 1.3F;
            GlStateManager.translatef(0.0F, eb * db, 0.0F);
            GlStateManager.rotatef(this.m_6437017(c_5999260.pitch, c_5999260.pitch + 180.0F, db), 1.0F, 0.0F, 0.0F);
        }
    }

    private float m_3981836(float f, float g, int i, float h, float j) {
        return i < j ? this.m_6437017(f, g, h) : f;
    }

    private float m_6437017(float f, float g, float h) {
        return f + (g - f) * h;
    }
}

