package net.minecraft;

import com.google.common.base.Predicate;
import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.math.Direction;

public enum class_2558 implements Predicate, StringIdentifiable {
    X("x", class_2560.HORIZONTAL),
    Y("y", class_2560.VERTICAL),
    Z("z", class_2560.HORIZONTAL);

    private static final Map field_11468 = Maps.newHashMap();
    private final String field_11469;
    private final class_2560 field_11470;

    class_2558(String var3, class_2560 var4) {
        this.field_11469 = var3;
        this.field_11470 = var4;
    }

    @Environment(EnvType.CLIENT)
    public static class_2558 method_10544(String var0) {
        return var0 == null ? null : (class_2558)field_11468.get(var0.toLowerCase());
    }

    public String method_10542() {
        return this.field_11469;
    }

    public boolean method_10545() {
        return this.field_11470 == class_2560.VERTICAL;
    }

    public boolean method_10546() {
        return this.field_11470 == class_2560.HORIZONTAL;
    }

    @Override
    public String toString() {
        return this.field_11469;
    }

    public boolean apply(Direction var1) {
        return var1 != null && var1.method_10538() == this;
    }

    public class_2560 method_10547() {
        return this.field_11470;
    }

    @Override
    public String asString() {
        return this.field_11469;
    }

    static {
        for (class_2558 var3 : values()) {
            field_11468.put(var3.method_10542().toLowerCase(), var3);
        }
    }
}

