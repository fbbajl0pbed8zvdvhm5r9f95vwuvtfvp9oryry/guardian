package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.entity.layer.WornSkullLayer;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class UndeadMobRenderer extends MobRenderer {
    private static final Identifier STEVE_LOCATION = new Identifier("textures/entity/steve.png");
    protected HumanoidModel model;
    protected float size;

    public UndeadMobRenderer(EntityRenderDispatcher var1, HumanoidModel var2, float var3) {
        this(var1, var2, var3, 1.0F);
        this.addLayer(new ItemInHandLayer(this));
    }

    public UndeadMobRenderer(EntityRenderDispatcher var1, HumanoidModel var2, float var3, float var4) {
        super(var1, var2, var3);
        this.model = var2;
        this.size = var4;
        this.addLayer(new WornSkullLayer(this.dispatcher, var2.head));
    }

    protected Identifier getTextureLocation(MobEntity var1) {
        return STEVE_LOCATION;
    }

    @Override
    public void glTranslate() {
        GlStateManager.translatef(0.0F, 0.1875F, 0.0F);
    }
}

