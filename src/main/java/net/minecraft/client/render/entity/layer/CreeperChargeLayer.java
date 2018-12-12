package net.minecraft.client.render.entity.layer;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.model.entity.CreeperModel;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class CreeperChargeLayer extends EntityRenderLayer<CreeperEntity, CreeperModel<CreeperEntity>> {
    private static final Identifier CREEPER_CHARGE_LOCATION = new Identifier("textures/entity/creeper/creeper_armor.png");
    private final CreeperModel<CreeperEntity> model = new CreeperModel<>(2.0F);

    public CreeperChargeLayer(EntityRenderLayerParent<CreeperEntity, CreeperModel<CreeperEntity>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void render(CreeperEntity creeperEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (creeperEntity.isCharged()) {
            boolean bl = creeperEntity.isInvisible();
            GlStateManager.depthMask(!bl);
            this.bindTexture(CREEPER_CHARGE_LOCATION);
            GlStateManager.matrixMode(5890);
            GlStateManager.loadIdentity();
            float m = creeperEntity.ticks + h;
            GlStateManager.translate(m * 0.01F, m * 0.01F, 0.0F);
            GlStateManager.matrixMode(5888);
            GlStateManager.enableBlend();
            float n = 0.5F;
            GlStateManager.color(0.5F, 0.5F, 0.5F, 1.0F);
            GlStateManager.disableLighting();
            GlStateManager.blendFactor(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
            this.getModel().m_95427286(this.model);
            GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;
            gameRenderer.resetFogColor(true);
            this.model.render(creeperEntity, f, g, i, j, k, l);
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

