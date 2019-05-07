package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_32947589 extends C_49935367<MobEntity> {
    public C_32947589() {
        super(200);
    }

    @Override
    public Set<C_72847347<?>> m_70018758() {
        return ImmutableSet.of(C_72847347.NEAREST_BED);
    }

    protected void m_59310337(ServerWorld serverWorld, MobEntity mobEntity) {
        if (mobEntity.isBaby()) {
            mobEntity.m_14073201().m_08908582(C_72847347.NEAREST_BED, this.m_16213105(serverWorld, mobEntity));
        }
    }

    private Optional<BlockPos> m_16213105(ServerWorld serverWorld, MobEntity mobEntity) {
        C_94545702 c_94545702 = serverWorld.m_57890485();
        Predicate<BlockPos> predicate = blockPos -> {
            if (blockPos.equals(new BlockPos(mobEntity))) {
                return true;
            }

            Path path = mobEntity.getNavigation().findPath(blockPos);
            return path != null && path.m_29569285(blockPos);
        };
        return c_94545702.m_89886322(C_99937716.HOME.m_07288650(), predicate, new BlockPos(mobEntity), 16, C_94545702.C_69834923.ANY);
    }
}

