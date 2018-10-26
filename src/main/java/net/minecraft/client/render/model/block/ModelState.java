package net.minecraft.client.render.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.model.ModelRotation;

@Environment(EnvType.CLIENT)
public interface ModelState {
    default ModelRotation getRotation() {
        return ModelRotation.X0_Y0;
    }

    default boolean isUvLocked() {
        return false;
    }
}

