package net.minecraft.client;

import java.security.SecureRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_252 {
    private SecureRandom random;
    private int keyLength;

    public class_252(SecureRandom var1, int var2) {
        this.random = var1;
        this.keyLength = var2;
    }

    public SecureRandom getRandom() {
        return this.random;
    }

    public int getKeyLength() {
        return this.keyLength;
    }
}

