package net.minecraft.client;

import java.io.OutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_1512 extends class_1508 {
    private byte[] field_5903;

    public class_1512(String var1, byte[] var2, int var3, int var4) {
        super(var1, var3, var4);
        this.field_5903 = var2;
    }

    public class_1512 method_5111() {
        try {
            this.field_5899.setDoOutput(true);
            this.field_5899.setDoInput(true);
            this.field_5899.setRequestMethod("PUT");
            OutputStream var1 = this.field_5899.getOutputStream();
            var1.write(this.field_5903);
            var1.flush();
            return this;
        } catch (Exception var2) {
            throw new class_1507("Failed URL: " + this.field_5900, var2);
        }
    }
}

