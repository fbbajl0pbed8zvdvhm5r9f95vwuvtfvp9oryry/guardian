package net.minecraft.client.input;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record MouseInput(int button, int modifiers) implements AbstractInput {
    @Override
    public int getKeycode() {
        return this.button;
    }
}

