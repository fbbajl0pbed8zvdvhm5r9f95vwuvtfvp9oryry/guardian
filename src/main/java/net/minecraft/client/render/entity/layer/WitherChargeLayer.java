package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.WitherRenderer;
import net.minecraft.client.render.model.entity.WitherModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class WitherChargeLayer implements EntityRenderLayer<WitherEntity> {
    private static final Identifier WITHER_CHARGE_LOCATION = new Identifier("textures/entity/wither/wither_armor.png");
    private final WitherRenderer parent;
    private final WitherModel model = new WitherModel(0.5F);

    public WitherChargeLayer(WitherRenderer witherRenderer) {
        this.parent = witherRenderer;
    }

    public void render(WitherEntity witherEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (witherEntity.isAtHalfHealth()) {
            GlStateManager.depthMask(!witherEntity.isInvisible());
            this.parent.bindTexture(WITHER_CHARGE_LOCATION);
            GlStateManager.m_76931806(5890);
            GlStateManager.m_89802155();
            float m = witherEntity.ticks + h;
            float n = MathHelper.cos(m * 0.02F) * 3.0F;
            float o = m * 0.01F;
            GlStateManager.m_36201038(n, o, 0.0F);
            GlStateManager.m_76931806(5888);
            GlStateManager.enableBlend();
            float p = 0.5F;
            GlStateManager.m_64365553(0.5F, 0.5F, 0.5F, 1.0F);
            GlStateManager.disableLighting();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
            this.model.prepare(witherEntity, f, g, h);
            this.model.copyPropertiesFrom(this.parent.getModel());
            Minecraft.getInstance().gameRenderer.resetFogColor(true);
            this.model.render(witherEntity, f, g, i, j, k, l);
            Minecraft.getInstance().gameRenderer.resetFogColor(false);
            GlStateManager.m_76931806(5890);
            GlStateManager.m_89802155();
            GlStateManager.m_76931806(5888);
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

