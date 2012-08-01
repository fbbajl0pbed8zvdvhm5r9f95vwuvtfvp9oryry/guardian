package net.minecraft.client;

import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class class_280 extends class_287 {
    static final class_280 field_841 = new class_280(class_305.NULL);
    static final class_280 field_842 = new class_280(class_305.TRUE);
    static final class_280 field_843 = new class_280(class_305.FALSE);
    private final class_305 field_844;

    private class_280(class_305 var1) {
        this.field_844 = var1;
    }

    @Override
    public class_305 method_702() {
        return this.field_844;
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
    public List method_705() {
        throw new IllegalStateException("Attempt to get elements on a JsonNode without elements.");
    }
}

