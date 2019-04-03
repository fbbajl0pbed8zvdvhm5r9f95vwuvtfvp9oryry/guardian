package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.dimension.DimensionType;

public class C_0421487 extends C_0209968<VillagerEntity> {
    public C_0421487() {
        super(40);
    }

    protected void m_6918443(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        DimensionType dimensionType = serverWorld.getDimension().getType();
        BlockPos blockPos = new BlockPos(villagerEntity);
        List<C_9000156> list = Lists.newArrayList();
        int i = 4;

        for (int j = -4; j <= 4; j++) {
            for (int k = -2; k <= 2; k++) {
                for (int l = -4; l <= 4; l++) {
                    BlockPos blockPos2 = blockPos.add(j, k, l);
                    if (villagerEntity.m_4252004().m_9965113().m_6959686().contains(serverWorld.getBlockState(blockPos2).getBlock())) {
                        list.add(C_9000156.m_3340575(dimensionType, blockPos2));
                    }
                }
            }
        }

        C_9009409<?> c_9009409 = villagerEntity.m_2916169();
        if (!list.isEmpty()) {
            c_9009409.m_4814735(C_9625670.f_1679933, list);
        } else {
            c_9009409.m_7753808(C_9625670.f_1679933);
        }
    }

    @Override
    public Set<C_9625670<?>> m_1475431() {
        return ImmutableSet.of(C_9625670.f_1679933);
    }
}

