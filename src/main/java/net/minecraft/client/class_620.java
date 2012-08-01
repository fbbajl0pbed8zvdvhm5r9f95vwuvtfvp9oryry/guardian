package net.minecraft.client;

import java.io.InputStream;
import java.net.URL;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_620 extends InputStream {
    private int field_2255;
    private InputStream field_2256;
    byte[] field_2253;

    public class_620(class_619 var1, URL var2, InputStream var3) {
        this.field_2254 = var1;
        this.field_2253 = new byte[1];
        this.field_2256 = var3;
        String var4 = var2.getPath();
        var4 = var4.substring(var4.lastIndexOf("/") + 1);
        this.field_2255 = var4.hashCode();
    }

    @Override
    public int read() {
        int var1 = this.read(this.field_2253, 0, 1);
        return var1 < 0 ? var1 : this.field_2253[0];
    }

    @Override
    public int read(byte[] var1, int var2, int var3) {
        var3 = this.field_2256.read(var1, var2, var3);

        for (int var4 = 0; var4 < var3; var4++) {
            byte var5 = var1[var2 + var4] = (byte)(var1[var2 + var4] ^ this.field_2255 >> 8);
            this.field_2255 = this.field_2255 * 498729871 + 85731 * var5;
        }

        return var3;
    }
}

