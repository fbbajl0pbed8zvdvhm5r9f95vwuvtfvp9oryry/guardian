package net.minecraft;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import java.util.List;

class class_4766$class_5487 {
    private final int field_26439;
    private final DoubleList field_26440;
    public static final Codec<class_4766$class_5487> field_26438 = RecordCodecBuilder.create(
        instance -> instance.group(
                Codec.INT.fieldOf("firstOctave").forGetter(class_4766$class_5487::method_30832),
                Codec.DOUBLE.listOf().fieldOf("amplitudes").forGetter(class_4766$class_5487::method_30834)
            )
            .apply(instance, class_4766$class_5487::new)
    );

    public class_4766$class_5487(int i, List<Double> list) {
        this.field_26439 = i;
        this.field_26440 = new DoubleArrayList(list);
    }

    public int method_30832() {
        return this.field_26439;
    }

    public DoubleList method_30834() {
        return this.field_26440;
    }
}

