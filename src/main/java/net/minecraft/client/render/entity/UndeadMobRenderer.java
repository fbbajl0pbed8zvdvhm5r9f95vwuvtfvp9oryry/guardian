package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ElytraLayer;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.entity.layer.WornSkullLayer;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class UndeadMobRenderer<T extends MobEntity> extends MobRenderer<T> {
    private static final Identifier STEVE_LOCATION = new Identifier("textures/entity/steve.png");
    protected HumanoidModel model;
    protected float size;

    public UndeadMobRenderer(EntityRenderDispatcher entityRenderDispatcher, HumanoidModel humanoidModel, float f) {
        this(entityRenderDispatcher, humanoidModel, f, 1.0F);
    }

    public UndeadMobRenderer(EntityRenderDispatcher entityRenderDispatcher, HumanoidModel humanoidModel, float f, float g) {
        super(entityRenderDispatcher, humanoidModel, f);
        this.model = humanoidModel;
        this.size = 1.0F;
        this.addLayer(new WornSkullLayer(humanoidModel.head));
        this.addLayer(new ElytraLayer(this));
        this.addLayer(new ItemInHandLayer(this));
    }

    protected Identifier getTextureLocation(T mobEntity) {
        return STEVE_LOCATION;
    }

    @Override
    public void glTranslate() {
        GlStateManager.translatef(0.0F, 0.1875F, 0.0F);
    }
}

