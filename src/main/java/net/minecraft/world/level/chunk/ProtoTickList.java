package net.minecraft.world.level.chunk;

import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.TickList;
import net.minecraft.world.level.TickPriority;
import net.minecraft.world.level.chunk.storage.ChunkSerializer;

public class ProtoTickList<T> implements TickList<T> {
    protected final Predicate<T> ignore;
    private final ChunkPos chunkPos;
    private final ShortList[] toBeTicked;
    private LevelHeightAccessor levelHeightAccessor;

    public ProtoTickList(Predicate<T> filter, ChunkPos pos, LevelHeightAccessor level) {
        this(filter, pos, new ListTag(), level);
    }

    public ProtoTickList(Predicate<T> filter, ChunkPos pos, ListTag tag, LevelHeightAccessor level) {
        this.ignore = filter;
        this.chunkPos = pos;
        this.levelHeightAccessor = level;
        this.toBeTicked = new ShortList[level.getSectionsCount()];

        for (int i = 0; i < tag.size(); i++) {
            ListTag listTag = tag.getList(i);

            for (int j = 0; j < listTag.size(); j++) {
                ChunkAccess.getOrCreateOffsetList(this.toBeTicked, i).add(listTag.getShort(j));
            }
        }
    }

    public ListTag save() {
        return ChunkSerializer.packOffsets(this.toBeTicked);
    }

    public void copyOut(TickList<T> tickList, Function<BlockPos, T> func) {
        for (int i = 0; i < this.toBeTicked.length; i++) {
            if (this.toBeTicked[i] != null) {
                for (Short short_ : this.toBeTicked[i]) {
                    BlockPos blockPos = ProtoChunk.unpackOffsetCoordinates(short_, this.levelHeightAccessor.getSectionYFromSectionIndex(i), this.chunkPos);
                    tickList.scheduleTick(blockPos, func.apply(blockPos), 0);
                }

                this.toBeTicked[i].clear();
            }
        }
    }

    @Override
    public boolean hasScheduledTick(BlockPos pos, T item) {
        return false;
    }

    @Override
    public void scheduleTick(BlockPos pos, T item, int scheduledTime, TickPriority priority) {
        int i = this.levelHeightAccessor.getSectionIndex(pos.getY());
        if (i >= 0 && i < this.levelHeightAccessor.getSectionsCount()) {
            ChunkAccess.getOrCreateOffsetList(this.toBeTicked, i).add(ProtoChunk.packOffsetCoordinates(pos));
        }
    }

    /**
     * Checks if this position/item is scheduled to be updated this tick
     */
    @Override
    public boolean willTickThisTick(BlockPos pos, T obj) {
        return false;
    }

    @Override
    public int size() {
        return Stream.of(this.toBeTicked).filter(Objects::nonNull).mapToInt(List::size).sum();
    }
}

