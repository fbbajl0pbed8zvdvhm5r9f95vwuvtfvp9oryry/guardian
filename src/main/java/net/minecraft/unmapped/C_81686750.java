package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.block.BedBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;

public class C_81686750 extends C_87953623<LivingEntity> {
    private final C_72847347<C_64984079> f_18426209;
    private final Predicate<C_99937716> f_23144430;

    public C_81686750(C_99937716 c_99937716, C_72847347<C_64984079> c_72847347) {
        super(ImmutableMap.of(c_72847347, C_10635490.VALUE_PRESENT));
        this.f_23144430 = c_99937716.m_07288650();
        this.f_18426209 = c_72847347;
    }

    @Override
    protected boolean m_97526978(ServerWorld serverWorld, LivingEntity livingEntity) {
        C_64984079 c_64984079 = livingEntity.m_14073201().m_82945195(this.f_18426209).get();
        return Objects.equals(serverWorld.getDimension().getType(), c_64984079.m_23827134())
            && c_64984079.m_98408279().m_69706092(livingEntity.m_91583273(), 5.0);
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        C_64984079 c_64984079 = c_51222497.m_82945195(this.f_18426209).get();
        ServerWorld serverWorld2 = serverWorld.getServer().getWorld(c_64984079.m_23827134());
        if (this.m_59183223(serverWorld2, c_64984079.m_98408279()) || this.m_04062729(serverWorld2, c_64984079.m_98408279(), livingEntity)) {
            c_51222497.m_23697047(this.f_18426209);
        }
    }

    private boolean m_04062729(ServerWorld serverWorld, BlockPos blockPos, LivingEntity livingEntity) {
        BlockState blockState = serverWorld.getBlockState(blockPos);
        return blockState.getBlock().is(BlockTags.BEDS) && blockState.get(BedBlock.OCCUPIED) && !livingEntity.isSleeping();
    }

    private boolean m_59183223(ServerWorld serverWorld, BlockPos blockPos) {
        return !serverWorld.m_57890485().m_11438261(blockPos, this.f_23144430);
    }
}

