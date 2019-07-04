package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_32947589 extends C_49935367<MobEntity> {
    private final Long2LongMap f_00626462 = new Long2LongOpenHashMap();
    private int f_92793573;
    private long f_20972280;

    public C_32947589() {
        super(20);
    }

    @Override
    public Set<C_72847347<?>> m_70018758() {
        return ImmutableSet.of(C_72847347.NEAREST_BED);
    }

    protected void m_15739531(ServerWorld serverWorld, MobEntity mobEntity) {
        if (mobEntity.isBaby()) {
            this.f_92793573 = 0;
            this.f_20972280 = serverWorld.getTime() + serverWorld.getRandom().nextInt(20);
            C_94545702 c_94545702 = serverWorld.m_57890485();
            Predicate<BlockPos> predicate = blockPosx -> {
                long l = blockPosx.toLong();
                if (this.f_00626462.containsKey(l)) {
                    return false;
                }

                if (++this.f_92793573 >= 5) {
                    return false;
                }

                this.f_00626462.put(l, this.f_20972280 + 40L);
                return true;
            };
            Stream<BlockPos> stream = c_94545702.m_72759777(C_99937716.HOME.m_07288650(), predicate, new BlockPos(mobEntity), 48, C_94545702.C_69834923.ANY);
            Path path = mobEntity.getNavigation().m_23001857(stream, C_99937716.HOME.m_57448681());
            if (path != null && path.m_69206874()) {
                BlockPos blockPos = path.getDebugTarget();
                Optional<C_99937716> optional = c_94545702.m_45447779(blockPos);
                if (optional.isPresent()) {
                    mobEntity.m_14073201().m_67864849(C_72847347.NEAREST_BED, blockPos);
                }
            } else if (this.f_92793573 < 5) {
                this.f_00626462.long2LongEntrySet().removeIf(entry -> entry.getLongValue() < this.f_20972280);
            }
        }
    }
}

