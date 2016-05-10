package net.minecraft;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.util.Identifier;

public class class_2828 {
    private static final Map<Identifier, class_2829.class_2830<?>> field_13251 = Maps.newHashMap();
    private static final Map<Class<? extends class_2829>, class_2829.class_2830<?>> field_13252 = Maps.newHashMap();

    public static <T extends class_2829> void method_12099(class_2829.class_2830<? extends T> lvt0) {
        Identifier identifier = lvt0.method_12103();
        Class<T> class_ = (Class<T>)lvt0.method_12106();
        if (field_13251.containsKey(identifier)) {
            throw new IllegalArgumentException("Can't re-register entity property name " + identifier);
        }

        if (field_13252.containsKey(class_)) {
            throw new IllegalArgumentException("Can't re-register entity property class " + class_.getName());
        }

        field_13251.put(identifier, lvt0);
        field_13252.put(class_, lvt0);
    }

    public static class_2829.class_2830<?> method_12101(Identifier identifier) {
        class_2829.class_2830<?> lvt1 = field_13251.get(identifier);
        if (lvt1 == null) {
            throw new IllegalArgumentException("Unknown loot entity property '" + identifier + "'");
        } else {
            return lvt1;
        }
    }

    public static <T extends class_2829> class_2829.class_2830<T> method_12100(T lvt0) {
        class_2829.class_2830<?> lvt1 = field_13252.get(lvt0.getClass());
        if (lvt1 == null) {
            throw new IllegalArgumentException("Unknown loot entity property " + lvt0);
        } else {
            return (class_2829.class_2830<T>)lvt1;
        }
    }

    static {
        method_12099(new class_2831.class_2832());
    }
}

