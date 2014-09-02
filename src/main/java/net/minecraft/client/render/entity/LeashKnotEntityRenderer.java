package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.LeashEntityModel;
import net.minecraft.entity.decoration.LeashKnotEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class LeashKnotEntityRenderer extends EntityRenderer {
    private static final Identifier field_6500 = new Identifier("textures/entity/lead_knot.png");
    private LeashEntityModel field_6501 = new LeashEntityModel();

    public LeashKnotEntityRenderer(EntityRenderDispatcher var1) {
        super(var1);
    }

    public void render(LeashKnotEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GlStateManager.pushMatrix();
        GlStateManager.disableCull();
        GlStateManager.translate((float)var2, (float)var4, (float)var6);
        float var10 = 0.0625F;
        GlStateManager.enableRescaleNormal();
        GlStateManager.scale(-1.0F, -1.0F, 1.0F);
        GlStateManager.enableAlphaTest();
        this.bindTexture(var1);
        this.field_6501.render(var1, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, var10);
        GlStateManager.popMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(LeashKnotEntity var1) {
        return field_6500;
    }
}

