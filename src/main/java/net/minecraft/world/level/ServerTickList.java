package net.minecraft.world.level;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class ServerTickList<T> implements TickList<T> {
    public static final int MAX_TICK_BLOCKS_PER_TICK = 65536;
    protected final Predicate<T> ignore;
    private final Function<T, ResourceLocation> toId;
    private final Set<TickNextTickData<T>> tickNextTickSet = Sets.newHashSet();
    private final Set<TickNextTickData<T>> tickNextTickList = Sets.newTreeSet(TickNextTickData.createTimeComparator());
    private final ServerLevel level;
    private final Queue<TickNextTickData<T>> currentlyTicking = Queues.newArrayDeque();
    /**
     * Entries from {@link #pendingTickListEntriesThisTick} that have already run this tick.
     */
    private final List<TickNextTickData<T>> alreadyTicked = Lists.newArrayList();
    private final Consumer<TickNextTickData<T>> ticker;

    public ServerTickList(ServerLevel level, Predicate<T> ignore, Function<T, ResourceLocation> toId, Consumer<TickNextTickData<T>> ticker) {
        this.ignore = ignore;
        this.toId = toId;
        this.level = level;
        this.ticker = ticker;
    }

    public void tick() {
        int i = this.tickNextTickList.size();
        if (i != this.tickNextTickSet.size()) {
            throw new IllegalStateException("TickNextTick list out of synch");
        }

        if (i > 65536) {
            i = 65536;
        }

        Iterator<TickNextTickData<T>> iterator = this.tickNextTickList.iterator();
        this.level.getProfiler().push("cleaning");

        while (i > 0 && iterator.hasNext()) {
            TickNextTickData<T> tickNextTickData = iterator.next();
            if (tickNextTickData.triggerTick > this.level.getGameTime()) {
                break;
            }

            if (this.level.isPositionTickingWithEntitiesLoaded(tickNextTickData.pos)) {
                iterator.remove();
                this.tickNextTickSet.remove(tickNextTickData);
                this.currentlyTicking.add(tickNextTickData);
                i--;
            }
        }

        this.level.getProfiler().popPush("ticking");

        TickNextTickData<T> tickNextTickData2;
        while ((tickNextTickData2 = this.currentlyTicking.poll()) != null) {
            if (this.level.isPositionTickingWithEntitiesLoaded(tickNextTickData2.pos)) {
                try {
                    this.alreadyTicked.add(tickNextTickData2);
                    this.ticker.accept(tickNextTickData2);
                } catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.forThrowable(throwable, "Exception while ticking");
                    CrashReportCategory crashReportCategory = crashReport.addCategory("Block being ticked");
                    CrashReportCategory.populateBlockDetails(crashReportCategory, this.level, tickNextTickData2.pos, null);
                    throw new ReportedException(crashReport);
                }
            } else {
                this.scheduleTick(tickNextTickData2.pos, tickNextTickData2.getType(), 0);
            }
        }

        this.level.getProfiler().pop();
        this.alreadyTicked.clear();
        this.currentlyTicking.clear();
    }

    /**
     * Checks if this position/item is scheduled to be updated this tick
     */
    @Override
    public boolean willTickThisTick(BlockPos pos, T obj) {
        return this.currentlyTicking.contains(new TickNextTickData(pos, obj));
    }

    public List<TickNextTickData<T>> fetchTicksInChunk(ChunkPos pos, boolean remove, boolean skipCompleted) {
        int i = pos.getMinBlockX() - 2;
        int j = i + 16 + 2;
        int k = pos.getMinBlockZ() - 2;
        int l = k + 16 + 2;
        return this.fetchTicksInArea(new BoundingBox(i, this.level.getMinBuildHeight(), k, j, this.level.getMaxBuildHeight(), l), remove, skipCompleted);
    }

    public List<TickNextTickData<T>> fetchTicksInArea(BoundingBox area, boolean remove, boolean skipCompleted) {
        List<TickNextTickData<T>> list = this.fetchTicksInArea(null, this.tickNextTickList, area, remove);
        if (remove && list != null) {
            this.tickNextTickSet.removeAll(list);
        }

        list = this.fetchTicksInArea(list, this.currentlyTicking, area, remove);
        if (!skipCompleted) {
            list = this.fetchTicksInArea(list, this.alreadyTicked, area, remove);
        }

        return list == null ? Collections.emptyList() : list;
    }

    @Nullable
    private List<TickNextTickData<T>> fetchTicksInArea(
        @Nullable List<TickNextTickData<T>> result, Collection<TickNextTickData<T>> entries, BoundingBox bb, boolean remove
    ) {
        Iterator<TickNextTickData<T>> iterator = entries.iterator();

        while (iterator.hasNext()) {
            TickNextTickData<T> tickNextTickData = iterator.next();
            BlockPos blockPos = tickNextTickData.pos;
            if (blockPos.getX() >= bb.minX() && blockPos.getX() < bb.maxX() && blockPos.getZ() >= bb.minZ() && blockPos.getZ() < bb.maxZ()) {
                if (remove) {
                    iterator.remove();
                }

                if (result == null) {
                    result = Lists.newArrayList();
                }

                result.add(tickNextTickData);
            }
        }

        return result;
    }

    public void copy(BoundingBox area, BlockPos offset) {
        for (TickNextTickData<T> tickNextTickData : this.fetchTicksInArea(area, false, false)) {
            if (area.isInside(tickNextTickData.pos)) {
                BlockPos blockPos = tickNextTickData.pos.offset(offset);
                T object = tickNextTickData.getType();
                this.addTickData(new TickNextTickData<>(blockPos, object, tickNextTickData.triggerTick, tickNextTickData.priority));
            }
        }
    }

    public ListTag save(ChunkPos pos) {
        List<TickNextTickData<T>> list = this.fetchTicksInChunk(pos, false, true);
        return saveTickList(this.toId, list, this.level.getGameTime());
    }

    private static <T> ListTag saveTickList(Function<T, ResourceLocation> targetNameFunction, Iterable<TickNextTickData<T>> tickEntries, long time) {
        ListTag listTag = new ListTag();

        for (TickNextTickData<T> tickNextTickData : tickEntries) {
            CompoundTag compoundTag = new CompoundTag();
            compoundTag.putString("i", targetNameFunction.apply(tickNextTickData.getType()).toString());
            compoundTag.putInt("x", tickNextTickData.pos.getX());
            compoundTag.putInt("y", tickNextTickData.pos.getY());
            compoundTag.putInt("z", tickNextTickData.pos.getZ());
            compoundTag.putInt("t", (int)(tickNextTickData.triggerTick - time));
            compoundTag.putInt("p", tickNextTickData.priority.getValue());
            listTag.add(compoundTag);
        }

        return listTag;
    }

    @Override
    public boolean hasScheduledTick(BlockPos pos, T item) {
        return this.tickNextTickSet.contains(new TickNextTickData(pos, item));
    }

    @Override
    public void scheduleTick(BlockPos pos, T item, int scheduledTime, TickPriority priority) {
        if (!this.ignore.test(item)) {
            this.addTickData(new TickNextTickData<>(pos, item, scheduledTime + this.level.getGameTime(), priority));
        }
    }

    private void addTickData(TickNextTickData<T> entry) {
        if (!this.tickNextTickSet.contains(entry)) {
            this.tickNextTickSet.add(entry);
            this.tickNextTickList.add(entry);
        }
    }

    @Override
    public int size() {
        return this.tickNextTickSet.size();
    }
}

