package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Baker;

@FunctionalInterface
@Environment(EnvType.CLIENT)
public interface class_7775$class_10897<T> {
    T compute(Baker baker);
}

