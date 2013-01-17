package net.minecraft.client.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RealmsException extends Exception {
    public final int responseCode;
    public final String error;

    public RealmsException(int var1, String var2) {
        super("code=" + var1 + " content=" + var2);
        this.responseCode = var1;
        this.error = var2;
    }
}

