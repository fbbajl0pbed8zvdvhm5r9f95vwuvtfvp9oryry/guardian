package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ArmorLayer;
import net.minecraft.client.render.model.entity.ZombieVillagerModel;
import net.minecraft.entity.living.mob.monster.ZombieVillagerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ReloadableResourceManager;
import net.minecraft.unmapped.C_70716992;

@Environment(EnvType.CLIENT)
public class ZombieVillagerRenderer extends UndeadMobRenderer<ZombieVillagerEntity, ZombieVillagerModel<ZombieVillagerEntity>> {
    private static final Identifier DEFAULT_LOCATION = new Identifier("textures/entity/zombie_villager/zombie_villager.png");

    public ZombieVillagerRenderer(EntityRenderDispatcher entityRenderDispatcher, ReloadableResourceManager reloadableResourceManager) {
        super(entityRenderDispatcher, new ZombieVillagerModel<>(), 0.5F);
        this.addLayer(new ArmorLayer<>(this, new ZombieVillagerModel(0.5F, true), new ZombieVillagerModel(1.0F, true)));
        this.addLayer(new C_70716992<>(this, reloadableResourceManager, "zombie_villager"));
    }

    protected Identifier getTextureLocation(ZombieVillagerEntity zombieVillagerEntity) {
        return DEFAULT_LOCATION;
    }

    protected void applyRotation(ZombieVillagerEntity zombieVillagerEntity, float f, float g, float h) {
        if (zombieVillagerEntity.isConverting()) {
            g += (float)(Math.cos(zombieVillagerEntity.ticks * 3.25) * Math.PI * 0.25);
        }

        super.applyRotation(zombieVillagerEntity, f, g, h);
    }
}

