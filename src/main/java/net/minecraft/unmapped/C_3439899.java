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

public class C_3439899 extends C_2956943<LivingEntity> {
    private final C_9625670<C_9000156> f_7266071;
    private final Predicate<C_4402181> f_3009966;

    public C_3439899(C_4402181 c_4402181, C_9625670<C_9000156> c_9625670) {
        super(ImmutableMap.of(c_9625670, C_6869777.f_0436064));
        this.f_3009966 = c_4402181.m_8988515();
        this.f_7266071 = c_9625670;
    }

    @Override
    protected boolean m_0488171(ServerWorld serverWorld, LivingEntity livingEntity) {
        C_9000156 c_9000156 = livingEntity.m_2916169().m_4635818(this.f_7266071).get();
        return Objects.equals(serverWorld.getDimension().getType(), c_9000156.m_2762688()) && c_9000156.m_3536034().m_6350174(livingEntity.m_1784731(), 5.0);
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        C_9000156 c_9000156 = c_9009409.m_4635818(this.f_7266071).get();
        ServerWorld serverWorld2 = serverWorld.getServer().getWorld(c_9000156.m_2762688());
        if (this.m_1769088(serverWorld2, c_9000156.m_3536034()) || this.m_7817550(serverWorld2, c_9000156.m_3536034(), livingEntity)) {
            c_9009409.m_7753808(this.f_7266071);
        }
    }

    private boolean m_7817550(ServerWorld serverWorld, BlockPos blockPos, LivingEntity livingEntity) {
        BlockState blockState = serverWorld.getBlockState(blockPos);
        return blockState.getBlock().is(BlockTags.f_9902330) && blockState.get(BedBlock.OCCUPIED) && !livingEntity.isSleeping();
    }

    private boolean m_1769088(ServerWorld serverWorld, BlockPos blockPos) {
        return !serverWorld.m_4612032().m_7176299(blockPos, this.f_3009966);
    }
}

