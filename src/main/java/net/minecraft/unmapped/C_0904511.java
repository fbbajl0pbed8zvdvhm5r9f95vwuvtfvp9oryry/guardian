package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.block.BedBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;

public class C_0904511 extends C_2956943<LivingEntity> {
    private long f_9793475;

    public C_0904511() {
        super(ImmutableMap.of(C_9625670.f_7187062, C_6869777.f_0436064));
    }

    @Override
    protected boolean m_0488171(ServerWorld serverWorld, LivingEntity livingEntity) {
        if (livingEntity.isRiding()) {
            return false;
        }

        C_9000156 c_9000156 = livingEntity.m_2916169().m_4635818(C_9625670.f_7187062).get();
        if (!Objects.equals(serverWorld.getDimension().getType(), c_9000156.m_2762688())) {
            return false;
        }

        BlockState blockState = serverWorld.getBlockState(c_9000156.m_3536034());
        return c_9000156.m_3536034().m_6350174(livingEntity.m_1784731(), 2.0)
            && blockState.getBlock().is(BlockTags.f_9902330)
            && !blockState.get(BedBlock.OCCUPIED);
    }

    @Override
    protected boolean m_8716717(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        Optional<C_9000156> optional = livingEntity.m_2916169().m_4635818(C_9625670.f_7187062);
        if (!optional.isPresent()) {
            return false;
        }

        BlockPos blockPos = optional.get().m_3536034();
        return livingEntity.m_2916169().m_4998852(C_2900586.f_1089227)
            && livingEntity.y > blockPos.getY() + 0.4
            && blockPos.m_6350174(livingEntity.m_1784731(), 1.14);
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        if (l > this.f_9793475) {
            livingEntity.m_2916169()
                .m_4635818(C_9625670.f_1738153)
                .ifPresent(set -> C_0389800.m_3688227(serverWorld, ImmutableList.of(), 0, livingEntity, livingEntity.m_2916169()));
            livingEntity.startSleeping(livingEntity.m_2916169().m_4635818(C_9625670.f_7187062).get().m_3536034());
        }
    }

    @Override
    protected boolean m_7346737(long l) {
        return false;
    }

    @Override
    protected void m_9888843(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        if (livingEntity.isSleeping()) {
            livingEntity.stopSleeping();
            this.f_9793475 = l + 40L;
        }
    }
}

