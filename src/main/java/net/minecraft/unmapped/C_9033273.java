package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;

public class C_9033273 extends C_2956943<MobEntity> {
    private final float f_9353611;
    @Nullable
    private BlockPos f_9495258;
    private int f_4775997;
    private int f_3072541;
    private int f_9694015;

    public C_9033273(float f) {
        this.f_9353611 = f;
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_5681584, C_6869777.f_0436064), Pair.of(C_9625670.f_4659237, C_6869777.f_9124570));
    }

    protected boolean m_0488171(ServerWorld serverWorld, MobEntity mobEntity) {
        return mobEntity.isBaby() && this.m_4585671(serverWorld, mobEntity);
    }

    protected void m_2832564(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        super.m_2832564(serverWorld, mobEntity, l);
        this.m_5427733(mobEntity).ifPresent(blockPos -> {
            this.f_9495258 = blockPos;
            this.f_4775997 = 100;
            this.f_3072541 = 3 + serverWorld.random.nextInt(4);
            this.f_9694015 = 0;
            this.m_6183732(mobEntity, blockPos);
        });
    }

    protected void m_9888843(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        super.m_9888843(serverWorld, mobEntity, l);
        this.f_9495258 = null;
        this.f_4775997 = 0;
        this.f_3072541 = 0;
        this.f_9694015 = 0;
    }

    protected boolean m_8716717(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        return mobEntity.isBaby()
            && this.f_9495258 != null
            && this.m_2254006(serverWorld, this.f_9495258)
            && !this.m_9687752(serverWorld, mobEntity)
            && !this.m_0561164(serverWorld, mobEntity);
    }

    @Override
    protected boolean m_7346737(long l) {
        return false;
    }

    protected void m_0616353(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        if (!this.m_4946993(serverWorld, mobEntity)) {
            this.f_4775997--;
        } else if (this.f_9694015 > 0) {
            this.f_9694015--;
        } else {
            if (this.m_0194873(serverWorld, mobEntity)) {
                mobEntity.getJumpControl().setActive();
                this.f_3072541--;
                this.f_9694015 = 5;
            }
        }
    }

    private void m_6183732(MobEntity mobEntity, BlockPos blockPos) {
        mobEntity.m_2916169().m_4814735(C_9625670.f_4659237, new C_8555533(blockPos, this.f_9353611, 0));
    }

    private boolean m_4585671(ServerWorld serverWorld, MobEntity mobEntity) {
        return this.m_4946993(serverWorld, mobEntity) || this.m_5427733(mobEntity).isPresent();
    }

    private boolean m_4946993(ServerWorld serverWorld, MobEntity mobEntity) {
        BlockPos blockPos = new BlockPos(mobEntity);
        BlockPos blockPos2 = blockPos.down();
        return this.m_2254006(serverWorld, blockPos) || this.m_2254006(serverWorld, blockPos2);
    }

    private boolean m_0194873(ServerWorld serverWorld, MobEntity mobEntity) {
        return this.m_2254006(serverWorld, new BlockPos(mobEntity));
    }

    private boolean m_2254006(ServerWorld serverWorld, BlockPos blockPos) {
        return serverWorld.getBlockState(blockPos).is(BlockTags.f_9902330);
    }

    private Optional<BlockPos> m_5427733(MobEntity mobEntity) {
        return mobEntity.m_2916169().m_5688486(C_9625670.f_5681584);
    }

    private boolean m_9687752(ServerWorld serverWorld, MobEntity mobEntity) {
        return !this.m_4946993(serverWorld, mobEntity) && this.f_4775997 <= 0;
    }

    private boolean m_0561164(ServerWorld serverWorld, MobEntity mobEntity) {
        return this.m_4946993(serverWorld, mobEntity) && this.f_3072541 <= 0;
    }
}

