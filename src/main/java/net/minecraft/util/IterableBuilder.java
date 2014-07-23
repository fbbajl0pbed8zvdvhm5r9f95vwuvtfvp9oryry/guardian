package net.minecraft.util;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import java.lang.reflect.Array;
import java.util.ArrayList;

public class IterableBuilder {
    public static Iterable iterableIterableToArrayIterable(Class var0, Iterable var1) {
        return new IterableBuilder__ArrayIterable(var0, (Iterable[])iterableToArray(Iterable.class, var1), null);
    }

    public static Iterable iterableIterableToListIterable(Iterable var0) {
        return arrayIterableToListIterable(iterableIterableToArrayIterable(Object.class, var0));
    }

    private static Iterable arrayIterableToListIterable(Iterable var0) {
        return Iterables.transform(var0, new IterableBuilder__ArrayToListFunction(null));
    }

    private static Object[] iterableToArray(Class var0, Iterable var1) {
        ArrayList var2 = Lists.newArrayList();

        for (Object var4 : var1) {
            var2.add(var4);
        }

        return var2.toArray(newArray(var0, var2.size()));
    }

    private static Object[] newArray(Class var0, int var1) {
        return (Object[])Array.newInstance(var0, var1);
    }
}

