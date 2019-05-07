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

public class C_6177028<T> implements TickList<T> {
    private final Set<ScheduledTick<T>> f_7513428;
    private final Function<T, Identifier> f_3859832;

    public C_6177028(Function<T, Identifier> function, List<ScheduledTick<T>> list) {
        this(function, Sets.newHashSet(list));
    }

    private C_6177028(Function<T, Identifier> function, Set<ScheduledTick<T>> set) {
        this.f_7513428 = set;
        this.f_3859832 = function;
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

    public static <T> C_6177028<T> m_8688270(NbtList nbtList, Function<T, Identifier> function, Function<Identifier, T> function2) {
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

        return new C_6177028<>(function, set);
    }
}

