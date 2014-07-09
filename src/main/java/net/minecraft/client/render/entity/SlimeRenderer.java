package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.SlimeOuterLayer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.SlimeEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SlimeRenderer extends MobRenderer {
    private static final Identifier SLIME_LOCATION = new Identifier("textures/entity/slime/slime.png");

    public SlimeRenderer(EntityRenderDispatcher var1, Model var2, float var3) {
        super(var1, var2, var3);
        this.addLayer(new SlimeOuterLayer(this));
    }

    public void render(SlimeEntity var1, double var2, double var4, double var6, float var8, float var9) {
        this.shadowSize = 0.25F * var1.getSize();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected void applyScale(SlimeEntity var1, float var2) {
        float var3 = var1.getSize();
        float var4 = (var1.lastStretch + (var1.stretch - var1.lastStretch) * var2) / (var3 * 0.5F + 1.0F);
        float var5 = 1.0F / (var4 + 1.0F);
        GlStateManager.scalef(var5 * var3, 1.0F / var5 * var3, var5 * var3);
    }

    protected Identifier getTextureLocation(SlimeEntity var1) {
        return SLIME_LOCATION;
    }
}

