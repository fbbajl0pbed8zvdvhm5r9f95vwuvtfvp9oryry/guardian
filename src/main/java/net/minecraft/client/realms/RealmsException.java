package net.minecraft.client.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RealmsException extends Exception {
    public final int responseCode;
    public final String error;
    public final int errorCode;
    public final String f_60442179;

    public RealmsException(int var1, String var2, int var3, String var4) {
        super(var2);
        this.responseCode = var1;
        this.error = var2;
        this.errorCode = var3;
        this.f_60442179 = var4;
    }

    @Override
    public String toString() {
        return this.errorCode != -1 ? "Realms ( ErrorCode: " + this.errorCode + " ): " + this.f_60442179 : "Realms: " + this.error;
    }
}

