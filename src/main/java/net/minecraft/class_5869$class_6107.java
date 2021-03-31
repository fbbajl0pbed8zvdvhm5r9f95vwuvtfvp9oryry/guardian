package net.minecraft;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.math.floatprovider.FloatProvider;

public class class_5869$class_6107 {
    public static final Codec<class_5869$class_6107> field_31481 = RecordCodecBuilder.create(
        instance -> instance.group(
                FloatProvider.VALUE_CODEC.fieldOf("distance_factor").forGetter(lvt0 -> lvt0.field_31482),
                FloatProvider.VALUE_CODEC.fieldOf("thickness").forGetter(lvt0 -> lvt0.field_31483),
                Codec.intRange(0, Integer.MAX_VALUE).fieldOf("width_smoothness").forGetter(lvt0 -> lvt0.field_31484),
                FloatProvider.VALUE_CODEC.fieldOf("horizontal_radius_factor").forGetter(lvt0 -> lvt0.field_31485),
                Codec.FLOAT.fieldOf("vertical_radius_default_factor").forGetter(lvt0 -> lvt0.field_31486),
                Codec.FLOAT.fieldOf("vertical_radius_center_factor").forGetter(lvt0 -> lvt0.field_31487)
            )
            .apply(instance, class_5869$class_6107::new)
    );
    public final FloatProvider field_31482;
    public final FloatProvider field_31483;
    public final int field_31484;
    public final FloatProvider field_31485;
    public final float field_31486;
    public final float field_31487;

    public class_5869$class_6107(FloatProvider floatProvider, FloatProvider floatProvider2, int i, FloatProvider floatProvider3, float f, float g) {
        this.field_31484 = i;
        this.field_31485 = floatProvider3;
        this.field_31486 = f;
        this.field_31487 = g;
        this.field_31482 = floatProvider;
        this.field_31483 = floatProvider2;
    }
}

