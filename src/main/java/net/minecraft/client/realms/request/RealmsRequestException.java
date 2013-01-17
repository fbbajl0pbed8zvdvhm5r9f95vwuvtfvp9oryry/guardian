package net.minecraft.client.realms.request;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RealmsRequestException extends RuntimeException {
    public RealmsRequestException(String var1, Exception var2) {
        super(var1, var2);
    }
}

