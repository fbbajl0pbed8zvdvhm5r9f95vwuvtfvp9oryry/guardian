package net.minecraft.client;

import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
final class class_1685 extends URLStreamHandler {
    class_1685(Identifier var1) {
        this.field_8203 = var1;
    }

    @Override
    protected URLConnection openConnection(URL var1) {
        return new class_1686(this, var1);
    }
}

