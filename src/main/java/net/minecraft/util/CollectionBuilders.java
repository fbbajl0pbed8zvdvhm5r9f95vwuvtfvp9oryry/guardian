package net.minecraft.util;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import java.lang.reflect.Array;
import java.util.ArrayList;
import net.minecraft.class_2555;
import net.minecraft.class_2556;

public class CollectionBuilders {
    public static Iterable method_10515(Class var0, Iterable var1) {
        return new class_2556(var0, (Iterable[])method_10518(Iterable.class, var1), null);
    }

    public static Iterable method_10516(Iterable var0) {
        return method_10519(method_10515(Object.class, var0));
    }

    private static Iterable method_10519(Iterable var0) {
        return Iterables.transform(var0, new class_2555(null));
    }

    private static Object[] method_10518(Class var0, Iterable var1) {
        ArrayList var2 = Lists.newArrayList();

        for (Object var4 : var1) {
            var2.add(var4);
        }

        return var2.toArray(method_10517(var0, var2.size()));
    }

    private static Object[] method_10517(Class var0, int var1) {
        return (Object[])Array.newInstance(var0, var1);
    }
}

