package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_4867 extends Thread {
    class_4867(class_4866 var1, String var2) {
        super(var2);
        this.field_8360 = var1;
    }

    @Override
    public void run() {
        this.field_8360.field_8359.stop();
    }
}

