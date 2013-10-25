package net.minecraft.client;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class class_5080 {
    @Override
    public String toString() {
        StringBuilder var1 = new StringBuilder("{");

        for (Field var5 : this.getClass().getFields()) {
            if (!method_22344(var5)) {
                try {
                    var1.append(var5.getName()).append("=").append(var5.get(this)).append(" ");
                } catch (IllegalAccessException var7) {
                }
            }
        }

        var1.deleteCharAt(var1.length() - 1);
        var1.append('}');
        return var1.toString();
    }

    private static boolean method_22344(Field var0) {
        return Modifier.isStatic(var0.getModifiers());
    }
}

