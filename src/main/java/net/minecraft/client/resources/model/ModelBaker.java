package net.minecraft.client.resources.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public interface ModelBaker {
    ResolvedModel getModel(Identifier identifier);

    SpriteGetter sprites();

    <T> T compute(ModelBaker.SharedOperationKey<T> sharedOperationKey);

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    interface SharedOperationKey<T> {
        T compute(ModelBaker modelBaker);
    }
}

