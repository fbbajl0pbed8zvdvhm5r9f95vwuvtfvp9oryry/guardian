package net.minecraft;

import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
class class_4853 extends URLConnection {
    class_4853(class_4852 var1, URL var2) {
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

