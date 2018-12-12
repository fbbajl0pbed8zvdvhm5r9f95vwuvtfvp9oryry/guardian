package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.ZombieRenderer;
import net.minecraft.client.render.model.entity.ZombieModel;
import net.minecraft.entity.living.mob.monster.ZombieEntity;

@Environment(EnvType.CLIENT)
public class C_15214485 extends ZombieRenderer<ZombieEntity, ZombieModel<ZombieEntity>> {
    public C_15214485(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new ZombieModel<>(), new ZombieModel<>(0.5F, true), new ZombieModel<>(1.0F, true));
    }
}

