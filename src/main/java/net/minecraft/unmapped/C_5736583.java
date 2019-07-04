package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_5736583 extends C_2956943<PathFinderMobEntity> {
    private final C_4402181 f_6188286;
    private final C_9625670<C_9000156> f_1195803;
    private final boolean f_0590011;
    private long f_4060855;
    private final Long2LongMap f_5555140 = new Long2LongOpenHashMap();
    private int f_4042334;

    public C_5736583(C_4402181 c_4402181, C_9625670<C_9000156> c_9625670, boolean bl) {
        super(ImmutableMap.of(c_9625670, C_6869777.f_9124570));
        this.f_6188286 = c_4402181;
        this.f_1195803 = c_9625670;
        this.f_0590011 = bl;
    }

    protected boolean m_0488171(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity) {
        return this.f_0590011 && pathFinderMobEntity.isBaby() ? false : serverWorld.getTime() - this.f_4060855 >= 20L;
    }

    protected void m_2832564(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity, long l) {
        this.f_4042334 = 0;
        this.f_4060855 = serverWorld.getTime() + serverWorld.getRandom().nextInt(20);
        C_6863048 c_6863048 = serverWorld.m_4612032();
        Predicate<BlockPos> predicate = blockPosx -> {
            long lx = blockPosx.toLong();
            if (this.f_5555140.containsKey(lx)) {
                return false;
            }

            if (++this.f_4042334 >= 5) {
                return false;
            }

            this.f_5555140.put(lx, this.f_4060855 + 40L);
            return true;
        };
        Stream<BlockPos> stream = c_6863048.m_1559370(
            this.f_6188286.m_8988515(), predicate, new BlockPos(pathFinderMobEntity), 48, C_6863048.C_8566788.f_9773064
        );
        Path path = pathFinderMobEntity.getNavigation().m_9332062(stream, this.f_6188286.m_5936231());
        if (path != null && path.m_5354604()) {
            BlockPos blockPos = path.getDebugTarget();
            c_6863048.m_3584198(blockPos).ifPresent(c_4402181 -> {
                c_6863048.m_9844144(this.f_6188286.m_8988515(), blockPos2 -> blockPos2.equals(blockPos), blockPos, 1);
                pathFinderMobEntity.m_2916169().m_4814735(this.f_1195803, C_9000156.m_3340575(serverWorld.getDimension().getType(), blockPos));
                C_2992739.m_7828356(serverWorld, blockPos);
            });
        } else if (this.f_4042334 < 5) {
            this.f_5555140.long2LongEntrySet().removeIf(entry -> entry.getLongValue() < this.f_4060855);
        }
    }
}

