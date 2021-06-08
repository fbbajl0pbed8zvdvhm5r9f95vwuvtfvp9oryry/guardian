package net.minecraft.world.level;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;

public class ChunkTickList<T> implements TickList<T> {
    private final List<ChunkTickList.ScheduledTick<T>> ticks;
    private final Function<T, ResourceLocation> toId;

    public ChunkTickList(Function<T, ResourceLocation> toId, List<TickNextTickData<T>> ticks, long gameTime) {
        this(
            toId,
            ticks.stream()
                .map(
                    tickNextTickData -> new ChunkTickList.ScheduledTick(
                        tickNextTickData.getType(), tickNextTickData.pos, (int)(tickNextTickData.triggerTick - gameTime), tickNextTickData.priority
                    )
                )
                .collect(Collectors.toList())
        );
    }

    private ChunkTickList(Function<T, ResourceLocation> toId, List<ChunkTickList.ScheduledTick<T>> ticks) {
        this.ticks = ticks;
        this.toId = toId;
    }

    @Override
    public boolean hasScheduledTick(BlockPos pos, T item) {
        return false;
    }

    @Override
    public void scheduleTick(BlockPos pos, T item, int scheduledTime, TickPriority priority) {
        this.ticks.add(new ChunkTickList.ScheduledTick<>(item, pos, scheduledTime, priority));
    }

    /**
     * Checks if this position/item is scheduled to be updated this tick
     */
    @Override
    public boolean willTickThisTick(BlockPos pos, T obj) {
        return false;
    }

    public ListTag save() {
        ListTag listTag = new ListTag();

        for (ChunkTickList.ScheduledTick<T> scheduledTick : this.ticks) {
            CompoundTag compoundTag = new CompoundTag();
            compoundTag.putString("i", this.toId.apply(scheduledTick.type).toString());
            compoundTag.putInt("x", scheduledTick.pos.getX());
            compoundTag.putInt("y", scheduledTick.pos.getY());
            compoundTag.putInt("z", scheduledTick.pos.getZ());
            compoundTag.putInt("t", scheduledTick.delay);
            compoundTag.putInt("p", scheduledTick.priority.getValue());
            listTag.add(compoundTag);
        }

        return listTag;
    }

    public static <T> ChunkTickList<T> create(ListTag list, Function<T, ResourceLocation> function, Function<ResourceLocation, T> function2) {
        List<ChunkTickList.ScheduledTick<T>> list2 = Lists.newArrayList();

        for (int i = 0; i < list.size(); i++) {
            CompoundTag compoundTag = list.getCompound(i);
            T object = function2.apply(new ResourceLocation(compoundTag.getString("i")));
            if (object != null) {
                BlockPos blockPos = new BlockPos(compoundTag.getInt("x"), compoundTag.getInt("y"), compoundTag.getInt("z"));
                list2.add(new ChunkTickList.ScheduledTick<>(object, blockPos, compoundTag.getInt("t"), TickPriority.byValue(compoundTag.getInt("p"))));
            }
        }

        return new ChunkTickList<>(function, list2);
    }

    public void copyOut(TickList<T> tickList) {
        this.ticks.forEach(scheduledTick -> tickList.scheduleTick(scheduledTick.pos, scheduledTick.type, scheduledTick.delay, scheduledTick.priority));
    }

    @Override
    public int size() {
        return this.ticks.size();
    }

    static class ScheduledTick<T> {
        final T type;
        public final BlockPos pos;
        public final int delay;
        public final TickPriority priority;

        ScheduledTick(T type, BlockPos pos, int delay, TickPriority priority) {
            this.type = type;
            this.pos = pos;
            this.delay = delay;
            this.priority = priority;
        }

        @Override
        public String toString() {
            return this.type + ": " + this.pos + ", " + this.delay + ", " + this.priority;
        }
    }
}

