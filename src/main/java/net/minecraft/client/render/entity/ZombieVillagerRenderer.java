package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.entity.layer.ZombieVillagerArmorLayer;
import net.minecraft.client.render.model.entity.ZombieVillagerModel;
import net.minecraft.entity.living.mob.monster.ZombieVillagerEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ZombieVillagerRenderer extends UndeadMobRenderer<ZombieVillagerEntity> {
    private static final Identifier DEFAULT_LOCATION = new Identifier("textures/entity/zombie_villager/zombie_villager.png");
    private static final Identifier FARMER_LOCATION = new Identifier("textures/entity/zombie_villager/zombie_farmer.png");
    private static final Identifier LIBRARIAN_LOCATION = new Identifier("textures/entity/zombie_villager/zombie_librarian.png");
    private static final Identifier PRIEST_LOCATION = new Identifier("textures/entity/zombie_villager/zombie_priest.png");
    private static final Identifier SMITH_LOCATION = new Identifier("textures/entity/zombie_villager/zombie_smith.png");
    private static final Identifier BUTCHER_LOCATION = new Identifier("textures/entity/zombie_villager/zombie_butcher.png");

    public ZombieVillagerRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new ZombieVillagerModel(), 0.5F, 1.0F);
        this.addLayer(new ItemInHandLayer(this));
        this.addLayer(new ZombieVillagerArmorLayer(this));
    }

    protected Identifier getTextureLocation(ZombieVillagerEntity zombieVillagerEntity) {
        switch (zombieVillagerEntity.getProfession()) {
            case 0:
                return FARMER_LOCATION;
            case 1:
                return LIBRARIAN_LOCATION;
            case 2:
                return PRIEST_LOCATION;
            case 3:
                return SMITH_LOCATION;
            case 4:
                return BUTCHER_LOCATION;
            case 5:
            default:
                return DEFAULT_LOCATION;
        }
    }

    protected void applyRotation(ZombieVillagerEntity zombieVillagerEntity, float f, float g, float h) {
        if (zombieVillagerEntity.isConverting()) {
            g += (float)(Math.cos(zombieVillagerEntity.ticks * 3.25) * Math.PI * 0.25);
        }

        super.applyRotation(zombieVillagerEntity, f, g, h);
    }
}

