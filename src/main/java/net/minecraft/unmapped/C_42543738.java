package net.minecraft.unmapped;

import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.tick.ScheduledTick;
import net.minecraft.server.world.tick.ServerTickList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.tick.TickList;
import net.minecraft.world.tick.TickPriority;

public class C_42543738<T> implements TickList<T> {
    private final Set<ScheduledTick<T>> f_95753622;
    private final Function<T, Identifier> f_46980619;

    public C_42543738(Function<T, Identifier> function, List<ScheduledTick<T>> list) {
        this(function, Sets.newHashSet(list));
    }

    private C_42543738(Function<T, Identifier> function, Set<ScheduledTick<T>> set) {
        this.f_95753622 = set;
        this.f_46980619 = function;
    }

    @Override
    public boolean hasScheduledTick(BlockPos blockPos, T object) {
        return false;
    }

    @Override
    public void scheduleTick(BlockPos blockPos, T object, int i, TickPriority tickPriority) {
        this.f_95753622.add(new ScheduledTick<>(blockPos, object, i, tickPriority));
    }

    @Override
    public boolean willTickThisTick(BlockPos blockPos, T object) {
        return false;
    }

    @Override
    public void m_27960277(Stream<ScheduledTick<T>> stream) {
        stream.forEach(this.f_95753622::add);
    }

    public Stream<ScheduledTick<T>> m_19005249() {
        return this.f_95753622.stream();
    }

    public NbtList m_42606284(long l) {
        return ServerTickList.m_72900200(this.f_46980619, this.f_95753622, l);
    }

    public static <T> C_42543738<T> m_87829991(NbtList nbtList, Function<T, Identifier> function, Function<Identifier, T> function2) {
        Set<ScheduledTick<T>> set = Sets.newHashSet();

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound = nbtList.getCompound(i);
            T object = function2.apply(new Identifier(nbtCompound.getString("i")));
            if (object != null) {
                set.add(
                    new ScheduledTick<>(
                        new BlockPos(nbtCompound.getInt("x"), nbtCompound.getInt("y"), nbtCompound.getInt("z")),
                        object,
                        nbtCompound.getInt("t"),
                        TickPriority.byId(nbtCompound.getInt("p"))
                    )
                );
            }
        }

        return new C_42543738<>(function, set);
    }
}

