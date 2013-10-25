package net.minecraft.client;

import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_1686 extends URLConnection {
    class_1686(class_1685 var1, URL var2) {
        super(var2);
        this.field_8204 = var1;
    }

    @Override
    public void connect() {
    }

    @Override
    public InputStream getInputStream() {
        return MinecraftClient.getInstance().getResourceManager().getResource(this.field_8204.field_8203).getInputStream();
    }
}

