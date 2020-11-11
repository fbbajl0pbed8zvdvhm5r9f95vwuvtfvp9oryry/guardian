package net.minecraft;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
interface class_5676$class_5680<T> {
    List<T> method_32626();

    List<T> method_32629();

    static <T> class_5676$class_5680<T> method_32627(List<T> list) {
        final List<T> list2 = ImmutableList.copyOf(list);
        return new class_5676$class_5680<T>() {
            @Override
            public List<T> method_32626() {
                return list2;
            }

            @Override
            public List<T> method_32629() {
                return list2;
            }
        };
    }

    static <T> class_5676$class_5680<T> method_32628(final BooleanSupplier booleanSupplier, List<T> list, List<T> list2) {
        final List<T> list3 = ImmutableList.copyOf(list);
        final List<T> list4 = ImmutableList.copyOf(list2);
        return new class_5676$class_5680<T>() {
            @Override
            public List<T> method_32626() {
                return booleanSupplier.getAsBoolean() ? list4 : list3;
            }

            @Override
            public List<T> method_32629() {
                return list3;
            }
        };
    }
}

