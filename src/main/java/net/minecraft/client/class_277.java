package net.minecraft.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class class_277 extends class_311 {
    private final List field_838;

    class_277(Iterable var1) {
        this.field_838 = method_689(var1);
    }

    @Override
    public class_305 method_702() {
        return class_305.ARRAY;
    }

    @Override
    public List method_705() {
        return new ArrayList(this.field_838);
    }

    @Override
    public String method_707() {
        throw new IllegalStateException("Attempt to get text on a JsonNode without text.");
    }

    @Override
    public Map method_708() {
        throw new IllegalStateException("Attempt to get fields on a JsonNode without fields.");
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (var1 != null && this.getClass() == var1.getClass()) {
            class_277 var2 = (class_277)var1;
            return this.field_838.equals(var2.field_838);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.field_838.hashCode();
    }

    @Override
    public String toString() {
        return "JsonArray elements:[" + this.field_838 + "]";
    }

    private static List method_689(Iterable var0) {
        return new class_278(var0);
    }
}

