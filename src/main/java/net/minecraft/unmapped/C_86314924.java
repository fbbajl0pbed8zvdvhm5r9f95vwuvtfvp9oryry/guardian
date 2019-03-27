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

public class C_86314924 extends C_87953623<MobEntity> {
    private final float f_68766051;
    @Nullable
    private BlockPos f_59353783;
    private int f_75668905;
    private int f_63478972;
    private int f_69651471;

    public C_86314924(float f) {
        this.f_68766051 = f;
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.NEAREST_BED, C_10635490.VALUE_PRESENT), Pair.of(C_72847347.WALK_TARGET, C_10635490.VALUE_ABSENT));
    }

    protected boolean m_84604066(ServerWorld serverWorld, MobEntity mobEntity) {
        return mobEntity.isBaby() && this.m_04945484(serverWorld, mobEntity);
    }

    protected void m_19765709(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        super.m_71030287(serverWorld, mobEntity, l);
        this.m_42005761(mobEntity).ifPresent(blockPos -> {
            this.f_59353783 = blockPos;
            this.f_75668905 = 100;
            this.f_63478972 = 3 + serverWorld.random.nextInt(4);
            this.f_69651471 = 0;
            this.m_78101342(mobEntity, blockPos);
        });
    }

    protected void m_05724546(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        super.m_01223961(serverWorld, mobEntity, l);
        this.f_59353783 = null;
        this.f_75668905 = 0;
        this.f_63478972 = 0;
        this.f_69651471 = 0;
    }

    protected boolean m_55086711(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        return mobEntity.isBaby()
            && this.f_59353783 != null
            && this.m_72014159(serverWorld, this.f_59353783)
            && !this.m_24675042(serverWorld, mobEntity)
            && !this.m_56913697(serverWorld, mobEntity);
    }

    @Override
    protected boolean m_34518382(long l) {
        return false;
    }

    protected void m_78045129(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        if (!this.m_32249799(serverWorld, mobEntity)) {
            this.f_75668905--;
        } else if (this.f_69651471 > 0) {
            this.f_69651471--;
        } else {
            if (this.m_70921817(serverWorld, mobEntity)) {
                mobEntity.getJumpControl().setActive();
                this.f_63478972--;
                this.f_69651471 = 5;
            }
        }
    }

    private void m_78101342(MobEntity mobEntity, BlockPos blockPos) {
        mobEntity.m_14073201().m_67864849(C_72847347.WALK_TARGET, new C_13556111(blockPos, this.f_68766051, 0));
    }

    private boolean m_04945484(ServerWorld serverWorld, MobEntity mobEntity) {
        return this.m_32249799(serverWorld, mobEntity) || this.m_42005761(mobEntity).isPresent();
    }

    private boolean m_32249799(ServerWorld serverWorld, MobEntity mobEntity) {
        BlockPos blockPos = new BlockPos(mobEntity);
        BlockPos blockPos2 = blockPos.down();
        return this.m_72014159(serverWorld, blockPos) || this.m_72014159(serverWorld, blockPos2);
    }

    private boolean m_70921817(ServerWorld serverWorld, MobEntity mobEntity) {
        return this.m_72014159(serverWorld, new BlockPos(mobEntity));
    }

    private boolean m_72014159(ServerWorld serverWorld, BlockPos blockPos) {
        return serverWorld.getBlockState(blockPos).is(BlockTags.BEDS);
    }

    private Optional<BlockPos> m_42005761(MobEntity mobEntity) {
        return mobEntity.m_14073201().m_55745361(C_72847347.NEAREST_BED);
    }

    private boolean m_24675042(ServerWorld serverWorld, MobEntity mobEntity) {
        return !this.m_32249799(serverWorld, mobEntity) && this.f_75668905 <= 0;
    }

    private boolean m_56913697(ServerWorld serverWorld, MobEntity mobEntity) {
        return this.m_32249799(serverWorld, mobEntity) && this.f_63478972 <= 0;
    }
}

