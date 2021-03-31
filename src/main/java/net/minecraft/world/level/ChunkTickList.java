package net.minecraft.world.level;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;

public class ChunkTickList<T> implements TickList<T> {
    private final List<ScheduledTick<T>> ticks;
    private final Function<T, ResourceLocation> toId;

    public ChunkTickList(Function<T, ResourceLocation> function, List<TickNextTickData<T>> list, long l) {
        this(function, (List)list.stream().map((tickNextTickData) -> {
            return new ScheduledTick(tickNextTickData.getType(), tickNextTickData.pos, (int)(tickNextTickData.triggerTick - l), tickNextTickData.priority);
        }).collect(Collectors.toList()));
    }

    private ChunkTickList(Function<T, ResourceLocation> function, List<ScheduledTick<T>> list) {
        this.ticks = list;
        this.toId = function;
    }

    public boolean hasScheduledTick(BlockPos blockPos, T object) {
        return false;
    }

    public void scheduleTick(BlockPos blockPos, T object, int i, TickPriority tickPriority) {
        this.ticks.add(new ScheduledTick(object, blockPos, i, tickPriority));
    }

    public boolean willTickThisTick(BlockPos blockPos, T object) {
        return false;
    }

    public ListTag save() {
        ListTag listTag = new ListTag();
        Iterator var2 = this.ticks.iterator();

        while(var2.hasNext()) {
            ScheduledTick<T> scheduledTick = (ScheduledTick)var2.next();
            CompoundTag compoundTag = new CompoundTag();
            compoundTag.putString("i", ((ResourceLocation)this.toId.apply(scheduledTick.type)).toString());
            compoundTag.putInt("x", scheduledTick.pos.getX());
            compoundTag.putInt("y", scheduledTick.pos.getY());
            compoundTag.putInt("z", scheduledTick.pos.getZ());
            compoundTag.putInt("t", scheduledTick.delay);
            compoundTag.putInt("p", scheduledTick.priority.getValue());
            listTag.add(compoundTag);
        }

        return listTag;
    }

    public static <T> ChunkTickList<T> create(ListTag listTag, Function<T, ResourceLocation> function, Function<ResourceLocation, T> function2) {
        List<ScheduledTick<T>> list = Lists.newArrayList();

        for(int i = 0; i < listTag.size(); ++i) {
            CompoundTag compoundTag = listTag.getCompound(i);
            T object = function2.apply(new ResourceLocation(compoundTag.getString("i")));
            if (object != null) {
                BlockPos blockPos = new BlockPos(compoundTag.getInt("x"), compoundTag.getInt("y"), compoundTag.getInt("z"));
                list.add(new ScheduledTick(object, blockPos, compoundTag.getInt("t"), TickPriority.byValue(compoundTag.getInt("p"))));
            }
        }

        return new ChunkTickList(function, list);
    }

    public void copyOut(TickList<T> tickList) {
        this.ticks.forEach((scheduledTick) -> {
            tickList.scheduleTick(scheduledTick.pos, scheduledTick.type, scheduledTick.delay, scheduledTick.priority);
        });
    }

    public int size() {
        return this.ticks.size();
    }

    static class ScheduledTick<T> {
        private final T type;
        public final BlockPos pos;
        public final int delay;
        public final TickPriority priority;

        private ScheduledTick(T object, BlockPos blockPos, int i, TickPriority tickPriority) {
            this.type = object;
            this.pos = blockPos;
            this.delay = i;
            this.priority = tickPriority;
        }

        public String toString() {
            return this.type + ": " + this.pos + ", " + this.delay + ", " + this.priority;
        }
    }
}

