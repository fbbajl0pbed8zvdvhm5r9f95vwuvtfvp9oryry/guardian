package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ArmorLayer;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.client.render.model.entity.ZombieModel;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ZombieRenderer extends UndeadMobRenderer<ZombieEntity> {
    private static final Identifier ZOMBIE_LOCATION = new Identifier("textures/entity/zombie/zombie.png");

    public ZombieRenderer(EntityRenderDispatcher entityRenderDispatcher, HumanoidModel humanoidModel) {
        super(entityRenderDispatcher, humanoidModel, 0.5F);
        this.addLayer(this.createArmorLayer());
    }

    public ZombieRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        this(entityRenderDispatcher, new ZombieModel());
    }

    protected ArmorLayer createArmorLayer() {
        return new ArmorLayer(this) {
            @Override
            protected void hideAll() {
                this.innerModel = new ZombieModel(0.5F, true);
                this.outerModel = new ZombieModel(1.0F, true);
            }
        };
    }

    protected Identifier getTextureLocation(ZombieEntity zombieEntity) {
        return ZOMBIE_LOCATION;
    }

    protected void applyRotation(ZombieEntity zombieEntity, float f, float g, float h) {
        if (zombieEntity.isConvertingInWater()) {
            g += (float)(Math.cos(zombieEntity.ticks * 3.25) * Math.PI * 0.25);
        }

        super.applyRotation(zombieEntity, f, g, h);
    }
}

