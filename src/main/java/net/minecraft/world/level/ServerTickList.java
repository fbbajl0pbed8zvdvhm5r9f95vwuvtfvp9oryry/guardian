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
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class ServerTickList<T> implements TickList<T> {
    protected final Predicate<T> ignore;
    private final Function<T, ResourceLocation> toId;
    private final Function<ResourceLocation, T> fromId;
    private final Set<TickNextTickData<T>> tickNextTickSet = Sets.newHashSet();
    private final TreeSet<TickNextTickData<T>> tickNextTickList = Sets.newTreeSet(TickNextTickData.createTimeComparator());
    private final ServerLevel level;
    private final Queue<TickNextTickData<T>> currentlyTicking = Queues.newArrayDeque();
    private final List<TickNextTickData<T>> alreadyTicked = Lists.newArrayList();
    private final Consumer<TickNextTickData<T>> ticker;

    public ServerTickList(ServerLevel serverLevel, Predicate<T> predicate, Function<T, ResourceLocation> function, Function<ResourceLocation, T> function2, Consumer<TickNextTickData<T>> consumer) {
        this.ignore = predicate;
        this.toId = function;
        this.fromId = function2;
        this.level = serverLevel;
        this.ticker = consumer;
    }

    public void tick() {
        int i = this.tickNextTickList.size();
        if (i != this.tickNextTickSet.size()) {
            throw new IllegalStateException("TickNextTick list out of synch");
        } else {
            if (i > 65536) {
                i = 65536;
            }

            ServerChunkCache serverChunkCache = this.level.getChunkSource();
            Iterator<TickNextTickData<T>> iterator = this.tickNextTickList.iterator();
            this.level.getProfiler().push("cleaning");

            TickNextTickData tickNextTickData2;
            while(i > 0 && iterator.hasNext()) {
                tickNextTickData2 = (TickNextTickData)iterator.next();
                if (tickNextTickData2.delay > this.level.getGameTime()) {
                    break;
                }

                if (serverChunkCache.isTickingChunk(tickNextTickData2.pos)) {
                    iterator.remove();
                    this.tickNextTickSet.remove(tickNextTickData2);
                    this.currentlyTicking.add(tickNextTickData2);
                    --i;
                }
            }

            this.level.getProfiler().popPush("ticking");

            while((tickNextTickData2 = (TickNextTickData)this.currentlyTicking.poll()) != null) {
                if (serverChunkCache.isTickingChunk(tickNextTickData2.pos)) {
                    try {
                        this.alreadyTicked.add(tickNextTickData2);
                        this.ticker.accept(tickNextTickData2);
                    } catch (Throwable var8) {
                        CrashReport crashReport = CrashReport.forThrowable(var8, "Exception while ticking");
                        CrashReportCategory crashReportCategory = crashReport.addCategory("Block being ticked");
                        CrashReportCategory.populateBlockDetails(crashReportCategory, tickNextTickData2.pos, (BlockState)null);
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
    }

    public boolean willTickThisTick(BlockPos blockPos, T object) {
        return this.currentlyTicking.contains(new TickNextTickData(blockPos, object));
    }

    public void addAll(Stream<TickNextTickData<T>> stream) {
        stream.forEach(this::addTickData);
    }

    public List<TickNextTickData<T>> fetchTicksInChunk(ChunkPos chunkPos, boolean bl, boolean bl2) {
        int i = (chunkPos.x << 4) - 2;
        int j = i + 16 + 2;
        int k = (chunkPos.z << 4) - 2;
        int l = k + 16 + 2;
        return this.fetchTicksInArea(new BoundingBox(i, 0, k, j, 256, l), bl, bl2);
    }

    public List<TickNextTickData<T>> fetchTicksInArea(BoundingBox boundingBox, boolean bl, boolean bl2) {
        List<TickNextTickData<T>> list = this.fetchTicksInArea((List)null, this.tickNextTickList, boundingBox, bl);
        if (bl && list != null) {
            this.tickNextTickSet.removeAll(list);
        }

        list = this.fetchTicksInArea(list, this.currentlyTicking, boundingBox, bl);
        if (!bl2) {
            list = this.fetchTicksInArea(list, this.alreadyTicked, boundingBox, bl);
        }

        return list == null ? Collections.emptyList() : list;
    }

    @Nullable
    private List<TickNextTickData<T>> fetchTicksInArea(@Nullable List<TickNextTickData<T>> list, Collection<TickNextTickData<T>> collection, BoundingBox boundingBox, boolean bl) {
        Iterator<TickNextTickData<T>> iterator = collection.iterator();

        while(iterator.hasNext()) {
            TickNextTickData<T> tickNextTickData = (TickNextTickData)iterator.next();
            BlockPos blockPos = tickNextTickData.pos;
            if (blockPos.getX() >= boundingBox.x0 && blockPos.getX() < boundingBox.x1 && blockPos.getZ() >= boundingBox.z0 && blockPos.getZ() < boundingBox.z1) {
                if (bl) {
                    iterator.remove();
                }

                if (list == null) {
                    list = Lists.newArrayList();
                }

                ((List)list).add(tickNextTickData);
            }
        }

        return (List)list;
    }

    public void copy(BoundingBox boundingBox, BlockPos blockPos) {
        List<TickNextTickData<T>> list = this.fetchTicksInArea(boundingBox, false, false);
        Iterator var4 = list.iterator();

        while(var4.hasNext()) {
            TickNextTickData<T> tickNextTickData = (TickNextTickData)var4.next();
            if (boundingBox.isInside(tickNextTickData.pos)) {
                BlockPos blockPos2 = tickNextTickData.pos.offset(blockPos);
                T object = tickNextTickData.getType();
                this.addTickData(new TickNextTickData(blockPos2, object, tickNextTickData.delay, tickNextTickData.priority));
            }
        }

    }

    public ListTag save(ChunkPos chunkPos) {
        List<TickNextTickData<T>> list = this.fetchTicksInChunk(chunkPos, false, true);
        return saveTickList(this.toId, list, this.level.getGameTime());
    }

    public static <T> ListTag saveTickList(Function<T, ResourceLocation> function, Iterable<TickNextTickData<T>> iterable, long l) {
        ListTag listTag = new ListTag();
        Iterator var5 = iterable.iterator();

        while(var5.hasNext()) {
            TickNextTickData<T> tickNextTickData = (TickNextTickData)var5.next();
            CompoundTag compoundTag = new CompoundTag();
            compoundTag.putString("i", ((ResourceLocation)function.apply(tickNextTickData.getType())).toString());
            compoundTag.putInt("x", tickNextTickData.pos.getX());
            compoundTag.putInt("y", tickNextTickData.pos.getY());
            compoundTag.putInt("z", tickNextTickData.pos.getZ());
            compoundTag.putInt("t", (int)(tickNextTickData.delay - l));
            compoundTag.putInt("p", tickNextTickData.priority.getValue());
            listTag.add(compoundTag);
        }

        return listTag;
    }

    public boolean hasScheduledTick(BlockPos blockPos, T object) {
        return this.tickNextTickSet.contains(new TickNextTickData(blockPos, object));
    }

    public void scheduleTick(BlockPos blockPos, T object, int i, TickPriority tickPriority) {
        if (!this.ignore.test(object)) {
            this.addTickData(new TickNextTickData(blockPos, object, (long)i + this.level.getGameTime(), tickPriority));
        }

    }

    private void addTickData(TickNextTickData<T> tickNextTickData) {
        if (!this.tickNextTickSet.contains(tickNextTickData)) {
            this.tickNextTickSet.add(tickNextTickData);
            this.tickNextTickList.add(tickNextTickData);
        }

    }

    public int size() {
        return this.tickNextTickSet.size();
    }
}

