package net.minecraft.client;

import java.util.LinkedList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class class_279 implements class_288 {
    private final List field_840 = new LinkedList();

    class_279() {
    }

    public class_279 method_691(class_288 var1) {
        this.field_840.add(var1);
        return this;
    }

    public class_311 method_690() {
        LinkedList var1 = new LinkedList();

        for (class_288 var3 : this.field_840) {
            var1.add(var3.method_709());
        }

        return class_297.method_725(var1);
    }
}

