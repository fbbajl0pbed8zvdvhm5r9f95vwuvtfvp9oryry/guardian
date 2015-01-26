package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ClientException extends Exception {
    public ClientException(String string) {
        super(string);
    }
}

