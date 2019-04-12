package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.block.BellBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockHitResult;

public class C_9513525 extends C_2956943<LivingEntity> {
    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_0223361, C_6869777.f_0436064));
    }

    @Override
    protected boolean m_0488171(ServerWorld serverWorld, LivingEntity livingEntity) {
        return serverWorld.random.nextFloat() > 0.95F;
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        BlockPos blockPos = c_9009409.m_4635818(C_9625670.f_0223361).get().m_3536034();
        if (blockPos.m_1062224(new BlockPos(livingEntity), 2.0)) {
            BlockState blockState = serverWorld.getBlockState(blockPos);
            if (blockState.getBlock() == Blocks.BELL) {
                BellBlock bellBlock = (BellBlock)blockState.getBlock();

                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    if (bellBlock.m_1510718(
                        serverWorld,
                        blockState,
                        serverWorld.getBlockEntity(blockPos),
                        new BlockHitResult(new Vec3d(0.5, 0.5, 0.5), direction, blockPos, false),
                        null
                    )) {
                        break;
                    }
                }
            }
        }
    }
}

