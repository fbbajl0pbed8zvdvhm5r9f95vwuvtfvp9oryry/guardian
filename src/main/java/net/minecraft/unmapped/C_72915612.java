package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;

@Environment(EnvType.CLIENT)
public interface C_72915612 {
    ModelPart m_31005909();

    default void m_24613853(float f) {
        this.m_31005909().transform(f);
    }
}

