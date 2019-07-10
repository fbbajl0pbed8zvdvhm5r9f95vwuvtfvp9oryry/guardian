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

public class C_98534968 extends C_87953623<LivingEntity> {
    private long f_19856225;

    public C_98534968() {
        super(ImmutableMap.of(C_72847347.HOME, C_10635490.VALUE_PRESENT));
    }

    @Override
    protected boolean m_97526978(ServerWorld serverWorld, LivingEntity livingEntity) {
        if (livingEntity.isRiding()) {
            return false;
        }

        C_64984079 c_64984079 = livingEntity.m_14073201().m_82945195(C_72847347.HOME).get();
        if (!Objects.equals(serverWorld.getDimension().getType(), c_64984079.m_23827134())) {
            return false;
        }

        BlockState blockState = serverWorld.getBlockState(c_64984079.m_98408279());
        return c_64984079.m_98408279().m_69706092(livingEntity.m_91583273(), 2.0)
            && blockState.getBlock().is(BlockTags.BEDS)
            && !blockState.get(BedBlock.OCCUPIED);
    }

    @Override
    protected boolean m_37240958(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        Optional<C_64984079> optional = livingEntity.m_14073201().m_82945195(C_72847347.HOME);
        if (!optional.isPresent()) {
            return false;
        }

        BlockPos blockPos = optional.get().m_98408279();
        return livingEntity.m_14073201().m_84743287(C_39532271.REST)
            && livingEntity.y > blockPos.getY() + 0.4
            && blockPos.m_69706092(livingEntity.m_91583273(), 1.14);
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        if (l > this.f_19856225) {
            livingEntity.m_14073201()
                .m_82945195(C_72847347.OPENED_DOORS)
                .ifPresent(set -> C_19178216.m_43734274(serverWorld, ImmutableList.of(), 0, livingEntity, livingEntity.m_14073201()));
            livingEntity.startSleeping(livingEntity.m_14073201().m_82945195(C_72847347.HOME).get().m_98408279());
        }
    }

    @Override
    protected boolean m_34518382(long l) {
        return false;
    }

    @Override
    protected void m_01223961(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        if (livingEntity.isSleeping()) {
            livingEntity.stopSleeping();
            this.f_19856225 = l + 40L;
        }
    }
}

