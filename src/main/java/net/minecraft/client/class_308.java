package net.minecraft.client;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class class_308 extends class_311 {
    private final Map field_873;

    class_308(Map var1) {
        this.field_873 = new HashMap(var1);
    }

    @Override
    public Map method_708() {
        return new HashMap(this.field_873);
    }

    @Override
    public class_305 method_702() {
        return class_305.OBJECT;
    }

    @Override
    public String method_707() {
        throw new IllegalStateException("Attempt to get text on a JsonNode without text.");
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
            class_308 var2 = (class_308)var1;
            return this.field_873.equals(var2.field_873);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.field_873.hashCode();
    }

    @Override
    public String toString() {
        return "JsonObject fields:[" + this.field_873 + "]";
    }
}

