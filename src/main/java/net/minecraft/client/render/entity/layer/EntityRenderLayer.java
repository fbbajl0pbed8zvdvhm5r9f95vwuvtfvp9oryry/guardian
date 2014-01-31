package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;

@Environment(EnvType.CLIENT)
public interface EntityRenderLayer {
    void render(LivingEntity livingEntity, float f, float g, float h, float i, float j, float k, float l);

    boolean colorsWhenDamaged();
}

