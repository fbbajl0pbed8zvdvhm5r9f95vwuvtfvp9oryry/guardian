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

public class C_94545702 extends C_20669541<C_82261543> {
    private final C_94545702.C_80338788 f_82095801 = new C_94545702.C_80338788();

    public C_94545702(File file, DataFixer dataFixer) {
        super(file, C_82261543::new, C_82261543::new, dataFixer, C_49339849.POI_CHUNK);
    }

    public void m_94148024(BlockPos blockPos, C_99937716 c_99937716) {
        this.m_21978066(SectionPos.of(blockPos).toLong()).m_03079272(blockPos, c_99937716);
    }

    public void m_89311560(BlockPos blockPos) {
        this.m_21978066(SectionPos.of(blockPos).toLong()).m_64205676(blockPos);
    }

    public long m_37355422(Predicate<C_99937716> predicate, BlockPos blockPos, int i, C_94545702.C_69834923 c_69834923) {
        return this.m_19712875(predicate, blockPos, i, c_69834923).count();
    }

    private Stream<C_86523096> m_19712875(Predicate<C_99937716> predicate, BlockPos blockPos, int i, C_94545702.C_69834923 c_69834923) {
        int j = i * i;
        return ChunkPos.m_97908082(new ChunkPos(blockPos), Math.floorDiv(i, 16))
            .flatMap(
                chunkPos -> this.m_64768333(predicate, chunkPos, c_69834923).filter(c_86523096 -> c_86523096.m_24181449().squaredDistanceTo(blockPos) <= j)
            );
    }

    public Stream<C_86523096> m_64768333(Predicate<C_99937716> predicate, ChunkPos chunkPos, C_94545702.C_69834923 c_69834923) {
        return IntStream.range(0, 16).boxed().flatMap(integer -> this.m_52778957(predicate, SectionPos.of(chunkPos, integer).toLong(), c_69834923));
    }

    private Stream<C_86523096> m_52778957(Predicate<C_99937716> predicate, long l, C_94545702.C_69834923 c_69834923) {
        return this.m_86088926(l).map(c_82261543 -> c_82261543.m_58575556(predicate, c_69834923)).orElseGet(Stream::empty);
    }

    public Optional<BlockPos> m_72717661(
        Predicate<C_99937716> predicate, Predicate<BlockPos> predicate2, BlockPos blockPos, int i, C_94545702.C_69834923 c_69834923
    ) {
        return this.m_19712875(predicate, blockPos, i, c_69834923).map(C_86523096::m_24181449).filter(predicate2).findFirst();
    }

    public Optional<BlockPos> m_89886322(
        Predicate<C_99937716> predicate, Predicate<BlockPos> predicate2, BlockPos blockPos, int i, C_94545702.C_69834923 c_69834923
    ) {
        return this.m_19712875(predicate, blockPos, i, c_69834923)
            .map(C_86523096::m_24181449)
            .sorted(Comparator.comparingDouble(blockPos2 -> blockPos2.squaredDistanceTo(blockPos)))
            .filter(predicate2)
            .findFirst();
    }

    public Optional<BlockPos> m_09254502(Predicate<C_99937716> predicate, Predicate<BlockPos> predicate2, BlockPos blockPos, int i) {
        return this.m_19712875(predicate, blockPos, i, C_94545702.C_69834923.HAS_SPACE)
            .filter(c_86523096 -> predicate2.test(c_86523096.m_24181449()))
            .findFirst()
            .map(c_86523096 -> {
                c_86523096.m_85228693();
                return c_86523096.m_24181449();
            });
    }

    public Optional<BlockPos> m_07256638(Predicate<C_99937716> predicate, Predicate<BlockPos> predicate2, BlockPos blockPos, int i) {
        return this.m_19712875(predicate, blockPos, i, C_94545702.C_69834923.HAS_SPACE)
            .sorted(Comparator.comparingDouble(c_86523096 -> c_86523096.m_24181449().squaredDistanceTo(blockPos)))
            .filter(c_86523096 -> predicate2.test(c_86523096.m_24181449()))
            .findFirst()
            .map(c_86523096 -> {
                c_86523096.m_85228693();
                return c_86523096.m_24181449();
            });
    }

    public Optional<BlockPos> m_60215660(
        Predicate<C_99937716> predicate, Predicate<BlockPos> predicate2, C_94545702.C_69834923 c_69834923, BlockPos blockPos, int i, Random random
    ) {
        List<C_86523096> list = this.m_19712875(predicate, blockPos, i, c_69834923).collect(Collectors.toList());
        Collections.shuffle(list, random);
        return list.stream().filter(c_86523096 -> predicate2.test(c_86523096.m_24181449())).findFirst().map(C_86523096::m_24181449);
    }

    public boolean m_06617955(BlockPos blockPos) {
        return this.m_21978066(SectionPos.of(blockPos).toLong()).m_18996856(blockPos);
    }

    public boolean m_11438261(BlockPos blockPos, Predicate<C_99937716> predicate) {
        return this.m_86088926(SectionPos.of(blockPos).toLong()).map(c_82261543 -> c_82261543.m_64079618(blockPos, predicate)).orElse(false);
    }

    public Optional<C_99937716> m_45447779(BlockPos blockPos) {
        C_82261543 c_82261543 = this.m_21978066(SectionPos.of(blockPos).toLong());
        return c_82261543.m_50471046(blockPos);
    }

    public int m_31903998(SectionPos sectionPos) {
        this.f_82095801.m_08250585();
        return this.f_82095801.m_46092813(sectionPos.toLong());
    }

    private boolean m_72017940(long l) {
        Optional<C_82261543> optional = this.m_76353228(l);
        return optional == null
            ? false
            : optional.<Boolean>map(c_82261543 -> c_82261543.m_58575556(C_99937716.f_83270137, C_94545702.C_69834923.IS_OCCUPIED).count() > 0L).orElse(false);
    }

    @Override
    public void m_60023528(BooleanSupplier booleanSupplier) {
        super.m_60023528(booleanSupplier);
        this.f_82095801.m_08250585();
    }

    @Override
    protected void m_62874200(long l) {
        super.m_62874200(l);
        this.f_82095801.m_74803547(l, this.f_82095801.m_38391197(l), false);
    }

    @Override
    protected void m_16482071(long l) {
        this.f_82095801.m_74803547(l, this.f_82095801.m_38391197(l), false);
    }

    public void m_41647160(ChunkPos chunkPos, WorldChunkSection worldChunkSection) {
        SectionPos sectionPos = SectionPos.of(chunkPos, worldChunkSection.getOffsetY() >> 4);
        Utils.m_03198809(this.m_86088926(sectionPos.toLong()), c_82261543 -> c_82261543.m_74973944(biConsumer -> {
            if (m_02989636(worldChunkSection)) {
                this.m_78331827(worldChunkSection, sectionPos, biConsumer);
            }
        }), () -> {
            if (m_02989636(worldChunkSection)) {
                C_82261543 c_82261543 = this.m_21978066(sectionPos.toLong());
                this.m_78331827(worldChunkSection, sectionPos, c_82261543::m_03079272);
            }
        });
    }

    private static boolean m_02989636(WorldChunkSection worldChunkSection) {
        return C_99937716.m_90150375().anyMatch(worldChunkSection::m_04787025);
    }

    private void m_78331827(WorldChunkSection worldChunkSection, SectionPos sectionPos, BiConsumer<BlockPos, C_99937716> biConsumer) {
        sectionPos.m_29713186()
            .forEach(
                blockPos -> {
                    BlockState blockState = worldChunkSection.getBlockState(
                        SectionPos.blockToLocalCoord(blockPos.getX()),
                        SectionPos.blockToLocalCoord(blockPos.getY()),
                        SectionPos.blockToLocalCoord(blockPos.getZ())
                    );
                    C_99937716.m_64774336(blockState).ifPresent(c_99937716 -> biConsumer.accept(blockPos, c_99937716));
                }
            );
    }

    public enum C_69834923 {
        HAS_SPACE(C_86523096::m_89640993),
        IS_OCCUPIED(C_86523096::m_55940855),
        ANY(c_86523096 -> true);

        private final Predicate<? super C_86523096> f_64216978;

        C_69834923(Predicate<? super C_86523096> predicate) {
            this.f_64216978 = predicate;
        }

        public Predicate<? super C_86523096> m_08531326() {
            return this.f_64216978;
        }
    }

    final class C_80338788 extends C_33562525 {
        private final Long2ByteMap f_35798704 = new Long2ByteOpenHashMap();

        protected C_80338788() {
            super(7, 16, 256);
            this.f_35798704.defaultReturnValue((byte)7);
        }

        @Override
        protected int m_38391197(long l) {
            return C_94545702.this.m_72017940(l) ? 0 : 7;
        }

        @Override
        protected int m_46092813(long l) {
            return this.f_35798704.get(l);
        }

        @Override
        protected void m_96468888(long l, int i) {
            if (i > 6) {
                this.f_35798704.remove(l);
            } else {
                this.f_35798704.put(l, (byte)i);
            }
        }

        public void m_08250585() {
            super.m_81276075(Integer.MAX_VALUE);
        }
    }
}

