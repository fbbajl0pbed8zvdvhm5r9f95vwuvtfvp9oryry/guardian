package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_2538464 extends C_0209968<MobEntity> {
    public C_2538464() {
        super(200);
    }

    @Override
    public Set<C_9625670<?>> m_1475431() {
        return ImmutableSet.of(C_9625670.f_5681584);
    }

    protected void m_6918443(ServerWorld serverWorld, MobEntity mobEntity) {
        if (mobEntity.isBaby()) {
            mobEntity.m_2916169().m_5713492(C_9625670.f_5681584, this.m_2374292(serverWorld, mobEntity));
        }
    }

    private Optional<BlockPos> m_2374292(ServerWorld serverWorld, MobEntity mobEntity) {
        C_6863048 c_6863048 = serverWorld.m_4612032();
        Predicate<BlockPos> predicate = blockPos -> {
            if (blockPos.equals(new BlockPos(mobEntity))) {
                return true;
            }

            Path path = mobEntity.getNavigation().findPath(blockPos);
            return path != null && path.m_7154564(blockPos);
        };
        return c_6863048.m_1575682(C_4402181.f_5473632.m_8988515(), predicate, new BlockPos(mobEntity), 16, C_6863048.C_8566788.f_1782613);
    }
}

