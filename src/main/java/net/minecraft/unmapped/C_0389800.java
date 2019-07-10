package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import java.util.Iterator;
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
    public C_0389800() {
        super(ImmutableMap.of(C_9625670.f_7398453, C_6869777.f_0436064, C_9625670.f_5100423, C_6869777.f_0436064, C_9625670.f_1738153, C_6869777.f_5419773));
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        Path path = c_9009409.m_4635818(C_9625670.f_7398453).get();
        List<C_9000156> list = c_9009409.m_4635818(C_9625670.f_5100423).get();
        List<BlockPos> list2 = path.m_5498478().stream().map(pathNode -> new BlockPos(pathNode.x, pathNode.y, pathNode.z)).collect(Collectors.toList());
        Set<BlockPos> set = this.m_0684647(serverWorld, list, list2);
        int i = path.getCurrentIndex() - 1;
        this.m_6340481(serverWorld, list2, set, i, livingEntity, c_9009409);
    }

    private Set<BlockPos> m_0684647(ServerWorld serverWorld, List<C_9000156> list, List<BlockPos> list2) {
        return list.stream()
            .filter(c_9000156 -> c_9000156.m_2762688() == serverWorld.getDimension().getType())
            .map(C_9000156::m_3536034)
            .filter(list2::contains)
            .collect(Collectors.toSet());
    }

    private void m_6340481(ServerWorld serverWorld, List<BlockPos> list, Set<BlockPos> set, int i, LivingEntity livingEntity, C_9009409<?> c_9009409) {
        set.forEach(blockPos -> {
            int j = list.indexOf(blockPos);
            BlockState blockState = serverWorld.getBlockState(blockPos);
            Block block = blockState.getBlock();
            if (BlockTags.WOODEN_DOORS.contains(block) && block instanceof DoorBlock) {
                boolean bl = j >= i;
                ((DoorBlock)block).updateOpenState(serverWorld, blockPos, bl);
                C_9000156 c_9000156 = C_9000156.m_3340575(serverWorld.getDimension().getType(), blockPos);
                if (!c_9009409.m_4635818(C_9625670.f_1738153).isPresent() && bl) {
                    c_9009409.m_4814735(C_9625670.f_1738153, Sets.newHashSet(c_9000156));
                } else {
                    c_9009409.m_4635818(C_9625670.f_1738153).ifPresent(setx -> {
                        if (bl) {
                            setx.add(c_9000156);
                        } else {
                            setx.remove(c_9000156);
                        }
                    });
                }
            }
        });
        m_3688227(serverWorld, list, i, livingEntity, c_9009409);
    }

    public static void m_3688227(ServerWorld serverWorld, List<BlockPos> list, int i, LivingEntity livingEntity, C_9009409<?> c_9009409) {
        c_9009409.m_4635818(C_9625670.f_1738153).ifPresent(set -> {
            Iterator<C_9000156> iterator = set.iterator();

            while (iterator.hasNext()) {
                C_9000156 c_9000156 = iterator.next();
                BlockPos blockPos = c_9000156.m_3536034();
                int j = list.indexOf(blockPos);
                if (serverWorld.getDimension().getType() != c_9000156.m_2762688()) {
                    iterator.remove();
                } else {
                    BlockState blockState = serverWorld.getBlockState(blockPos);
                    Block block = blockState.getBlock();
                    if (BlockTags.WOODEN_DOORS.contains(block) && block instanceof DoorBlock && j < i && blockPos.m_6350174(livingEntity.m_1784731(), 4.0)) {
                        ((DoorBlock)block).updateOpenState(serverWorld, blockPos, false);
                        iterator.remove();
                    }
                }
            }
        });
    }
}

