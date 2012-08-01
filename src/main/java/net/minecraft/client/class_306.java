package net.minecraft.client;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class class_306 extends class_287 {
    private static final Pattern field_870 = Pattern.compile("(-?)(0|([1-9]([0-9]*)))(\\.[0-9]+)?((e|E)(\\+|-)?[0-9]+)?");
    private final String field_871;

    class_306(String var1) {
        if (var1 == null) {
            throw new NullPointerException("Attempt to construct a JsonNumber with a null value.");
        }

        if (!field_870.matcher(var1).matches()) {
            throw new IllegalArgumentException(
                "Attempt to construct a JsonNumber with a String [" + var1 + "] that does not match the JSON number specification."
            );
        }

        this.field_871 = var1;
    }

    @Override
    public class_305 method_702() {
        return class_305.NUMBER;
    }

    @Override
    public String method_707() {
        return this.field_871;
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
            class_306 var2 = (class_306)var1;
            return this.field_871.equals(var2.field_871);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.field_871.hashCode();
    }

    @Override
    public String toString() {
        return "JsonNumberNode value:[" + this.field_871 + "]";
    }
}

