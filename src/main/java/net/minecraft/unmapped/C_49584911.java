package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class C_49584911 extends C_87953623<LivingEntity> {
    private final Predicate<C_99937716> f_91658975;
    private final C_72847347<C_64984079> f_35687219;
    private final boolean f_65694421;
    private long f_24523540;

    public C_49584911(C_99937716 c_99937716, C_72847347<C_64984079> c_72847347, boolean bl) {
        this.f_91658975 = c_99937716.m_07288650();
        this.f_35687219 = c_72847347;
        this.f_65694421 = bl;
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(this.f_35687219, C_10635490.VALUE_ABSENT));
    }

    @Override
    protected boolean m_97526978(ServerWorld serverWorld, LivingEntity livingEntity) {
        return this.f_65694421 && livingEntity.isBaby() ? false : serverWorld.getTime() - this.f_24523540 >= 40L;
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        this.f_24523540 = serverWorld.getTime();
        PathFinderMobEntity pathFinderMobEntity = (PathFinderMobEntity)livingEntity;
        C_94545702 c_94545702 = serverWorld.m_57890485();
        Predicate<BlockPos> predicate = blockPos -> {
            BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos);
            if (serverWorld.getBlockState(blockPos.down()).isAir()) {
                mutable.move(Direction.DOWN);
            }

            while (serverWorld.getBlockState(mutable).isAir() && mutable.getY() >= 0) {
                mutable.move(Direction.DOWN);
            }

            Path path = pathFinderMobEntity.getNavigation().findPath(mutable.immutable());
            return path != null && path.m_68184273();
        };
        c_94545702.m_07256638(this.f_91658975, predicate, new BlockPos(livingEntity), 48).ifPresent(blockPos -> {
            livingEntity.m_14073201().m_67864849(this.f_35687219, C_64984079.m_49106864(serverWorld.getDimension().getType(), blockPos));
            C_58640458.m_13188001(serverWorld, blockPos);
        });
    }
}

