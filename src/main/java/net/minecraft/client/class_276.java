package net.minecraft.client;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class class_276 {
    public class_311 method_687(Reader var1) {
        class_282 var2 = new class_282();
        new class_318().method_782(var1, var2);
        return var2.method_697();
    }

    public class_311 method_688(String var1) {
        try {
            return this.method_687(new StringReader(var1));
        } catch (IOException var4) {
            throw new RuntimeException("Coding failure in Argo:  StringWriter gave an IOException", var4);
        }
    }
}

