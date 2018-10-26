package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.CreeperRenderer;
import net.minecraft.client.render.model.entity.CreeperModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class CreeperChargeLayer implements EntityRenderLayer<CreeperEntity> {
    private static final Identifier CREEPER_CHARGE_LOCATION = new Identifier("textures/entity/creeper/creeper_armor.png");
    private final CreeperRenderer parent;
    private final CreeperModel model = new CreeperModel(2.0F);

    public CreeperChargeLayer(CreeperRenderer creeperRenderer) {
        this.parent = creeperRenderer;
    }

    public void render(CreeperEntity creeperEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (creeperEntity.isCharged()) {
            boolean bl = creeperEntity.isInvisible();
            GlStateManager.depthMask(!bl);
            this.parent.bindTexture(CREEPER_CHARGE_LOCATION);
            GlStateManager.m_76931806(5890);
            GlStateManager.m_89802155();
            float m = creeperEntity.ticks + h;
            GlStateManager.m_36201038(m * 0.01F, m * 0.01F, 0.0F);
            GlStateManager.m_76931806(5888);
            GlStateManager.enableBlend();
            float n = 0.5F;
            GlStateManager.m_64365553(0.5F, 0.5F, 0.5F, 1.0F);
            GlStateManager.disableLighting();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
            this.model.copyPropertiesFrom(this.parent.getModel());
            Minecraft.getInstance().gameRenderer.resetFogColor(true);
            this.model.render(creeperEntity, f, g, i, j, k, l);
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

