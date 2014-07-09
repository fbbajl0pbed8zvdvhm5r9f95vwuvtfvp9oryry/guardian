package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.BatModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.ambient.BatEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BatRenderer extends MobRenderer {
    private static final Identifier BAT_LOCATION = new Identifier("textures/entity/bat.png");

    public BatRenderer(EntityRenderDispatcher var1) {
        super(var1, new BatModel(), 0.25F);
    }

    protected Identifier getTextureLocation(BatEntity var1) {
        return BAT_LOCATION;
    }

    protected void applyScale(BatEntity var1, float var2) {
        GlStateManager.scalef(0.35F, 0.35F, 0.35F);
    }

    protected void applyRotation(BatEntity var1, float var2, float var3, float var4) {
        if (!var1.isRoosting()) {
            GlStateManager.translatef(0.0F, MathHelper.cos(var2 * 0.3F) * 0.1F, 0.0F);
        } else {
            GlStateManager.translatef(0.0F, -0.1F, 0.0F);
        }

        super.applyRotation(var1, var2, var3, var4);
    }
}

