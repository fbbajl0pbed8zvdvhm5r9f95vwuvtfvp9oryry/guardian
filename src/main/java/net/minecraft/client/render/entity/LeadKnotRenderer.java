package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.LeashModel;
import net.minecraft.entity.decoration.LeadKnotEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class LeadKnotRenderer extends EntityRenderer<LeadKnotEntity> {
    private static final Identifier LEAD_KNOT_LOCATION = new Identifier("textures/entity/lead_knot.png");
    private final LeashModel<LeadKnotEntity> model = new LeashModel<>();

    public LeadKnotRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void render(LeadKnotEntity leadKnotEntity, double d, double e, double f, float g, float h) {
        GlStateManager.pushMatrix();
        GlStateManager.disableCull();
        GlStateManager.translate((float)d, (float)e, (float)f);
        float i = 0.0625F;
        GlStateManager.enableRescaleNormal();
        GlStateManager.scale(-1.0F, -1.0F, 1.0F);
        GlStateManager.enableAlphaFunc();
        this.bindTexture(leadKnotEntity);
        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(leadKnotEntity));
        }

        this.model.render(leadKnotEntity, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
        if (this.solidRender) {
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.diableColorMaterial();
        }

        GlStateManager.popMatrix();
        super.render(leadKnotEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(LeadKnotEntity leadKnotEntity) {
        return LEAD_KNOT_LOCATION;
    }
}

