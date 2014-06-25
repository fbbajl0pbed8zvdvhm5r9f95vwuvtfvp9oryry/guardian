package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.LeashModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.decoration.LeadKnotEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class LeadKnotRenderer extends EntityRenderer {
    private static final Identifier LEAD_KNOT_LOCATION = new Identifier("textures/entity/lead_knot.png");
    private LeashModel model = new LeashModel();

    public LeadKnotRenderer(EntityRenderDispatcher var1) {
        super(var1);
    }

    public void render(LeadKnotEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        GlStateManager.disableCull();
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        float var10 = 0.0625F;
        GlStateManager.enableRescaleNormal();
        GL11.glScalef(-1.0F, -1.0F, 1.0F);
        GlStateManager.enableAlphaTest();
        this.bindTexture(var1);
        this.model.render(var1, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, var10);
        GL11.glPopMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(LeadKnotEntity var1) {
        return LEAD_KNOT_LOCATION;
    }
}

