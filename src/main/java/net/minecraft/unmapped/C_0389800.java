package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.block.Block;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;

public class C_0389800 extends C_2956943<LivingEntity> {
    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_7398453, C_6869777.f_0436064), Pair.of(C_9625670.f_5100423, C_6869777.f_0436064));
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        Path path = c_9009409.m_5688486(C_9625670.f_7398453).get();
        List<C_9000156> list = c_9009409.m_5688486(C_9625670.f_5100423).get();
        List<BlockPos> list2 = Arrays.stream(path.m_5498478()).map(pathNode -> new BlockPos(pathNode.x, pathNode.y, pathNode.z)).collect(Collectors.toList());
        Set<BlockPos> set = this.m_0684647(serverWorld, list, list2);
        int i = path.getCurrentIndex() - 1;
        this.m_2302085(serverWorld, list2, set, i);
    }

    private Set<BlockPos> m_0684647(ServerWorld serverWorld, List<C_9000156> list, List<BlockPos> list2) {
        return list.stream()
            .filter(c_9000156 -> c_9000156.m_2762688() == serverWorld.getDimension().getType())
            .map(C_9000156::m_3536034)
            .filter(list2::contains)
            .collect(Collectors.toSet());
    }

    private void m_2302085(ServerWorld serverWorld, List<BlockPos> list, Set<BlockPos> set, int i) {
        set.forEach(blockPos -> {
            int j = list.indexOf(blockPos);
            BlockState blockState = serverWorld.getBlockState(blockPos);
            Block block = blockState.getBlock();
            if (BlockTags.WOODEN_DOORS.contains(block) && block instanceof DoorBlock) {
                ((DoorBlock)block).updateOpenState(serverWorld, blockPos, j >= i);
            }
        });
    }
}

