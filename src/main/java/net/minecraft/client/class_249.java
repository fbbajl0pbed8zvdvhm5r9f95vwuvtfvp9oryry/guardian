package net.minecraft.client;

import java.security.SecureRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_249 {
    protected SecureRandom rand;
    protected int keyLen;

    public void initFromDataThing(class_252 var1) {
        this.rand = var1.getRandom();
        this.keyLen = (var1.getKeyLength() + 7) / 8;
    }

    public byte[] getKeySpecBytes() {
        byte[] var1 = new byte[this.keyLen];
        this.rand.nextBytes(var1);
        return var1;
    }
}

