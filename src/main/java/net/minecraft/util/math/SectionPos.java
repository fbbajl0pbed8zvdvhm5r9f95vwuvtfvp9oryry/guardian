package net.minecraft.util.math;

import java.util.Spliterators.AbstractSpliterator;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.entity.Entity;
import net.minecraft.unmapped.C_4589341;

public class SectionPos extends Vec3i {
    private SectionPos(int i, int j, int k) {
        super(i, j, k);
    }

    public static SectionPos of(int i, int j, int k) {
        return new SectionPos(i, j, k);
    }

    public static SectionPos of(BlockPos blockPos) {
        return new SectionPos(blockToSectionCoord(blockPos.getX()), blockToSectionCoord(blockPos.getY()), blockToSectionCoord(blockPos.getZ()));
    }

    public static SectionPos of(ChunkPos chunkPos, int i) {
        return new SectionPos(chunkPos.x, i, chunkPos.z);
    }

    public static SectionPos of(Entity entity) {
        return new SectionPos(
            blockToSectionCoord(MathHelper.floor(entity.x)), blockToSectionCoord(MathHelper.floor(entity.y)), blockToSectionCoord(MathHelper.floor(entity.z))
        );
    }

    public static SectionPos fromLong(long l) {
        return new SectionPos(parseX(l), parseY(l), parseZ(l));
    }

    public static long offset(long l, Direction direction) {
        return offset(l, direction.getOffsetX(), direction.getOffsetY(), direction.getOffsetZ());
    }

    public static long offset(long l, int i, int j, int k) {
        return toLong(parseX(l) + i, parseY(l) + j, parseZ(l) + k);
    }

    public static int blockToSectionCoord(int i) {
        return i >> 4;
    }

    public static int blockToLocalCoord(int i) {
        return i & 15;
    }

    public static short blockToLocalPos(BlockPos blockPos) {
        int i = blockToLocalCoord(blockPos.getX());
        int j = blockToLocalCoord(blockPos.getY());
        int k = blockToLocalCoord(blockPos.getZ());
        return (short)(i << 8 | k << 4 | j);
    }

    public static int sectionToBlockCoord(int i) {
        return i << 4;
    }

    public static int parseX(long l) {
        return (int)(l << 0 >> 42);
    }

    public static int parseY(long l) {
        return (int)(l << 44 >> 44);
    }

    public static int parseZ(long l) {
        return (int)(l << 22 >> 42);
    }

    public int x() {
        return this.getX();
    }

    public int y() {
        return this.getY();
    }

    public int z() {
        return this.getZ();
    }

    public int minBlockX() {
        return this.x() << 4;
    }

    public int minBlockY() {
        return this.y() << 4;
    }

    public int minBlockZ() {
        return this.z() << 4;
    }

    public int maxBlockX() {
        return (this.x() << 4) + 15;
    }

    public int maxBlockY() {
        return (this.y() << 4) + 15;
    }

    public int maxBlockZ() {
        return (this.z() << 4) + 15;
    }

    public static long blockToSectionPos(long l) {
        return toLong(blockToSectionCoord(BlockPos.parseX(l)), blockToSectionCoord(BlockPos.parseY(l)), blockToSectionCoord(BlockPos.parseZ(l)));
    }

    public static long m_9461445(long l) {
        return l & -1048576L;
    }

    public BlockPos origin() {
        return new BlockPos(sectionToBlockCoord(this.x()), sectionToBlockCoord(this.y()), sectionToBlockCoord(this.z()));
    }

    public BlockPos center() {
        int i = 8;
        return this.origin().add(8, 8, 8);
    }

    public ChunkPos toChunkPos() {
        return new ChunkPos(this.x(), this.z());
    }

    public static long toLong(int i, int j, int k) {
        long l = 0L;
        l |= (i & 4194303L) << 42;
        l |= (j & 1048575L) << 0;
        return l | (k & 4194303L) << 20;
    }

    public long toLong() {
        return toLong(this.x(), this.y(), this.z());
    }

    public Stream<BlockPos> m_7227022() {
        return BlockPos.m_7860863(this.minBlockX(), this.minBlockY(), this.minBlockZ(), this.maxBlockX(), this.maxBlockY(), this.maxBlockZ());
    }

    public static Stream<SectionPos> m_9629277(SectionPos sectionPos, int i) {
        int j = sectionPos.x();
        int k = sectionPos.y();
        int l = sectionPos.z();
        return m_2746200(j - i, k - i, l - i, j + i, k + i, l + i);
    }

    public static Stream<SectionPos> m_2746200(final int i, final int j, final int k, final int l, final int m, final int n) {
        return StreamSupport.stream(new AbstractSpliterator<SectionPos>((l - i + 1) * (m - j + 1) * (n - k + 1), 64) {
            final C_4589341 f_6584092 = new C_4589341(i, j, k, l, m, n);

            @Override
            public boolean tryAdvance(Consumer<? super SectionPos> consumer) {
                if (this.f_6584092.m_4681456()) {
                    consumer.accept(new SectionPos(this.f_6584092.m_0557017(), this.f_6584092.m_8887246(), this.f_6584092.m_9170752()));
                    return true;
                } else {
                    return false;
                }
            }
        }, false);
    }
}

