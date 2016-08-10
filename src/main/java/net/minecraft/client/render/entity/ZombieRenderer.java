package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ArmorLayer;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.model.entity.ZombieModel;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ZombieRenderer extends UndeadMobRenderer<ZombieEntity> {
    private static final Identifier ZOMBIE_LOCATION = new Identifier("textures/entity/zombie/zombie.png");

    public ZombieRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new ZombieModel(), 0.5F, 1.0F);
        this.addLayer(new ItemInHandLayer(this));
        ArmorLayer armorLayer = new ArmorLayer(this) {
            @Override
            protected void hideAll() {
                this.innerModel = new ZombieModel(0.5F, true);
                this.outerModel = new ZombieModel(1.0F, true);
            }
        };
        this.addLayer(armorLayer);
    }

    protected Identifier getTextureLocation(ZombieEntity zombieEntity) {
        return ZOMBIE_LOCATION;
    }
}

