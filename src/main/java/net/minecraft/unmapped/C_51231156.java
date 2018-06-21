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

public class C_51231156 extends C_78351241 {
    public C_51231156(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_90491188);
        C_50967849<?> c_509678492 = this.m_25473915().m_12844247(C_17592268.f_90491188);
        C_50967849<?> c_509678493 = c_50967849.m_14105428("Level");
        C_50967849<?> c_509678494 = c_509678492.m_14105428("Level");
        C_50967849<?> c_509678495 = c_509678493.m_14105428("TileTicks");
        C_82644596<?> c_82644596 = C_17592268.m_30143339("Level", c_509678493);
        C_82644596<?> c_826445962 = C_17592268.m_30143339("TileTicks", c_509678495);
        return this.m_17688254(
            "ChunkToProtoChunkFix",
            c_50967849,
            this.m_25473915().m_12844247(C_17592268.f_90491188),
            c_32811432 -> c_32811432.m_80759990(
                c_82644596,
                c_509678494,
                c_32811432x -> {
                    Optional<? extends Stream<? extends C_22499196<?>>> optional = c_32811432x.m_17268687(c_826445962)
                        .map(C_32811432::m_48961936)
                        .flatMap(C_22499196::m_65668453);
                    return c_509678494.m_50411663(
                            c_32811432x.m_21880976(C_17592268.m_72489512(), c_22499196 -> this.m_45819653(c_22499196, optional)).m_48961936()
                        )
                        .m_43755248()
                        .orElseThrow(() -> new IllegalStateException("Could not read the new chunk"));
                }
            )
        );
    }

    private C_22499196<?> m_45819653(C_22499196<?> c_22499196, Optional<? extends Stream<? extends C_22499196<?>>> optional) {
        ChunkStatus chunkStatus = ChunkStatus.EMPTY;
        if (c_22499196.m_01521526("TerrainPopulated")
            && (!c_22499196.m_58132698("LightPopulated").flatMap(C_22499196::m_12658505).isPresent() || c_22499196.m_01521526("LightPopulated"))) {
            chunkStatus = ChunkStatus.MOBS_SPAWNED;
        }

        c_22499196 = c_22499196.m_19569765("Status", c_22499196.m_87124683(chunkStatus.getKey()));
        c_22499196 = c_22499196.m_19569765("hasLegacyStructureData", c_22499196.m_41356851(true));
        if (chunkStatus != ChunkStatus.EMPTY) {
            Optional<ByteBuffer> optional2 = c_22499196.m_58132698("Biomes").flatMap(C_22499196::m_02796294);
            if (optional2.isPresent()) {
                ByteBuffer byteBuffer = optional2.get();
                int[] is = new int[256];

                for (int i = 0; i < is.length; i++) {
                    if (i < byteBuffer.capacity()) {
                        is[i] = byteBuffer.get(i) & 255;
                    }
                }

                c_22499196 = c_22499196.m_19569765("Biomes", c_22499196.m_71979577(Arrays.stream(is)));
            }

            C_22499196<?> c_224991962 = c_22499196;
            List<C_22499196<?>> list = IntStream.range(0, 16).mapToObj(ix -> c_224991962.m_24652055(Stream.empty())).collect(Collectors.toList());
            if (optional.isPresent()) {
                optional.get().forEach(c_224991962x -> {
                    int ix = c_224991962x.m_62446335("x");
                    int j = c_224991962x.m_62446335("y");
                    int k = c_224991962x.m_62446335("z");
                    short s = ProtoChunk.packBlockPos(new BlockPos(ix, j, k));
                    list.set(j >> 4, list.get(j >> 4).m_59896967(c_224991962.m_03445762(s)));
                });
                c_22499196 = c_22499196.m_19569765("ToBeTicked", c_22499196.m_24652055(list.stream()));
            }
        }

        return c_22499196;
    }
}

