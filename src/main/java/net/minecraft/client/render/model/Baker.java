package net.minecraft.client.render.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_7775$class_12356;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public interface Baker {
    BakedSimpleModel getModel(Identifier id);

    BlockModelPart method_76673();

    ErrorCollectingSpriteGetter getSpriteGetter();

    class_7775$class_12356 method_76674();

    <T> T compute(Baker.ResolvableCacheKey<T> key);

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    interface ResolvableCacheKey<T> {
        T compute(Baker baker);
    }
}

