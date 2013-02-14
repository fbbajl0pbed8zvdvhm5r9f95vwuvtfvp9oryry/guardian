package net.minecraft.client.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RealmsException extends Exception {
    public final int httpResultCode;
    public final String httpResponseContent;

    public RealmsException(int var1, String var2) {
        super(var2);
        this.httpResultCode = var1;
        this.httpResponseContent = var2;
    }
}

