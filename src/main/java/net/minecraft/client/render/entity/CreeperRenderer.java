package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.CreeperChargeLayer;
import net.minecraft.client.render.model.entity.CreeperModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class CreeperRenderer extends MobRenderer {
    private static final Identifier CREEPER_LOCATION = new Identifier("textures/entity/creeper/creeper.png");
    private CreeperChargeLayer f_22350215 = new CreeperChargeLayer(this);

    public CreeperRenderer(EntityRenderDispatcher var1) {
        super(var1, new CreeperModel(), 0.5F);
    }

    protected void applyScale(CreeperEntity var1, float var2) {
        float var3 = var1.getFuse(var2);
        float var4 = 1.0F + MathHelper.sin(var3 * 100.0F) * var3 * 0.01F;
        if (var3 < 0.0F) {
            var3 = 0.0F;
        }

        if (var3 > 1.0F) {
            var3 = 1.0F;
        }

        var3 *= var3;
        var3 *= var3;
        float var5 = (1.0F + var3 * 0.4F) * var4;
        float var6 = (1.0F + var3 * 0.1F) / var4;
        GL11.glScalef(var5, var6, var5);
    }

    protected int getOverlayColor(CreeperEntity var1, float var2, float var3) {
        float var4 = var1.getFuse(var3);
        if ((int)(var4 * 10.0F) % 2 == 0) {
            return 0;
        }

        int var5 = (int)(var4 * 0.2F * 255.0F);
        if (var5 < 0) {
            var5 = 0;
        }

        if (var5 > 255) {
            var5 = 255;
        }

        return var5 << 24 | 16777215;
    }

    protected Identifier getTextureLocation(CreeperEntity var1) {
        return CREEPER_LOCATION;
    }

    protected void renderLayers(CreeperEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        super.renderLayers(var1, var2, var3, var4, var5, var6, var7, var8);
        this.f_22350215.render(var1, var2, var3, var4, var5, var6, var7, var8);
    }
}

