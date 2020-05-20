package net.minecraft;

import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import java.util.Map;
import java.util.Optional;
import java.util.function.LongFunction;
import net.minecraft.util.Identifier;
import net.minecraft.world.biome.source.MultiNoiseBiomeSource;

public class class_4766$class_5305 {
    private static final Map<Identifier, class_4766$class_5305> field_24724 = Maps.newHashMap();
    public static final MapCodec<Pair<class_4766$class_5305, Long>> field_24722 = Codec.mapPair(
            Identifier.field_25139
                .flatXmap(
                    identifier -> Optional.ofNullable(field_24724.get(identifier))
                        .map(DataResult::success)
                        .orElseGet(() -> DataResult.error("Unknown preset: " + identifier)),
                    lvt0 -> DataResult.success(lvt0.field_24725)
                )
                .fieldOf("preset"),
            Codec.LONG.fieldOf("seed")
        )
        .stable();
    public static final class_4766$class_5305 field_24723 = new class_4766$class_5305(new Identifier("nether"), l -> MultiNoiseBiomeSource.method_28465(l));
    private final Identifier field_24725;
    private final LongFunction<MultiNoiseBiomeSource> field_24726;

    public class_4766$class_5305(Identifier identifier, LongFunction<MultiNoiseBiomeSource> longFunction) {
        this.field_24725 = identifier;
        this.field_24726 = longFunction;
        field_24724.put(identifier, this);
    }

    public MultiNoiseBiomeSource method_28469(long l) {
        return this.field_24726.apply(l);
    }
}

