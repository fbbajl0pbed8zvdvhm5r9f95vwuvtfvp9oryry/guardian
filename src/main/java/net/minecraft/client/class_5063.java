package net.minecraft.client;

import java.io.OutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_5063 extends class_5060 {
    private byte[] field_22840;

    public class_5063(String var1, byte[] var2, int var3, int var4) {
        super(var1, var3, var4);
        this.field_22840 = var2;
    }

    public class_5063 method_22311() {
        try {
            this.field_22837.setDoInput(true);
            this.field_22837.setDoOutput(true);
            this.field_22837.setUseCaches(false);
            this.field_22837.setRequestMethod("POST");
            OutputStream var1 = this.field_22837.getOutputStream();
            var1.write(this.field_22840);
            var1.flush();
            return this;
        } catch (Exception var2) {
            throw new class_5083("Failed URL: " + this.field_22838, var2);
        }
    }
}

