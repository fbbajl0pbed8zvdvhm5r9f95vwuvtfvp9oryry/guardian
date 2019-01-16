package net.minecraft.client.render.entity.layer;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.model.entity.WitherModel;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class WitherChargeLayer extends EntityRenderLayer<WitherEntity, WitherModel<WitherEntity>> {
    private static final Identifier WITHER_CHARGE_LOCATION = new Identifier("textures/entity/wither/wither_armor.png");
    private final WitherModel<WitherEntity> model = new WitherModel<>(0.5F);

    public WitherChargeLayer(EntityRenderLayerParent<WitherEntity, WitherModel<WitherEntity>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void render(WitherEntity witherEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (witherEntity.isAtHalfHealth()) {
            GlStateManager.depthMask(!witherEntity.isInvisible());
            this.bindTexture(WITHER_CHARGE_LOCATION);
            GlStateManager.matrixMode(5890);
            GlStateManager.loadIdentity();
            float m = witherEntity.ticks + h;
            float n = MathHelper.cos(m * 0.02F) * 3.0F;
            float o = m * 0.01F;
            GlStateManager.translatef(n, o, 0.0F);
            GlStateManager.matrixMode(5888);
            GlStateManager.enableBlend();
            float p = 0.5F;
            GlStateManager.color4f(0.5F, 0.5F, 0.5F, 1.0F);
            GlStateManager.disableLighting();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
            this.model.prepare(witherEntity, f, g, h);
            this.getModel().m_4059110(this.model);
            GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;
            gameRenderer.resetFogColor(true);
            this.model.render(witherEntity, f, g, i, j, k, l);
            gameRenderer.resetFogColor(false);
            GlStateManager.matrixMode(5890);
            GlStateManager.loadIdentity();
            GlStateManager.matrixMode(5888);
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

