package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.GiantEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class GiantRenderer extends MobRenderer {
    private static final Identifier ZOMBIE_LOCATION = new Identifier("textures/entity/zombie/zombie.png");
    private float scale;

    public GiantRenderer(EntityRenderDispatcher var1, Model var2, float var3, float var4) {
        super(var1, var2, var3 * var4);
        this.scale = var4;
        this.addLayer(new ItemInHandLayer(this));
        this.addLayer(new GiantRenderer__83435146(this, this));
    }

    @Override
    public void glTranslate() {
        GlStateManager.translatef(0.0F, 0.1875F, 0.0F);
    }

    protected void applyScale(GiantEntity var1, float var2) {
        GlStateManager.scalef(this.scale, this.scale, this.scale);
    }

    protected Identifier getTextureLocation(GiantEntity var1) {
        return ZOMBIE_LOCATION;
    }
}

