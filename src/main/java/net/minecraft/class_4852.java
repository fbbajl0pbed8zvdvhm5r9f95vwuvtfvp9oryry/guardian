package net.minecraft;

import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
final class class_4852 extends URLStreamHandler {
    class_4852(Identifier var1) {
        this.field_8203 = var1;
    }

    @Override
    protected URLConnection openConnection(URL var1) {
        return new class_4853(this, var1);
    }
}

