package net.minecraft.world.storage.exception;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class WorldStorageException extends Exception {
    public WorldStorageException(String string) {
        super(string);
    }
}

