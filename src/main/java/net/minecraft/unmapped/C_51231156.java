package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class C_51231156 extends DataFix {
    public C_51231156(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    public TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(DSL.CHUNK);
        Type<?> type2 = this.getOutputSchema().getType(DSL.CHUNK);
        Type<?> type3 = type.findFieldType("Level");
        Type<?> type4 = type2.findFieldType("Level");
        Type<?> type5 = type3.findFieldType("TileTicks");
        OpticFinder<?> opticFinder = DSL.fieldFinder("Level", type3);
        OpticFinder<?> opticFinder2 = DSL.fieldFinder("TileTicks", type5);
        return TypeRewriteRule.seq(
            this.fixTypeEverywhereTyped(
                "ChunkToProtoChunkFix",
                type,
                this.getOutputSchema().getType(DSL.CHUNK),
                typed -> typed.updateTyped(
                    opticFinder,
                    type4,
                    typedx -> {
                        Optional<? extends Stream<? extends Dynamic<?>>> optional = typedx.getOptionalTyped(opticFinder2)
                            .map(Typed::write)
                            .flatMap(Dynamic::getStream);
                        return type4.readTyped(typedx.update(DSL.remainderFinder(), dynamic -> this.m_45819653(dynamic, optional)).write())
                            .getSecond()
                            .orElseThrow(() -> new IllegalStateException("Could not read the new chunk"));
                    }
                )
            ),
            this.writeAndRead(
                "Structure biome inject", this.getInputSchema().getType(DSL.STRUCTURE_FEATURE), this.getOutputSchema().getType(DSL.STRUCTURE_FEATURE)
            )
        );
    }

    private Dynamic<?> m_45819653(Dynamic<?> dynamic, Optional<? extends Stream<? extends Dynamic<?>>> optional) {
        boolean bl = dynamic.getBoolean("TerrainPopulated")
            && (!dynamic.get("LightPopulated").flatMap(Dynamic::getNumberValue).isPresent() || dynamic.getBoolean("LightPopulated"));
        dynamic = dynamic.set("Status", dynamic.createString(bl ? "mobs_spawned" : "empty"));
        dynamic = dynamic.set("hasLegacyStructureData", dynamic.createBoolean(true));
        if (bl) {
            Optional<ByteBuffer> optional2 = dynamic.get("Biomes").flatMap(Dynamic::getByteBuffer);
            if (optional2.isPresent()) {
                ByteBuffer byteBuffer = optional2.get();
                int[] is = new int[256];

                for (int i = 0; i < is.length; i++) {
                    if (i < byteBuffer.capacity()) {
                        is[i] = byteBuffer.get(i) & 255;
                    }
                }

                dynamic = dynamic.set("Biomes", dynamic.createIntList(Arrays.stream(is)));
            }

            Dynamic<?> dynamic2 = dynamic;
            List<Dynamic<?>> list = IntStream.range(0, 16).mapToObj(ix -> dynamic2.createList(Stream.empty())).collect(Collectors.toList());
            if (optional.isPresent()) {
                optional.get().forEach(dynamic2x -> {
                    int ix = dynamic2x.getInt("x");
                    int j = dynamic2x.getInt("y");
                    int k = dynamic2x.getInt("z");
                    short s = m_05050269(ix, j, k);
                    list.set(j >> 4, list.get(j >> 4).merge(dynamic2.createShort(s)));
                });
                dynamic = dynamic.set("ToBeTicked", dynamic.createList(list.stream()));
            }
        }

        return dynamic;
    }

    private static short m_05050269(int i, int j, int k) {
        return (short)(i & 15 | (j & 15) << 4 | (k & 15) << 8);
    }
}

