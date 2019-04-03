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

public class C_5736583 extends C_2956943<LivingEntity> {
    private final Predicate<C_4402181> f_4362355;
    private final C_9625670<C_9000156> f_0274055;
    private final boolean f_0590011;
    private long f_4060855;

    public C_5736583(C_4402181 c_4402181, C_9625670<C_9000156> c_9625670, boolean bl) {
        this.f_4362355 = c_4402181.m_8988515();
        this.f_0274055 = c_9625670;
        this.f_0590011 = bl;
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(this.f_0274055, C_6869777.f_9124570));
    }

    @Override
    protected boolean m_0488171(ServerWorld serverWorld, LivingEntity livingEntity) {
        return this.f_0590011 && livingEntity.isBaby() ? false : serverWorld.getTime() - this.f_4060855 >= 40L;
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        this.f_4060855 = serverWorld.getTime();
        PathFinderMobEntity pathFinderMobEntity = (PathFinderMobEntity)livingEntity;
        C_6863048 c_6863048 = serverWorld.m_4612032();
        Predicate<BlockPos> predicate = blockPos -> {
            BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos);
            if (serverWorld.getBlockState(blockPos.down()).isAir()) {
                mutable.move(Direction.DOWN);
            }

            while (serverWorld.getBlockState(mutable).isAir() && mutable.getY() >= 0) {
                mutable.move(Direction.DOWN);
            }

            Path path = pathFinderMobEntity.getNavigation().findPath(mutable.immutable());
            return path != null && path.m_8076467();
        };
        c_6863048.m_7820412(this.f_4362355, predicate, new BlockPos(livingEntity), 48).ifPresent(blockPos -> {
            livingEntity.m_2916169().m_4814735(this.f_0274055, C_9000156.m_3340575(serverWorld.getDimension().getType(), blockPos));
            C_2992739.m_7828356(serverWorld, blockPos);
        });
    }
}

