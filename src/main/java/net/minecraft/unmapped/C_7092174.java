package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;

public class C_7092174 extends C_2956943<LivingEntity> {
    private final float f_9172005;
    private final Long2LongMap f_1412546 = new Long2LongOpenHashMap();
    private int f_7522605;
    private long f_3719426;

    public C_7092174(float f) {
        super(ImmutableMap.of(C_9625670.f_4659237, C_6869777.f_9124570, C_9625670.f_7187062, C_6869777.f_9124570));
        this.f_9172005 = f;
    }

    @Override
    protected boolean m_0488171(ServerWorld serverWorld, LivingEntity livingEntity) {
        if (serverWorld.getTime() - this.f_3719426 < 20L) {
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
        this.f_7522605 = 0;
        this.f_3719426 = serverWorld.getTime() + serverWorld.getRandom().nextInt(20);
        PathFinderMobEntity pathFinderMobEntity = (PathFinderMobEntity)livingEntity;
        C_6863048 c_6863048 = serverWorld.m_4612032();
        Predicate<BlockPos> predicate = blockPosx -> {
            long lx = blockPosx.toLong();
            if (this.f_1412546.containsKey(lx)) {
                return false;
            }

            if (++this.f_7522605 >= 5) {
                return false;
            }

            this.f_1412546.put(lx, this.f_3719426 + 40L);
            return true;
        };
        Stream<BlockPos> stream = c_6863048.m_1559370(C_4402181.f_5473632.m_8988515(), predicate, new BlockPos(livingEntity), 48, C_6863048.C_8566788.f_1782613);
        Path path = pathFinderMobEntity.getNavigation().m_9332062(stream, C_4402181.f_5473632.m_5936231());
        if (path != null && path.m_5354604()) {
            BlockPos blockPos = path.getDebugTarget();
            Optional<C_4402181> optional = c_6863048.m_3584198(blockPos);
            if (optional.isPresent()) {
                livingEntity.m_2916169().m_4814735(C_9625670.f_4659237, new C_8555533(blockPos, this.f_9172005, 1));
                C_2992739.m_7828356(serverWorld, blockPos);
            }
        } else if (this.f_7522605 < 5) {
            this.f_1412546.long2LongEntrySet().removeIf(entry -> entry.getLongValue() < this.f_3719426);
        }
    }
}

