package net.minecraft.client;

import java.util.LinkedList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class class_309 implements class_288 {
    private final List field_874 = new LinkedList();

    class_309() {
    }

    public class_309 method_757(class_281 var1) {
        this.field_874.add(var1);
        return this;
    }

    public class_311 method_756() {
        return class_297.method_727(new class_310(this));
    }
}

