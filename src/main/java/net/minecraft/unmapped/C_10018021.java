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

public class C_10018021 extends C_87953623<LivingEntity> {
    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.MEETING_POINT, C_10635490.VALUE_PRESENT));
    }

    @Override
    protected boolean m_97526978(ServerWorld serverWorld, LivingEntity livingEntity) {
        return serverWorld.random.nextFloat() > 0.95F;
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        BlockPos blockPos = c_51222497.m_82945195(C_72847347.MEETING_POINT).get().m_98408279();
        if (blockPos.m_53847091(new BlockPos(livingEntity), 2.0)) {
            BlockState blockState = serverWorld.getBlockState(blockPos);
            if (blockState.getBlock() == Blocks.BELL) {
                BellBlock bellBlock = (BellBlock)blockState.getBlock();

                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    if (bellBlock.m_91978877(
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

