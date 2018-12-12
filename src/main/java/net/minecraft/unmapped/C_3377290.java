package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;

@Environment(EnvType.CLIENT)
public interface C_3377290 {
    ModelPart m_1668060();

    default void m_8111276(float f) {
        this.m_1668060().transform(f);
    }
}

