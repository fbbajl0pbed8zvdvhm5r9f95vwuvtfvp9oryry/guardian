package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record class_11908(int key, int scancode, int modifiers) implements class_11907 {
    @Override
    public int method_74228() {
        return this.key;
    }
}

