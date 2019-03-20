package net.minecraft.util.math;

import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;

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

    public static long m_66878152(long l) {
        return l & -1048576L;
    }

    @Environment(EnvType.CLIENT)
    public BlockPos origin() {
        return new BlockPos(sectionToBlockCoord(this.x()), sectionToBlockCoord(this.y()), sectionToBlockCoord(this.z()));
    }

    @Environment(EnvType.CLIENT)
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

    public Stream<BlockPos> m_29713186() {
        return BlockPos.m_48143730(this.minBlockX(), this.minBlockY(), this.minBlockZ(), this.maxBlockX(), this.maxBlockY(), this.maxBlockZ());
    }
}

