package net.minecraft.client;

import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class class_278 extends ArrayList {
    class_278(Iterable var1) {
        this.field_839 = var1;

        for (class_287 var3 : this.field_839) {
            this.add(var3);
        }
    }
}

