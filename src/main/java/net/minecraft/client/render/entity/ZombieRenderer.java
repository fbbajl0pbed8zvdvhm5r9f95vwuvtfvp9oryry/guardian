package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ArmorLayer;
import net.minecraft.client.render.model.entity.ZombieModel;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public abstract class ZombieRenderer<T extends ZombieEntity, M extends ZombieModel<T>> extends UndeadMobRenderer<T, M> {
    private static final Identifier ZOMBIE_LOCATION = new Identifier("textures/entity/zombie/zombie.png");

    protected ZombieRenderer(EntityRenderDispatcher entityRenderDispatcher, M zombieModel, M zombieModel2, M zombieModel3) {
        super(entityRenderDispatcher, zombieModel, 0.5F);
        this.addLayer(new ArmorLayer<>(this, zombieModel2, zombieModel3));
    }

    protected Identifier getTextureLocation(ZombieEntity zombieEntity) {
        return ZOMBIE_LOCATION;
    }

    protected void applyRotation(T zombieEntity, float f, float g, float h) {
        if (zombieEntity.isConvertingInWater()) {
            g += (float)(Math.cos(zombieEntity.ticks * 3.25) * Math.PI * 0.25);
        }

        super.applyRotation(zombieEntity, f, g, h);
    }
}

