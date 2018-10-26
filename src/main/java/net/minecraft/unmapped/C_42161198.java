package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.MobRenderer;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_42161198 extends MobRenderer<C_93955679> {
    public C_42161198(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new C_14883622(9, 0.0F), 0.5F);
        this.addLayer(new C_35403816(this));
    }

    @Nullable
    protected Identifier m_59352981(C_93955679 c_93955679) {
        return c_93955679.m_40030570().m_08364639();
    }

    protected void m_08676958(C_93955679 c_93955679, float f, float g, float h) {
        super.applyRotation(c_93955679, f, g, h);
        if (c_93955679.f_44239540 > 0) {
            int i = c_93955679.f_44239540;
            int j = i + 1;
            float k = 7.0F;
            float l = c_93955679.isBaby() ? 0.3F : 0.8F;
            if (i < 8) {
                float m = 90 * i / 7.0F;
                float n = 90 * j / 7.0F;
                float o = this.m_53442425(m, n, j, h, 8.0F);
                GlStateManager.m_36201038(0.0F, (l + 0.2F) * (o / 90.0F), 0.0F);
                GlStateManager.m_51248307(-o, 1.0F, 0.0F, 0.0F);
            } else if (i < 16) {
                float p = (i - 8.0F) / 7.0F;
                float q = 90.0F + 90.0F * p;
                float r = 90.0F + 90.0F * (j - 8.0F) / 7.0F;
                float s = this.m_53442425(q, r, j, h, 16.0F);
                GlStateManager.m_36201038(0.0F, l + 0.2F + (l - 0.2F) * (s - 90.0F) / 90.0F, 0.0F);
                GlStateManager.m_51248307(-s, 1.0F, 0.0F, 0.0F);
            } else if (i < 24.0F) {
                float t = (i - 16.0F) / 7.0F;
                float u = 180.0F + 90.0F * t;
                float v = 180.0F + 90.0F * (j - 16.0F) / 7.0F;
                float w = this.m_53442425(u, v, j, h, 24.0F);
                GlStateManager.m_36201038(0.0F, l + l * (270.0F - w) / 90.0F, 0.0F);
                GlStateManager.m_51248307(-w, 1.0F, 0.0F, 0.0F);
            } else if (i < 32) {
                float x = (i - 24.0F) / 7.0F;
                float y = 270.0F + 90.0F * x;
                float z = 270.0F + 90.0F * (j - 24.0F) / 7.0F;
                float ab = this.m_53442425(y, z, j, h, 32.0F);
                GlStateManager.m_36201038(0.0F, l * ((360.0F - ab) / 90.0F), 0.0F);
                GlStateManager.m_51248307(-ab, 1.0F, 0.0F, 0.0F);
            }
        } else {
            GlStateManager.m_51248307(0.0F, 1.0F, 0.0F, 0.0F);
        }

        float bb = c_93955679.m_83693279(h);
        if (bb > 0.0F) {
            GlStateManager.m_36201038(0.0F, 0.8F * bb, 0.0F);
            GlStateManager.m_51248307(this.m_82453116(c_93955679.pitch, c_93955679.pitch + 90.0F, bb), 1.0F, 0.0F, 0.0F);
            GlStateManager.m_36201038(0.0F, -1.0F * bb, 0.0F);
            if (c_93955679.m_78087923()) {
                float cb = (float)(Math.cos(c_93955679.ticks * 1.25) * Math.PI * 0.05F);
                GlStateManager.m_51248307(cb, 0.0F, 1.0F, 0.0F);
                if (c_93955679.isBaby()) {
                    GlStateManager.m_36201038(0.0F, 0.8F, 0.55F);
                }
            }
        }

        float db = c_93955679.m_90319795(h);
        if (db > 0.0F) {
            float eb = c_93955679.isBaby() ? 0.5F : 1.3F;
            GlStateManager.m_36201038(0.0F, eb * db, 0.0F);
            GlStateManager.m_51248307(this.m_82453116(c_93955679.pitch, c_93955679.pitch + 180.0F, db), 1.0F, 0.0F, 0.0F);
        }
    }

    private float m_53442425(float f, float g, int i, float h, float j) {
        return i < j ? this.m_82453116(f, g, h) : f;
    }

    private float m_82453116(float f, float g, float h) {
        return f + (g - f) * h;
    }
}

