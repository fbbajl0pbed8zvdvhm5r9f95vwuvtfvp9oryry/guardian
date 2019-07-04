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

public class C_2538464 extends C_0209968<MobEntity> {
    private final Long2LongMap f_2519849 = new Long2LongOpenHashMap();
    private int f_5749623;
    private long f_3790644;

    public C_2538464() {
        super(20);
    }

    @Override
    public Set<C_9625670<?>> m_1475431() {
        return ImmutableSet.of(C_9625670.f_5681584);
    }

    protected void m_6918443(ServerWorld serverWorld, MobEntity mobEntity) {
        if (mobEntity.isBaby()) {
            this.f_5749623 = 0;
            this.f_3790644 = serverWorld.getTime() + serverWorld.getRandom().nextInt(20);
            C_6863048 c_6863048 = serverWorld.m_4612032();
            Predicate<BlockPos> predicate = blockPosx -> {
                long l = blockPosx.toLong();
                if (this.f_2519849.containsKey(l)) {
                    return false;
                }

                if (++this.f_5749623 >= 5) {
                    return false;
                }

                this.f_2519849.put(l, this.f_3790644 + 40L);
                return true;
            };
            Stream<BlockPos> stream = c_6863048.m_1559370(
                C_4402181.f_5473632.m_8988515(), predicate, new BlockPos(mobEntity), 48, C_6863048.C_8566788.f_1782613
            );
            Path path = mobEntity.getNavigation().m_9332062(stream, C_4402181.f_5473632.m_5936231());
            if (path != null && path.m_5354604()) {
                BlockPos blockPos = path.getDebugTarget();
                Optional<C_4402181> optional = c_6863048.m_3584198(blockPos);
                if (optional.isPresent()) {
                    mobEntity.m_2916169().m_4814735(C_9625670.f_5681584, blockPos);
                }
            } else if (this.f_5749623 < 5) {
                this.f_2519849.long2LongEntrySet().removeIf(entry -> entry.getLongValue() < this.f_3790644);
            }
        }
    }
}

