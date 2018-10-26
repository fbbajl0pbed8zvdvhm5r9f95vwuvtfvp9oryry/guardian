package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.LeashModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.decoration.LeadKnotEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class LeadKnotRenderer extends EntityRenderer<LeadKnotEntity> {
    private static final Identifier LEAD_KNOT_LOCATION = new Identifier("textures/entity/lead_knot.png");
    private final LeashModel model = new LeashModel();

    public LeadKnotRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void render(LeadKnotEntity leadKnotEntity, double d, double e, double f, float g, float h) {
        GlStateManager.m_55305366();
        GlStateManager.disableCull();
        GlStateManager.m_36201038((float)d, (float)e, (float)f);
        float i = 0.0625F;
        GlStateManager.enableRescaleNormal();
        GlStateManager.m_77345436(-1.0F, -1.0F, 1.0F);
        GlStateManager.enableAlphaTest();
        this.bindTexture(leadKnotEntity);
        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(leadKnotEntity));
        }

        this.model.render(leadKnotEntity, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
        if (this.solidRender) {
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.disableColorMaterial();
        }

        GlStateManager.m_23590488();
        super.render(leadKnotEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(LeadKnotEntity leadKnotEntity) {
        return LEAD_KNOT_LOCATION;
    }
}

