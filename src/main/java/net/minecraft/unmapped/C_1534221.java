package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.MobRenderer;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_1534221 extends MobRenderer<C_5999260, C_7387076<C_5999260>> {
    private static final Map<C_5999260.C_1414314, Identifier> f_0393216 = Utils.make(Maps.newEnumMap(C_5999260.C_1414314.class), enumMap -> {
        enumMap.put(C_5999260.C_1414314.f_8824659, new Identifier("textures/entity/panda/panda.png"));
        enumMap.put(C_5999260.C_1414314.f_7688754, new Identifier("textures/entity/panda/lazy_panda.png"));
        enumMap.put(C_5999260.C_1414314.f_2325089, new Identifier("textures/entity/panda/worried_panda.png"));
        enumMap.put(C_5999260.C_1414314.f_6950223, new Identifier("textures/entity/panda/playful_panda.png"));
        enumMap.put(C_5999260.C_1414314.f_9417182, new Identifier("textures/entity/panda/brown_panda.png"));
        enumMap.put(C_5999260.C_1414314.f_7710437, new Identifier("textures/entity/panda/weak_panda.png"));
        enumMap.put(C_5999260.C_1414314.f_7432946, new Identifier("textures/entity/panda/aggressive_panda.png"));
    });

    public C_1534221(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new C_7387076<>(9, 0.0F), 0.9F);
        this.addLayer(new C_0153810(this));
    }

    @Nullable
    protected Identifier getTextureLocation(C_5999260 c_5999260) {
        return f_0393216.getOrDefault(c_5999260.m_6212121(), f_0393216.get(C_5999260.C_1414314.f_8824659));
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
            GlStateManager.rotatef(MathHelper.m_0266501(bb, c_5999260.pitch, c_5999260.pitch + 90.0F), 1.0F, 0.0F, 0.0F);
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
            GlStateManager.rotatef(MathHelper.m_0266501(db, c_5999260.pitch, c_5999260.pitch + 180.0F), 1.0F, 0.0F, 0.0F);
        }
    }

    private float m_3981836(float f, float g, int i, float h, float j) {
        return i < j ? MathHelper.m_0266501(h, f, g) : f;
    }
}

