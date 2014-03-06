package net.minecraft.server;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class UserConverter__ConversionException extends RuntimeException {
    private UserConverter__ConversionException(String var1, Throwable var2) {
        super(var1, var2);
    }

    private UserConverter__ConversionException(String var1) {
        super(var1);
    }
}

