package net.minecraft.client;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_827 {
    private String field_3054;

    public class_827(String var1) {
        this.field_3054 = var1;
    }

    public String method_2293(String var1) {
        try {
            String var2 = this.field_3054 + var1;
            MessageDigest var3 = MessageDigest.getInstance("MD5");
            var3.update(var2.getBytes(), 0, var2.length());
            return new BigInteger(1, var3.digest()).toString(16);
        } catch (NoSuchAlgorithmException var4) {
            throw new RuntimeException(var4);
        }
    }
}

