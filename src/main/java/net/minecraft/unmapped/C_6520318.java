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

public class C_6520318 extends C_0209968<LivingEntity> {
    @Override
    public void m_6918443(ServerWorld serverWorld, LivingEntity livingEntity) {
        this.f_3951183 = serverWorld.getTime();
        DimensionType dimensionType = serverWorld.getDimension().getType();
        BlockPos blockPos = new BlockPos(livingEntity);
        List<C_9000156> list = Lists.newArrayList();

        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                for (int k = -1; k <= 1; k++) {
                    BlockPos blockPos2 = blockPos.add(i, j, k);
                    if (serverWorld.getBlockState(blockPos2).is(BlockTags.WOODEN_DOORS)) {
                        list.add(C_9000156.m_3340575(dimensionType, blockPos2));
                    }
                }
            }
        }

        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        if (!list.isEmpty()) {
            c_9009409.m_4814735(C_9625670.f_5100423, list);
        } else {
            c_9009409.m_7753808(C_9625670.f_5100423);
        }
    }

    @Override
    protected Set<C_9625670<?>> m_1475431() {
        return ImmutableSet.of(C_9625670.f_5100423);
    }
}

