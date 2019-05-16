package net.minecraft.unmapped;

import com.mojang.datafixers.DataFixer;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import java.io.File;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.world.chunk.WorldChunkSection;

public class C_6863048 extends C_6222595<C_3782396> {
    private final C_6863048.C_4030578 f_2608291 = new C_6863048.C_4030578();

    public C_6863048(File file, DataFixer dataFixer) {
        super(file, C_3782396::new, C_3782396::new, dataFixer, C_2536913.f_2011378);
    }

    public void m_1809123(BlockPos blockPos, C_4402181 c_4402181) {
        this.m_2564937(SectionPos.of(blockPos).toLong()).m_9866340(blockPos, c_4402181);
    }

    public void m_9396955(BlockPos blockPos) {
        this.m_2564937(SectionPos.of(blockPos).toLong()).m_9291483(blockPos);
    }

    public long m_9872875(Predicate<C_4402181> predicate, BlockPos blockPos, int i, C_6863048.C_8566788 c_8566788) {
        return this.m_7848075(predicate, blockPos, i, c_8566788).count();
    }

    private Stream<C_7624804> m_7848075(Predicate<C_4402181> predicate, BlockPos blockPos, int i, C_6863048.C_8566788 c_8566788) {
        int j = i * i;
        return ChunkPos.m_7911728(new ChunkPos(blockPos), Math.floorDiv(i, 16))
            .flatMap(chunkPos -> this.m_9213127(predicate, chunkPos, c_8566788).filter(c_7624804 -> c_7624804.m_9336560().squaredDistanceTo(blockPos) <= j));
    }

    public Stream<C_7624804> m_9213127(Predicate<C_4402181> predicate, ChunkPos chunkPos, C_6863048.C_8566788 c_8566788) {
        return IntStream.range(0, 16).boxed().flatMap(integer -> this.m_5869573(predicate, SectionPos.of(chunkPos, integer).toLong(), c_8566788));
    }

    private Stream<C_7624804> m_5869573(Predicate<C_4402181> predicate, long l, C_6863048.C_8566788 c_8566788) {
        return this.m_6105818(l).map(c_3782396 -> c_3782396.m_3823240(predicate, c_8566788)).orElseGet(Stream::empty);
    }

    public Optional<BlockPos> m_0509194(Predicate<C_4402181> predicate, Predicate<BlockPos> predicate2, BlockPos blockPos, int i, C_6863048.C_8566788 c_8566788) {
        return this.m_7848075(predicate, blockPos, i, c_8566788).map(C_7624804::m_9336560).filter(predicate2).findFirst();
    }

    public Optional<BlockPos> m_1575682(Predicate<C_4402181> predicate, Predicate<BlockPos> predicate2, BlockPos blockPos, int i, C_6863048.C_8566788 c_8566788) {
        return this.m_7848075(predicate, blockPos, i, c_8566788)
            .map(C_7624804::m_9336560)
            .sorted(Comparator.comparingDouble(blockPos2 -> blockPos2.squaredDistanceTo(blockPos)))
            .filter(predicate2)
            .findFirst();
    }

    public Optional<BlockPos> m_9844144(Predicate<C_4402181> predicate, Predicate<BlockPos> predicate2, BlockPos blockPos, int i) {
        return this.m_7848075(predicate, blockPos, i, C_6863048.C_8566788.f_9773064)
            .filter(c_7624804 -> predicate2.test(c_7624804.m_9336560()))
            .findFirst()
            .map(c_7624804 -> {
                c_7624804.m_0684193();
                return c_7624804.m_9336560();
            });
    }

    public Optional<BlockPos> m_7820412(Predicate<C_4402181> predicate, Predicate<BlockPos> predicate2, BlockPos blockPos, int i) {
        return this.m_7848075(predicate, blockPos, i, C_6863048.C_8566788.f_9773064)
            .sorted(Comparator.comparingDouble(c_7624804 -> c_7624804.m_9336560().squaredDistanceTo(blockPos)))
            .filter(c_7624804 -> predicate2.test(c_7624804.m_9336560()))
            .findFirst()
            .map(c_7624804 -> {
                c_7624804.m_0684193();
                return c_7624804.m_9336560();
            });
    }

    public Optional<BlockPos> m_2937799(
        Predicate<C_4402181> predicate, Predicate<BlockPos> predicate2, C_6863048.C_8566788 c_8566788, BlockPos blockPos, int i, Random random
    ) {
        List<C_7624804> list = this.m_7848075(predicate, blockPos, i, c_8566788).collect(Collectors.toList());
        Collections.shuffle(list, random);
        return list.stream().filter(c_7624804 -> predicate2.test(c_7624804.m_9336560())).findFirst().map(C_7624804::m_9336560);
    }

    public boolean m_4606701(BlockPos blockPos) {
        return this.m_2564937(SectionPos.of(blockPos).toLong()).m_0220182(blockPos);
    }

    public boolean m_7176299(BlockPos blockPos, Predicate<C_4402181> predicate) {
        return this.m_6105818(SectionPos.of(blockPos).toLong()).map(c_3782396 -> c_3782396.m_5928424(blockPos, predicate)).orElse(false);
    }

    public Optional<C_4402181> m_3584198(BlockPos blockPos) {
        C_3782396 c_3782396 = this.m_2564937(SectionPos.of(blockPos).toLong());
        return c_3782396.m_1501359(blockPos);
    }

    public int m_2247199(SectionPos sectionPos) {
        this.f_2608291.m_8699071();
        return this.f_2608291.m_3448744(sectionPos.toLong());
    }

    private boolean m_1106875(long l) {
        Optional<C_3782396> optional = this.m_1647069(l);
        return optional == null
            ? false
            : optional.<Boolean>map(c_3782396 -> c_3782396.m_3823240(C_4402181.f_0193851, C_6863048.C_8566788.f_9018643).count() > 0L).orElse(false);
    }

    @Override
    public void m_1340669(BooleanSupplier booleanSupplier) {
        super.m_1340669(booleanSupplier);
        this.f_2608291.m_8699071();
    }

    @Override
    protected void m_3716717(long l) {
        super.m_3716717(l);
        this.f_2608291.m_8042407(l, this.f_2608291.m_3348420(l), false);
    }

    @Override
    protected void m_1682345(long l) {
        this.f_2608291.m_8042407(l, this.f_2608291.m_3348420(l), false);
    }

    public void m_7744033(ChunkPos chunkPos, WorldChunkSection worldChunkSection) {
        SectionPos sectionPos = SectionPos.of(chunkPos, worldChunkSection.getOffsetY() >> 4);
        Utils.m_1582637(this.m_6105818(sectionPos.toLong()), c_3782396 -> c_3782396.m_2272458(biConsumer -> {
            if (m_1934840(worldChunkSection)) {
                this.m_4418752(worldChunkSection, sectionPos, biConsumer);
            }
        }), () -> {
            if (m_1934840(worldChunkSection)) {
                C_3782396 c_3782396 = this.m_2564937(sectionPos.toLong());
                this.m_4418752(worldChunkSection, sectionPos, c_3782396::m_9866340);
            }
        });
    }

    private static boolean m_1934840(WorldChunkSection worldChunkSection) {
        return C_4402181.m_0892342().anyMatch(worldChunkSection::m_1986342);
    }

    private void m_4418752(WorldChunkSection worldChunkSection, SectionPos sectionPos, BiConsumer<BlockPos, C_4402181> biConsumer) {
        sectionPos.m_7227022()
            .forEach(
                blockPos -> {
                    BlockState blockState = worldChunkSection.getBlockState(
                        SectionPos.blockToLocalCoord(blockPos.getX()),
                        SectionPos.blockToLocalCoord(blockPos.getY()),
                        SectionPos.blockToLocalCoord(blockPos.getZ())
                    );
                    C_4402181.m_7419381(blockState).ifPresent(c_4402181 -> biConsumer.accept(blockPos, c_4402181));
                }
            );
    }

    final class C_4030578 extends C_0956697 {
        private final Long2ByteMap f_9191534 = new Long2ByteOpenHashMap();

        protected C_4030578() {
            super(7, 16, 256);
            this.f_9191534.defaultReturnValue((byte)7);
        }

        @Override
        protected int m_3348420(long l) {
            return C_6863048.this.m_1106875(l) ? 0 : 7;
        }

        @Override
        protected int m_3448744(long l) {
            return this.f_9191534.get(l);
        }

        @Override
        protected void m_5647383(long l, int i) {
            if (i > 6) {
                this.f_9191534.remove(l);
            } else {
                this.f_9191534.put(l, (byte)i);
            }
        }

        public void m_8699071() {
            super.m_1026112(Integer.MAX_VALUE);
        }
    }

    public enum C_8566788 {
        f_9773064(C_7624804::m_8086322),
        f_9018643(C_7624804::m_2493225),
        f_1782613(c_7624804 -> true);

        private final Predicate<? super C_7624804> f_7461170;

        C_8566788(Predicate<? super C_7624804> predicate) {
            this.f_7461170 = predicate;
        }

        public Predicate<? super C_7624804> m_7398215() {
            return this.f_7461170;
        }
    }
}

