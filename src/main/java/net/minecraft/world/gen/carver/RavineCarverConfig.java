package net.minecraft.world.gen.carver;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.class_5869$class_6107;
import net.minecraft.class_6122;
import net.minecraft.util.math.floatprovider.FloatProvider;
import net.minecraft.world.gen.YOffset;

public class RavineCarverConfig extends CarverConfig {
    public static final Codec<RavineCarverConfig> RAVINE_CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                CarverConfig.CONFIG_CODEC.forGetter(ravineCarverConfig -> ravineCarverConfig),
                FloatProvider.VALUE_CODEC.fieldOf("vertical_rotation").forGetter(ravineCarverConfig -> ravineCarverConfig.field_31479),
                class_5869$class_6107.field_31481.fieldOf("shape").forGetter(ravineCarverConfig -> ravineCarverConfig.field_31480)
            )
            .apply(instance, RavineCarverConfig::new)
    );
    public final FloatProvider field_31479;
    public final class_5869$class_6107 field_31480;

    public RavineCarverConfig(
        float f,
        class_6122 lvt2,
        FloatProvider floatProvider,
        YOffset yOffset,
        CarverDebugConfig carverDebugConfig,
        FloatProvider floatProvider2,
        class_5869$class_6107 lvt7
    ) {
        super(f, lvt2, floatProvider, yOffset, carverDebugConfig);
        this.field_31479 = floatProvider2;
        this.field_31480 = lvt7;
    }

    public RavineCarverConfig(CarverConfig carverConfig, FloatProvider floatProvider, class_5869$class_6107 lvt3) {
        this(
            carverConfig.probability,
            carverConfig.field_31488,
            carverConfig.field_31489,
            carverConfig.field_31490,
            carverConfig.debugConfig,
            floatProvider,
            lvt3
        );
    }
}

