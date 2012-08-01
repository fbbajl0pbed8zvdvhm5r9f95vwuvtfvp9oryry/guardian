package net.minecraft.util;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class MD5MessageDigest {
    private String salt;

    public MD5MessageDigest(String var1) {
        this.salt = var1;
    }

    public String digest(String var1) {
        try {
            String var2 = this.salt + var1;
            MessageDigest var3 = MessageDigest.getInstance("MD5");
            var3.update(var2.getBytes(), 0, var2.length());
            return new BigInteger(1, var3.digest()).toString(16);
        } catch (NoSuchAlgorithmException var4) {
            throw new RuntimeException(var4);
        }
    }
}

