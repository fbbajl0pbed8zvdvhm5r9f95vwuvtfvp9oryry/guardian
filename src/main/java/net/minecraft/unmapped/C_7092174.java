package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;

public class C_7092174 extends C_2956943<LivingEntity> {
    private final float f_9208089;
    private long f_3719426;

    public C_7092174(float f) {
        this.f_9208089 = f;
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_4659237, C_6869777.f_9124570), Pair.of(C_9625670.f_7187062, C_6869777.f_9124570));
    }

    @Override
    protected boolean m_0488171(ServerWorld serverWorld, LivingEntity livingEntity) {
        if (serverWorld.getTime() - this.f_3719426 < 40L) {
            return false;
        }

        PathFinderMobEntity pathFinderMobEntity = (PathFinderMobEntity)livingEntity;
        C_6863048 c_6863048 = serverWorld.m_4612032();
        Optional<BlockPos> optional = c_6863048.m_1575682(
            C_4402181.f_5473632.m_8988515(), blockPos -> true, new BlockPos(livingEntity), 48, C_6863048.C_8566788.f_1782613
        );
        return optional.isPresent()
            && !(optional.get().squaredDistanceTo(new Vec3i(pathFinderMobEntity.x, pathFinderMobEntity.y, pathFinderMobEntity.z)) <= 4.0);
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        this.f_3719426 = serverWorld.getTime();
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
        c_6863048.m_1575682(C_4402181.f_5473632.m_8988515(), predicate, new BlockPos(livingEntity), 48, C_6863048.C_8566788.f_1782613).ifPresent(blockPos -> {
            livingEntity.m_2916169().m_4814735(C_9625670.f_4659237, new C_8555533(blockPos, this.f_9208089, 1));
            C_2992739.m_7828356(serverWorld, blockPos);
        });
    }
}

