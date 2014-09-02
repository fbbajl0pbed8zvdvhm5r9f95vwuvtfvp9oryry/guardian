package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.world.level.LevelProperties;

class class_4712 implements Callable {
    class_4712(LevelProperties var1) {
        this.field_4994 = var1;
    }

    public String call() {
        String var1 = "Unknown?";

        try {
            switch (LevelProperties.method_4141(this.field_4994)) {
                case 19132:
                    var1 = "McRegion";
                    break;
                case 19133:
                    var1 = "Anvil";
            }
        } catch (Throwable var3) {
        }

        return String.format("0x%05X - %s", LevelProperties.method_4141(this.field_4994), var1);
    }
}

