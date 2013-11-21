package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_1935 extends Thread {
    class_1935(class_1934 var1, String var2) {
        super(var2);
        this.field_8360 = var1;
    }

    @Override
    public void run() {
        this.field_8360.field_8359.method_7252();
    }
}

