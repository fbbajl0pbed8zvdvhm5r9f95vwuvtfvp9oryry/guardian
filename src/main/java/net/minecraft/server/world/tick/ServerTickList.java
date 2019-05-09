package net.minecraft.server.world.tick;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ServerWorld;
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
    private final Function<Identifier, T> f_7909923;
    private final Set<ScheduledTick<T>> ticks = Sets.newHashSet();
    private final Set<ScheduledTick<T>> f_0943253 = Sets.newTreeSet();
    private final List<ScheduledTick<T>> f_1699078 = Lists.newArrayList();
    private final List<ScheduledTick<T>> f_5073598 = Lists.newArrayList();
    private final ServerWorld world;
    private final List<ScheduledTick<T>> ticksThisTick = Lists.newArrayList();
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
        this.f_7909923 = function2;
        this.world = serverWorld;
        this.ticker = consumer;
    }

    public void tick() {
        this.m_9382790();
        int i = this.f_0943253.size();
        if (i != this.ticks.size()) {
            throw new IllegalStateException("TickNextTick list out of synch");
        }

        if (i > 65536) {
            i = 65536;
        }

        this.world.m_6826177().push("selecting");

        for (ScheduledTick<T> scheduledTick : this.f_0943253) {
            if (i < 0 || scheduledTick.time > this.world.getTime()) {
                break;
            }

            if (this.world.getChunkSource().m_1740465(scheduledTick.pos)) {
                this.ticksThisTick.add(scheduledTick);
                i--;
            }
        }

        this.world.m_6826177().swap("ticking");
        Iterator<ScheduledTick<T>> iterator = this.ticksThisTick.iterator();

        while (iterator.hasNext()) {
            ScheduledTick<T> scheduledTick2 = iterator.next();
            if (this.world.getChunkSource().m_1740465(scheduledTick2.pos)) {
                iterator.remove();
                this.f_5073598.add(scheduledTick2);

                try {
                    this.ticker.accept(scheduledTick2);
                } catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.of(throwable, "Exception while ticking");
                    CrashReportCategory crashReportCategory = crashReport.addCategory("Block being ticked");
                    CrashReportCategory.addBlockDetails(crashReportCategory, scheduledTick2.pos, null);
                    throw new CrashException(crashReport);
                }
            }
        }

        this.world.m_6826177().swap("cleaning");
        this.f_0943253.removeAll(this.f_5073598);
        this.ticks.removeAll(this.f_5073598);
        this.ticksThisTick.clear();
        this.f_5073598.clear();
        this.world.m_6826177().pop();
    }

    @Override
    public boolean willTickThisTick(BlockPos blockPos, T object) {
        return this.ticksThisTick.contains(new ScheduledTick(blockPos, object));
    }

    @Override
    public void m_7679394(Stream<ScheduledTick<T>> stream) {
        stream.forEach(this::m_1172583);
    }

    public List<ScheduledTick<T>> getScheduledTicks(boolean bl, ChunkPos chunkPos) {
        int i = (chunkPos.x << 4) - 2;
        int j = i + 16 + 2;
        int k = (chunkPos.z << 4) - 2;
        int l = k + 16 + 2;
        return this.getScheduledTicks(new StructureBox(i, 0, k, j, 256, l), bl);
    }

    public List<ScheduledTick<T>> getScheduledTicks(StructureBox structureBox, boolean bl) {
        this.m_9382790();
        List<ScheduledTick<T>> list = null;
        Iterator<ScheduledTick<T>> iterator = this.f_0943253.iterator();

        while (iterator.hasNext()) {
            ScheduledTick<T> scheduledTick = iterator.next();
            BlockPos blockPos = scheduledTick.pos;
            if (blockPos.getX() >= structureBox.minX
                && blockPos.getX() < structureBox.maxX
                && blockPos.getZ() >= structureBox.minZ
                && blockPos.getZ() < structureBox.maxZ) {
                if (bl) {
                    this.ticks.remove(scheduledTick);
                    iterator.remove();
                }

                if (list == null) {
                    list = Lists.newArrayList();
                }

                list.add(scheduledTick);
            }
        }

        return list == null ? Collections.emptyList() : list;
    }

    public void copy(StructureBox structureBox, BlockPos blockPos) {
        for (ScheduledTick<T> scheduledTick : this.getScheduledTicks(structureBox, false)) {
            if (structureBox.contains(scheduledTick.pos)) {
                BlockPos blockPos2 = scheduledTick.pos.add(blockPos);
                this.scheduleTick(blockPos2, scheduledTick.getType(), (int)(scheduledTick.time - this.world.getData().getTime()), scheduledTick.priority);
            }
        }
    }

    public NbtList toNbt(ChunkPos chunkPos) {
        List<ScheduledTick<T>> list = this.getScheduledTicks(false, chunkPos);
        return m_9976465(this.typeToKey, list, this.world.getTime());
    }

    public static <T> NbtList m_9976465(Function<T, Identifier> function, Iterable<ScheduledTick<T>> iterable, long l) {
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
            this.m_1172583(new ScheduledTick<>(blockPos, object, i + this.world.getTime(), tickPriority));
        }
    }

    private void m_1172583(ScheduledTick<T> scheduledTick) {
        this.f_1699078.add(scheduledTick);
    }

    private void m_9382790() {
        this.f_1699078.forEach(scheduledTick -> {
            if (!this.ticks.contains(scheduledTick)) {
                this.ticks.add((ScheduledTick<T>)scheduledTick);
                this.f_0943253.add((ScheduledTick<T>)scheduledTick);
            }
        });
        this.f_1699078.clear();
    }
}

