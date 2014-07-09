package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.entity.BoatModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BoatRenderer extends EntityRenderer {
    private static final Identifier BOAT_LOCATION = new Identifier("textures/entity/boat.png");
    protected Model model = new BoatModel();

    public BoatRenderer(EntityRenderDispatcher var1) {
        super(var1);
        this.shadowSize = 0.5F;
    }

    public void render(BoatEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GlStateManager.pushMatrix();
        GlStateManager.translatef((float)var2, (float)var4 + 0.25F, (float)var6);
        GlStateManager.rotatef(180.0F - var8, 0.0F, 1.0F, 0.0F);
        float var10 = var1.getDamagedTimer() - var9;
        float var11 = var1.getDamage() - var9;
        if (var11 < 0.0F) {
            var11 = 0.0F;
        }

        if (var10 > 0.0F) {
            GlStateManager.rotatef(MathHelper.sin(var10) * var10 * var11 / 10.0F * var1.getDamagedSwingDirection(), 1.0F, 0.0F, 0.0F);
        }

        float var12 = 0.75F;
        GlStateManager.scalef(var12, var12, var12);
        GlStateManager.scalef(1.0F / var12, 1.0F / var12, 1.0F / var12);
        this.bindTexture(var1);
        GlStateManager.scalef(-1.0F, -1.0F, 1.0F);
        this.model.render(var1, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);
        GlStateManager.popMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(BoatEntity var1) {
        return BOAT_LOCATION;
    }
}

