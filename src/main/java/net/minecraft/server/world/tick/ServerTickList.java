package net.minecraft.server.world.tick;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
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
    protected final Function<T, Identifier> typeToKey;
    protected final Function<Identifier, T> keyToType;
    protected final Set<ScheduledTick<T>> ticks = Sets.newHashSet();
    protected final TreeSet<ScheduledTick<T>> ticksInOrder = new TreeSet<>();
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
        this.keyToType = function2;
        this.world = serverWorld;
        this.ticker = consumer;
    }

    public void tick() {
        int i = this.ticksInOrder.size();
        if (i != this.ticks.size()) {
            throw new IllegalStateException("TickNextTick list out of synch");
        }

        if (i > 65536) {
            i = 65536;
        }

        this.world.m_29372137().push("cleaning");

        for (int j = 0; j < i; j++) {
            ScheduledTick<T> scheduledTick = this.ticksInOrder.first();
            if (scheduledTick.time > this.world.getTime()) {
                break;
            }

            this.ticksInOrder.remove(scheduledTick);
            this.ticks.remove(scheduledTick);
            this.ticksThisTick.add(scheduledTick);
        }

        this.world.m_29372137().pop();
        this.world.m_29372137().push("ticking");
        Iterator<ScheduledTick<T>> iterator = this.ticksThisTick.iterator();

        while (iterator.hasNext()) {
            ScheduledTick<T> scheduledTick2 = iterator.next();
            iterator.remove();
            if (this.world.isChunkLoaded(scheduledTick2.pos)) {
                try {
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
        this.ticksThisTick.clear();
    }

    @Override
    public boolean willTickThisTick(BlockPos blockPos, T object) {
        return this.ticksThisTick.contains(new ScheduledTick(blockPos, object));
    }

    @Override
    public void m_27960277(Stream<ScheduledTick<T>> stream) {
        stream.forEach(this::m_34229890);
    }

    public List<ScheduledTick<T>> getScheduledTicks(boolean bl, ChunkPos chunkPos) {
        int i = (chunkPos.x << 4) - 2;
        int j = i + 16 + 2;
        int k = (chunkPos.z << 4) - 2;
        int l = k + 16 + 2;
        return this.getScheduledTicks(new StructureBox(i, 0, k, j, 256, l), bl);
    }

    public List<ScheduledTick<T>> getScheduledTicks(StructureBox structureBox, boolean bl) {
        List<ScheduledTick<T>> list = null;

        for (int i = 0; i < 2; i++) {
            Iterator<ScheduledTick<T>> iterator;
            if (i == 0) {
                iterator = this.ticksInOrder.iterator();
            } else {
                iterator = this.ticksThisTick.iterator();
            }

            while (iterator.hasNext()) {
                ScheduledTick<T> scheduledTick = iterator.next();
                BlockPos blockPos = scheduledTick.pos;
                if (blockPos.getX() >= structureBox.minX
                    && blockPos.getX() < structureBox.maxX
                    && blockPos.getZ() >= structureBox.minZ
                    && blockPos.getZ() < structureBox.maxZ) {
                    if (bl) {
                        if (i == 0) {
                            this.ticks.remove(scheduledTick);
                        }

                        iterator.remove();
                    }

                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(scheduledTick);
                }
            }
        }

        return list == null ? Collections.emptyList() : list;
    }

    public void copy(StructureBox structureBox, BlockPos blockPos) {
        for (ScheduledTick<T> scheduledTick : this.getScheduledTicks(structureBox, false)) {
            if (structureBox.contains(scheduledTick.pos)) {
                BlockPos blockPos2 = scheduledTick.pos.add(blockPos);
                this.loadTick(blockPos2, scheduledTick.getType(), (int)(scheduledTick.time - this.world.getData().getTime()), scheduledTick.priority);
            }
        }
    }

    public NbtList toNbt(ChunkPos chunkPos) {
        List<ScheduledTick<T>> list = this.getScheduledTicks(false, chunkPos);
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

    public void readNbt(NbtList nbtList) {
        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound = nbtList.getCompound(i);
            T object = this.keyToType.apply(new Identifier(nbtCompound.getString("i")));
            if (object != null) {
                this.loadTick(
                    new BlockPos(nbtCompound.getInt("x"), nbtCompound.getInt("y"), nbtCompound.getInt("z")),
                    object,
                    nbtCompound.getInt("t"),
                    TickPriority.byId(nbtCompound.getInt("p"))
                );
            }
        }
    }

    @Override
    public boolean hasScheduledTick(BlockPos blockPos, T object) {
        return this.ticks.contains(new ScheduledTick(blockPos, object));
    }

    @Override
    public void scheduleTick(BlockPos blockPos, T object, int i, TickPriority tickPriority) {
        if (!this.filter.test(object)) {
            this.addTick(blockPos, object, i, tickPriority);
        }
    }

    protected void loadTick(BlockPos blockPos, T object, int i, TickPriority tickPriority) {
        if (!this.filter.test(object)) {
            this.addTick(blockPos, object, i, tickPriority);
        }
    }

    private void addTick(BlockPos blockPos, T object, int i, TickPriority tickPriority) {
        ScheduledTick<T> scheduledTick = new ScheduledTick<>(blockPos, object, i + this.world.getTime(), tickPriority);
        this.m_34229890(scheduledTick);
    }

    private void m_34229890(ScheduledTick<T> scheduledTick) {
        if (!this.ticks.contains(scheduledTick)) {
            this.ticks.add(scheduledTick);
            this.ticksInOrder.add(scheduledTick);
        }
    }
}

