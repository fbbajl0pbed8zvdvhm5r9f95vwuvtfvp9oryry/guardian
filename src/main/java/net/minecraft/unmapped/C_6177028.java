package net.minecraft.unmapped;

import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.tick.ScheduledTick;
import net.minecraft.server.world.tick.ServerTickList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.tick.TickList;
import net.minecraft.world.tick.TickPriority;

public class C_6177028<T> implements TickList<T> {
    protected final Set<ScheduledTick<T>> f_7513428 = Sets.newHashSet();
    private final Function<T, Identifier> f_3859832;

    public C_6177028(Function<T, Identifier> function, List<ScheduledTick<T>> list) {
        this.f_3859832 = function;
        this.f_7513428.addAll(list);
    }

    @Override
    public boolean hasScheduledTick(BlockPos blockPos, T object) {
        return false;
    }

    @Override
    public void scheduleTick(BlockPos blockPos, T object, int i, TickPriority tickPriority) {
        this.f_7513428.add(new ScheduledTick<>(blockPos, object, i, tickPriority));
    }

    @Override
    public boolean willTickThisTick(BlockPos blockPos, T object) {
        return false;
    }

    @Override
    public void m_7679394(Stream<ScheduledTick<T>> stream) {
        stream.forEach(this.f_7513428::add);
    }

    public Stream<ScheduledTick<T>> m_4044145() {
        return this.f_7513428.stream();
    }

    public NbtList m_4426694(long l) {
        return ServerTickList.m_9976465(this.f_3859832, this.f_7513428, l);
    }
}

