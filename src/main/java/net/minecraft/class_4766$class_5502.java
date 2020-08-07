package net.minecraft;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryLookupCodec;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.MultiNoiseBiomeSource;

final class class_4766$class_5502 {
    public static final MapCodec<class_4766$class_5502> field_26694 = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Identifier.CODEC
                    .flatXmap(
                        identifier -> Optional.ofNullable(MultiNoiseBiomeSource.Preset.method_31086().get(identifier))
                            .map(DataResult::success)
                            .orElseGet(() -> DataResult.error("Unknown preset: " + identifier)),
                        preset -> DataResult.success(MultiNoiseBiomeSource.Preset.method_31087(preset))
                    )
                    .fieldOf("preset")
                    .stable()
                    .forGetter(class_4766$class_5502::method_31094),
                RegistryLookupCodec.of(Registry.BIOME_KEY).forGetter(class_4766$class_5502::method_31098),
                Codec.LONG.fieldOf("seed").stable().forGetter(class_4766$class_5502::method_31100)
            )
            .apply(instance, instance.stable(class_4766$class_5502::new))
    );
    private final MultiNoiseBiomeSource.Preset field_26695;
    private final Registry<Biome> field_26696;
    private final long field_26697;

    private class_4766$class_5502(MultiNoiseBiomeSource.Preset preset, Registry<Biome> registry, long l) {
        this.field_26695 = preset;
        this.field_26696 = registry;
        this.field_26697 = l;
    }

    public MultiNoiseBiomeSource.Preset method_31094() {
        return this.field_26695;
    }

    public Registry<Biome> method_31098() {
        return this.field_26696;
    }

    public long method_31100() {
        return this.field_26697;
    }

    public MultiNoiseBiomeSource method_31101() {
        return this.field_26695.getBiomeSource(this.field_26696, this.field_26697);
    }
}

