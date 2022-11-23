package net.minecraft.util;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;

public class ByIdMap {
    private static <T> IntFunction<T> createMap(ToIntFunction<T> toIntFunction, T[] objects) {
        if (objects.length == 0) {
            throw new IllegalArgumentException("Empty value list");
        } else {
            Int2ObjectMap<T> int2ObjectMap = new Int2ObjectOpenHashMap();
            Object[] var3 = objects;
            int var4 = objects.length;

            for(int var5 = 0; var5 < var4; ++var5) {
                T object = var3[var5];
                int i = toIntFunction.applyAsInt(object);
                T object2 = int2ObjectMap.put(i, object);
                if (object2 != null) {
                    throw new IllegalArgumentException("Duplicate entry on id " + i + ": current=" + object + ", previous=" + object2);
                }
            }

            return int2ObjectMap;
        }
    }

    public static <T> IntFunction<T> sparse(ToIntFunction<T> toIntFunction, T[] objects, T object) {
        IntFunction<T> intFunction = createMap(toIntFunction, objects);
        return (i) -> {
            return Objects.requireNonNullElse(intFunction.apply(i), object);
        };
    }

    private static <T> T[] createSortedArray(ToIntFunction<T> toIntFunction, T[] objects) {
        int i = objects.length;
        if (i == 0) {
            throw new IllegalArgumentException("Empty value list");
        } else {
            T[] objects2 = (Object[])objects.clone();
            Arrays.fill(objects2, (Object)null);
            Object[] var4 = objects;
            int var5 = objects.length;

            for(int var6 = 0; var6 < var5; ++var6) {
                T object = var4[var6];
                int j = toIntFunction.applyAsInt(object);
                if (j < 0 || j >= i) {
                    throw new IllegalArgumentException("Values are not continous, found index " + j + " for value " + object);
                }

                T object2 = objects2[j];
                if (object2 != null) {
                    throw new IllegalArgumentException("Duplicate entry on id " + j + ": current=" + object + ", previous=" + object2);
                }

                objects2[j] = object;
            }

            for(int k = 0; k < i; ++k) {
                if (objects2[k] == null) {
                    throw new IllegalArgumentException("Missing value at index: " + k);
                }
            }

            return objects2;
        }
    }

    public static <T> IntFunction<T> continuous(ToIntFunction<T> toIntFunction, T[] objects, OutOfBoundsStrategy outOfBoundsStrategy) {
        T[] objects2 = createSortedArray(toIntFunction, objects);
        int i = objects2.length;
        IntFunction var10000;
        switch (outOfBoundsStrategy) {
            case ZERO:
                T object = objects2[0];
                var10000 = (j) -> {
                    return j >= 0 && j < i ? objects2[j] : object;
                };
                break;
            case WRAP:
                var10000 = (j) -> {
                    return objects2[Mth.positiveModulo(j, i)];
                };
                break;
            case CLAMP:
                var10000 = (j) -> {
                    return objects2[Mth.clamp((int)j, (int)0, (int)(i - 1))];
                };
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        return var10000;
    }

    public static enum OutOfBoundsStrategy {
        ZERO,
        WRAP,
        CLAMP;
    }
}

