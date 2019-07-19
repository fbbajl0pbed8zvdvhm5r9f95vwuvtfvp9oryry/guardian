package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.particle.ParticleEffect;

@FunctionalInterface
@Environment(EnvType.CLIENT)
interface class_702$class_4091<T extends ParticleEffect> {
    ParticleFactory<T> create(SpriteProvider spriteProvider);
}

