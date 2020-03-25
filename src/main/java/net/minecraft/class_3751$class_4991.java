package net.minecraft;

import java.util.Arrays;
import java.util.Optional;
import net.minecraft.util.StringIdentifiable;

public enum class_3751$class_4991 implements StringIdentifiable {
    field_23329("rollable"),
    field_23330("aligned");

    private final String field_23331;

    class_3751$class_4991(String string) {
        this.field_23331 = string;
    }

    @Override
    public String asString() {
        return this.field_23331;
    }

    public static Optional<class_3751$class_4991> method_26401(String string) {
        return Arrays.stream(values()).filter(enum_ -> enum_.asString().equals(string)).findFirst();
    }
}

