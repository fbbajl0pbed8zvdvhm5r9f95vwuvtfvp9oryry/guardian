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

public class C_19178216 extends C_87953623<LivingEntity> {
    public C_19178216() {
        super(
            ImmutableMap.of(
                C_72847347.PATH,
                C_10635490.VALUE_PRESENT,
                C_72847347.INTERACTABLE_DOORS,
                C_10635490.VALUE_PRESENT,
                C_72847347.OPENED_DOORS,
                C_10635490.REGISTERED
            )
        );
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        Path path = c_51222497.m_82945195(C_72847347.PATH).get();
        List<C_64984079> list = c_51222497.m_82945195(C_72847347.INTERACTABLE_DOORS).get();
        List<BlockPos> list2 = path.m_95183025().stream().map(pathNode -> new BlockPos(pathNode.x, pathNode.y, pathNode.z)).collect(Collectors.toList());
        Set<BlockPos> set = this.m_23833663(serverWorld, list, list2);
        int i = path.getCurrentIndex() - 1;
        this.m_82525762(serverWorld, list2, set, i, livingEntity, c_51222497);
    }

    private Set<BlockPos> m_23833663(ServerWorld serverWorld, List<C_64984079> list, List<BlockPos> list2) {
        return list.stream()
            .filter(c_64984079 -> c_64984079.m_23827134() == serverWorld.getDimension().getType())
            .map(C_64984079::m_98408279)
            .filter(list2::contains)
            .collect(Collectors.toSet());
    }

    private void m_82525762(ServerWorld serverWorld, List<BlockPos> list, Set<BlockPos> set, int i, LivingEntity livingEntity, C_51222497<?> c_51222497) {
        set.forEach(blockPos -> {
            int j = list.indexOf(blockPos);
            BlockState blockState = serverWorld.getBlockState(blockPos);
            Block block = blockState.getBlock();
            if (BlockTags.WOODEN_DOORS.contains(block) && block instanceof DoorBlock) {
                boolean bl = j >= i;
                ((DoorBlock)block).updateOpenState(serverWorld, blockPos, bl);
                C_64984079 c_64984079 = C_64984079.m_49106864(serverWorld.getDimension().getType(), blockPos);
                if (!c_51222497.m_82945195(C_72847347.OPENED_DOORS).isPresent() && bl) {
                    c_51222497.m_67864849(C_72847347.OPENED_DOORS, Sets.newHashSet(c_64984079));
                } else {
                    c_51222497.m_82945195(C_72847347.OPENED_DOORS).ifPresent(setx -> {
                        if (bl) {
                            setx.add(c_64984079);
                        } else {
                            setx.remove(c_64984079);
                        }
                    });
                }
            }
        });
        m_43734274(serverWorld, list, i, livingEntity, c_51222497);
    }

    public static void m_43734274(ServerWorld serverWorld, List<BlockPos> list, int i, LivingEntity livingEntity, C_51222497<?> c_51222497) {
        c_51222497.m_82945195(C_72847347.OPENED_DOORS).ifPresent(set -> {
            Iterator<C_64984079> iterator = set.iterator();

            while (iterator.hasNext()) {
                C_64984079 c_64984079 = iterator.next();
                BlockPos blockPos = c_64984079.m_98408279();
                int j = list.indexOf(blockPos);
                if (serverWorld.getDimension().getType() != c_64984079.m_23827134()) {
                    iterator.remove();
                } else {
                    BlockState blockState = serverWorld.getBlockState(blockPos);
                    Block block = blockState.getBlock();
                    if (BlockTags.WOODEN_DOORS.contains(block) && block instanceof DoorBlock && j < i && blockPos.m_69706092(livingEntity.m_91583273(), 4.0)) {
                        ((DoorBlock)block).updateOpenState(serverWorld, blockPos, false);
                        iterator.remove();
                    }
                }
            }
        });
    }
}

