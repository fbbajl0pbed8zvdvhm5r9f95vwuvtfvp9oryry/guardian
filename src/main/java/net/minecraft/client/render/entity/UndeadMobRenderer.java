package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ElytraLayer;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.entity.layer.WornSkullLayer;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class UndeadMobRenderer<T extends MobEntity, M extends HumanoidModel<T>> extends MobRenderer<T, M> {
    private static final Identifier STEVE_LOCATION = new Identifier("textures/entity/steve.png");

    public UndeadMobRenderer(EntityRenderDispatcher entityRenderDispatcher, M humanoidModel, float f) {
        super(entityRenderDispatcher, humanoidModel, f);
        this.addLayer(new WornSkullLayer<>(this));
        this.addLayer(new ElytraLayer<>(this));
        this.addLayer(new ItemInHandLayer<>(this));
    }

    protected Identifier getTextureLocation(T mobEntity) {
        return STEVE_LOCATION;
    }
}

