package net.minecraft.unmapped;

import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.ProtoChunk;

public class C_9034910 extends C_2182729 {
    public C_9034910(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_6861002);
        C_9475358<?> c_94753582 = this.m_5723448().m_2073957(C_3580359.f_6861002);
        C_9475358<?> c_94753583 = c_9475358.m_7960740("Level");
        C_9475358<?> c_94753584 = c_94753582.m_7960740("Level");
        C_9475358<?> c_94753585 = c_94753583.m_7960740("TileTicks");
        C_4742812<?> c_4742812 = C_3580359.m_8534045("Level", c_94753583);
        C_4742812<?> c_47428122 = C_3580359.m_8534045("TileTicks", c_94753585);
        return this.m_0921830(
            "ChunkToProtoChunkFix",
            c_9475358,
            this.m_5723448().m_2073957(C_3580359.f_6861002),
            c_2062529 -> c_2062529.m_3081775(
                c_4742812,
                c_94753584,
                c_2062529x -> {
                    Optional<? extends Stream<? extends C_8215692<?>>> optional = c_2062529x.m_9067389(c_47428122)
                        .map(C_2062529::m_0909115)
                        .flatMap(C_8215692::m_3199031);
                    return c_94753584.m_6462567(c_2062529x.m_9613191(C_3580359.m_4619061(), c_8215692 -> this.m_7496976(c_8215692, optional)).m_0909115())
                        .m_2074969()
                        .orElseThrow(() -> new IllegalStateException("Could not read the new chunk"));
                }
            )
        );
    }

    private C_8215692<?> m_7496976(C_8215692<?> c_8215692, Optional<? extends Stream<? extends C_8215692<?>>> optional) {
        ChunkStatus chunkStatus = ChunkStatus.EMPTY;
        if (c_8215692.m_1542783("TerrainPopulated")
            && (!c_8215692.m_4434135("LightPopulated").flatMap(C_8215692::m_3169012).isPresent() || c_8215692.m_1542783("LightPopulated"))) {
            chunkStatus = ChunkStatus.MOBS_SPAWNED;
        }

        c_8215692 = c_8215692.m_8354728("Status", c_8215692.m_7591689(chunkStatus.getKey()));
        c_8215692 = c_8215692.m_8354728("hasLegacyStructureData", c_8215692.m_9505200(true));
        if (chunkStatus != ChunkStatus.EMPTY) {
            Optional<ByteBuffer> optional2 = c_8215692.m_4434135("Biomes").flatMap(C_8215692::m_5543358);
            if (optional2.isPresent()) {
                ByteBuffer byteBuffer = optional2.get();
                int[] is = new int[256];

                for (int i = 0; i < is.length; i++) {
                    if (i < byteBuffer.capacity()) {
                        is[i] = byteBuffer.get(i) & 255;
                    }
                }

                c_8215692 = c_8215692.m_8354728("Biomes", c_8215692.m_6517917(Arrays.stream(is)));
            }

            C_8215692<?> c_82156922 = c_8215692;
            List<C_8215692<?>> list = IntStream.range(0, 16).mapToObj(ix -> c_82156922.m_9862181(Stream.empty())).collect(Collectors.toList());
            if (optional.isPresent()) {
                optional.get().forEach(c_82156922x -> {
                    int ix = c_82156922x.m_5130177("x");
                    int j = c_82156922x.m_5130177("y");
                    int k = c_82156922x.m_5130177("z");
                    short s = ProtoChunk.packBlockPos(new BlockPos(ix, j, k));
                    list.set(j >> 4, list.get(j >> 4).m_8166869(c_82156922.m_5370300(s)));
                });
                c_8215692 = c_8215692.m_8354728("ToBeTicked", c_8215692.m_9862181(list.stream()));
            }
        }

        return c_8215692;
    }
}

