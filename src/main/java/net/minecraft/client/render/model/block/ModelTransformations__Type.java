package net.minecraft.client.render.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum ModelTransformations__Type {
    NONE,
    THIRD_PERSON,
    FIRST_PERSON,
    HEAD,
    GUI;
}

