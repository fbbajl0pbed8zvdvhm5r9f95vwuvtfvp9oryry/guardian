package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.MobRenderer;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_7347445 extends MobRenderer<C_6710431, C_9183063<C_6710431>> {
    private static final Identifier f_4798445 = new Identifier("textures/entity/fox/fox.png");
    private static final Identifier f_8772071 = new Identifier("textures/entity/fox/fox_sleep.png");
    private static final Identifier f_3761134 = new Identifier("textures/entity/fox/snow_fox.png");
    private static final Identifier f_3144277 = new Identifier("textures/entity/fox/snow_fox_sleep.png");

    public C_7347445(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new C_9183063<>(), 0.4F);
        this.addLayer(new C_5310124(this));
    }

    protected void applyRotation(C_6710431 c_6710431, float f, float g, float h) {
        super.applyRotation(c_6710431, f, g, h);
        if (c_6710431.m_7801500() || c_6710431.m_2799996()) {
            GlStateManager.rotatef(-MathHelper.m_0266501(h, c_6710431.lastPitch, c_6710431.pitch), 1.0F, 0.0F, 0.0F);
        }
    }

    @Nullable
    protected Identifier getTextureLocation(C_6710431 c_6710431) {
        if (c_6710431.m_6599754() == C_6710431.C_1247161.f_3414106) {
            return c_6710431.isSleeping() ? f_8772071 : f_4798445;
        } else {
            return c_6710431.isSleeping() ? f_3144277 : f_3761134;
        }
    }
}

