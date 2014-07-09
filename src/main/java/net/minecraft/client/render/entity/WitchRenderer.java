package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.WitchItemInHandLayer;
import net.minecraft.client.render.model.entity.WitchModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class WitchRenderer extends MobRenderer {
    private static final Identifier WITCH_LOCATION = new Identifier("textures/entity/witch.png");

    public WitchRenderer(EntityRenderDispatcher var1) {
        super(var1, new WitchModel(0.0F), 0.5F);
        this.addLayer(new WitchItemInHandLayer(this));
    }

    public void render(WitchEntity var1, double var2, double var4, double var6, float var8, float var9) {
        ((WitchModel)this.model).itemInHand = var1.getDisplayItemInHand() != null;
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(WitchEntity var1) {
        return WITCH_LOCATION;
    }

    @Override
    public void glTranslate() {
        GlStateManager.translatef(0.0F, 0.1875F, 0.0F);
    }

    protected void applyScale(WitchEntity var1, float var2) {
        float var3 = 0.9375F;
        GlStateManager.scalef(var3, var3, var3);
    }
}

