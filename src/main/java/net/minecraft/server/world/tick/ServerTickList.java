package net.minecraft.server.world.tick;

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
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.world.chunk.ServerChunkCache;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.tick.TickList;
import net.minecraft.world.tick.TickPriority;

public class ServerTickList<T> implements TickList<T> {
    protected final Predicate<T> filter;
    private final Function<T, Identifier> typeToKey;
    private final Function<Identifier, T> f_74178739;
    private final Set<ScheduledTick<T>> ticks = Sets.newHashSet();
    private final TreeSet<ScheduledTick<T>> f_51078044 = Sets.newTreeSet(ScheduledTick.m_63267474());
    private final ServerWorld world;
    private final Queue<ScheduledTick<T>> ticksThisTick = Queues.newArrayDeque();
    private final List<ScheduledTick<T>> f_50537175 = Lists.newArrayList();
    private final Consumer<ScheduledTick<T>> ticker;

    public ServerTickList(
        ServerWorld serverWorld,
        Predicate<T> predicate,
        Function<T, Identifier> function,
        Function<Identifier, T> function2,
        Consumer<ScheduledTick<T>> consumer
    ) {
        this.filter = predicate;
        this.typeToKey = function;
        this.f_74178739 = function2;
        this.world = serverWorld;
        this.ticker = consumer;
    }

    public void tick() {
        int i = this.f_51078044.size();
        if (i != this.ticks.size()) {
            throw new IllegalStateException("TickNextTick list out of synch");
        }

        if (i > 65536) {
            i = 65536;
        }

        ServerChunkCache serverChunkCache = this.world.getChunkSource();
        Iterator<ScheduledTick<T>> iterator = this.f_51078044.iterator();
        this.world.m_29372137().push("cleaning");

        while (i > 0 && iterator.hasNext()) {
            ScheduledTick<T> scheduledTick = iterator.next();
            if (scheduledTick.time > this.world.getTime()) {
                break;
            }

            if (serverChunkCache.m_08795432(scheduledTick.pos)) {
                iterator.remove();
                this.ticks.remove(scheduledTick);
                this.ticksThisTick.add(scheduledTick);
                i--;
            }
        }

        this.world.m_29372137().swap("ticking");

        ScheduledTick<T> scheduledTick2;
        while ((scheduledTick2 = this.ticksThisTick.poll()) != null) {
            if (serverChunkCache.m_08795432(scheduledTick2.pos)) {
                try {
                    this.f_50537175.add(scheduledTick2);
                    this.ticker.accept(scheduledTick2);
                } catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.of(throwable, "Exception while ticking");
                    CrashReportCategory crashReportCategory = crashReport.addCategory("Block being ticked");
                    CrashReportCategory.addBlockDetails(crashReportCategory, scheduledTick2.pos, null);
                    throw new CrashException(crashReport);
                }
            } else {
                this.scheduleTick(scheduledTick2.pos, scheduledTick2.getType(), 0);
            }
        }

        this.world.m_29372137().pop();
        this.f_50537175.clear();
        this.ticksThisTick.clear();
    }

    @Override
    public boolean willTickThisTick(BlockPos blockPos, T object) {
        return this.ticksThisTick.contains(new ScheduledTick(blockPos, object));
    }

    @Override
    public void m_27960277(Stream<ScheduledTick<T>> stream) {
        stream.forEach(this::m_94908456);
    }

    public List<ScheduledTick<T>> getScheduledTicks(ChunkPos chunkPos, boolean bl, boolean bl2) {
        int i = (chunkPos.x << 4) - 2;
        int j = i + 16 + 2;
        int k = (chunkPos.z << 4) - 2;
        int l = k + 16 + 2;
        return this.getScheduledTicks(new StructureBox(i, 0, k, j, 256, l), bl, bl2);
    }

    public List<ScheduledTick<T>> getScheduledTicks(StructureBox structureBox, boolean bl, boolean bl2) {
        List<ScheduledTick<T>> list = this.m_79664726(null, this.f_51078044, structureBox, bl);
        if (bl && list != null) {
            this.ticks.removeAll(list);
        }

        list = this.m_79664726(list, this.ticksThisTick, structureBox, bl);
        if (!bl2) {
            list = this.m_79664726(list, this.f_50537175, structureBox, bl);
        }

        return list == null ? Collections.emptyList() : list;
    }

    @Nullable
    private List<ScheduledTick<T>> m_79664726(
        @Nullable List<ScheduledTick<T>> list, Collection<ScheduledTick<T>> collection, StructureBox structureBox, boolean bl
    ) {
        Iterator<ScheduledTick<T>> iterator = collection.iterator();

        while (iterator.hasNext()) {
            ScheduledTick<T> scheduledTick = iterator.next();
            BlockPos blockPos = scheduledTick.pos;
            if (blockPos.getX() >= structureBox.minX
                && blockPos.getX() < structureBox.maxX
                && blockPos.getZ() >= structureBox.minZ
                && blockPos.getZ() < structureBox.maxZ) {
                if (bl) {
                    iterator.remove();
                }

                if (list == null) {
                    list = Lists.newArrayList();
                }

                list.add(scheduledTick);
            }
        }

        return list;
    }

    public void copy(StructureBox structureBox, BlockPos blockPos) {
        for (ScheduledTick<T> scheduledTick : this.getScheduledTicks(structureBox, false, false)) {
            if (structureBox.contains(scheduledTick.pos)) {
                BlockPos blockPos2 = scheduledTick.pos.add(blockPos);
                T object = scheduledTick.getType();
                this.m_94908456(new ScheduledTick<>(blockPos2, object, scheduledTick.time, scheduledTick.priority));
            }
        }
    }

    public NbtList toNbt(ChunkPos chunkPos) {
        List<ScheduledTick<T>> list = this.getScheduledTicks(chunkPos, false, true);
        return m_72900200(this.typeToKey, list, this.world.getTime());
    }

    public static <T> NbtList m_72900200(Function<T, Identifier> function, Iterable<ScheduledTick<T>> iterable, long l) {
        NbtList nbtList = new NbtList();

        for (ScheduledTick<T> scheduledTick : iterable) {
            NbtCompound nbtCompound = new NbtCompound();
            nbtCompound.putString("i", function.apply(scheduledTick.getType()).toString());
            nbtCompound.putInt("x", scheduledTick.pos.getX());
            nbtCompound.putInt("y", scheduledTick.pos.getY());
            nbtCompound.putInt("z", scheduledTick.pos.getZ());
            nbtCompound.putInt("t", (int)(scheduledTick.time - l));
            nbtCompound.putInt("p", scheduledTick.priority.getId());
            nbtList.add(nbtCompound);
        }

        return nbtList;
    }

    @Override
    public boolean hasScheduledTick(BlockPos blockPos, T object) {
        return this.ticks.contains(new ScheduledTick(blockPos, object));
    }

    @Override
    public void scheduleTick(BlockPos blockPos, T object, int i, TickPriority tickPriority) {
        if (!this.filter.test(object)) {
            this.m_94908456(new ScheduledTick<>(blockPos, object, i + this.world.getTime(), tickPriority));
        }
    }

    private void m_94908456(ScheduledTick<T> scheduledTick) {
        if (!this.ticks.contains(scheduledTick)) {
            this.ticks.add(scheduledTick);
            this.f_51078044.add(scheduledTick);
        }
    }

    public int m_12662460() {
        return this.ticks.size();
    }
}

