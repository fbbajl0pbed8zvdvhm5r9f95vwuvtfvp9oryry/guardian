package net.minecraft.client;

import java.io.File;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ResourcePackLoader;
import net.minecraft.resource.ZipResourcePack;

@Environment(EnvType.CLIENT)
class class_1884 implements class_2147 {
    class_1884(ResourcePackLoader var1) {
        this.field_8112 = var1;
    }

    @Override
    public void method_8333(File var1) {
        if (ResourcePackLoader.method_7033(this.field_8112)) {
            ResourcePackLoader.method_7035(this.field_8112, false);
            ResourcePackLoader.method_7034(this.field_8112, new ZipResourcePack(var1));
            MinecraftClient.getInstance().method_6624();
        }
    }
}

