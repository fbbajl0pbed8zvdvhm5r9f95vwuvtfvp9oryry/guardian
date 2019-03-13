package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.dimension.DimensionType;

public class C_08685481 extends C_49935367<LivingEntity> {
    @Override
    public void m_18266863(ServerWorld serverWorld, LivingEntity livingEntity) {
        this.f_81753025 = serverWorld.getTime();
        DimensionType dimensionType = serverWorld.getDimension().getType();
        BlockPos blockPos = new BlockPos(livingEntity);
        List<C_64984079> list = Lists.newArrayList();

        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                for (int k = -1; k <= 1; k++) {
                    BlockPos blockPos2 = blockPos.add(i, j, k);
                    if (serverWorld.getBlockState(blockPos2).is(BlockTags.WOODEN_DOORS)) {
                        list.add(C_64984079.m_49106864(dimensionType, blockPos2));
                    }
                }
            }
        }

        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        if (!list.isEmpty()) {
            c_51222497.m_67864849(C_72847347.INTERACTABLE_DOORS, list);
        } else {
            c_51222497.m_23697047(C_72847347.INTERACTABLE_DOORS);
        }
    }

    @Override
    protected Set<C_72847347<?>> m_70018758() {
        return ImmutableSet.of(C_72847347.INTERACTABLE_DOORS);
    }
}

