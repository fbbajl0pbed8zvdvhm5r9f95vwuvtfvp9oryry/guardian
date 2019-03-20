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

public class C_19178216 extends C_87953623<LivingEntity> {
    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.PATH, C_10635490.VALUE_PRESENT), Pair.of(C_72847347.INTERACTABLE_DOORS, C_10635490.VALUE_PRESENT));
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        Path path = c_51222497.m_55745361(C_72847347.PATH).get();
        List<C_64984079> list = c_51222497.m_55745361(C_72847347.INTERACTABLE_DOORS).get();
        List<BlockPos> list2 = Arrays.stream(path.m_95183025()).map(pathNode -> new BlockPos(pathNode.x, pathNode.y, pathNode.z)).collect(Collectors.toList());
        Set<BlockPos> set = this.m_23833663(serverWorld, list, list2);
        int i = path.getCurrentIndex() - 1;
        this.m_69103881(serverWorld, list2, set, i);
    }

    private Set<BlockPos> m_23833663(ServerWorld serverWorld, List<C_64984079> list, List<BlockPos> list2) {
        return list.stream()
            .filter(c_64984079 -> c_64984079.m_23827134() == serverWorld.getDimension().getType())
            .map(C_64984079::m_98408279)
            .filter(list2::contains)
            .collect(Collectors.toSet());
    }

    private void m_69103881(ServerWorld serverWorld, List<BlockPos> list, Set<BlockPos> set, int i) {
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

