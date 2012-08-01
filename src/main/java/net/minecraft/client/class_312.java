package net.minecraft.client;

import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class class_312 extends class_287 implements Comparable {
    private final String field_876;

    class_312(String var1) {
        if (var1 == null) {
            throw new NullPointerException("Attempt to construct a JsonString with a null value.");
        }

        this.field_876 = var1;
    }

    @Override
    public class_305 method_702() {
        return class_305.STRING;
    }

    @Override
    public String method_707() {
        return this.field_876;
    }

    @Override
    public Map method_708() {
        throw new IllegalStateException("Attempt to get fields on a JsonNode without fields.");
    }

    @Override
    public List method_705() {
        throw new IllegalStateException("Attempt to get elements on a JsonNode without elements.");
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (var1 != null && this.getClass() == var1.getClass()) {
            class_312 var2 = (class_312)var1;
            return this.field_876.equals(var2.field_876);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.field_876.hashCode();
    }

    @Override
    public String toString() {
        return "JsonStringNode value:[" + this.field_876 + "]";
    }

    public int compareTo(class_312 var1) {
        return this.field_876.compareTo(var1.field_876);
    }
}

