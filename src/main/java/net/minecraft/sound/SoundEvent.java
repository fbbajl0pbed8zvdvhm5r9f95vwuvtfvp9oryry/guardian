package net.minecraft.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;

public class SoundEvent {
    private final Identifier location;

    public SoundEvent(Identifier identifier) {
        this.location = identifier;
    }

    @Environment(EnvType.CLIENT)
    public Identifier getLocation() {
        return this.location;
    }
}

