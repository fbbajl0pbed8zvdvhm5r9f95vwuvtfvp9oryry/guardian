package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.WheatBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_7920264 extends C_2956943<VillagerEntity> {
    @Nullable
    private BlockPos f_4338408;
    private boolean f_8160205;
    private boolean f_8657743;
    private long f_0837634;

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_9913996, C_6869777.f_9124570), Pair.of(C_9625670.f_1679933, C_6869777.f_0436064));
    }

    protected boolean m_0488171(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        if (!serverWorld.getGameRules().getBoolean("mobGriefing")) {
            return false;
        } else if (villagerEntity.m_4252004().m_9965113() != C_2686800.f_8752463) {
            return false;
        } else {
            Set<BlockPos> set = villagerEntity.m_2916169().m_5688486(C_9625670.f_1679933).get().stream().map(C_9000156::m_3536034).collect(Collectors.toSet());
            BlockPos blockPos = new BlockPos(villagerEntity);
            List<BlockPos> list = ImmutableList.of(blockPos.down(), blockPos.south(), blockPos.north(), blockPos.east(), blockPos.west())
                .stream()
                .filter(set::contains)
                .collect(Collectors.toList());
            if (!list.isEmpty()) {
                this.f_4338408 = list.get(serverWorld.getRandom().nextInt(list.size()));
                this.f_8160205 = villagerEntity.m_6099376();
                this.f_8657743 = villagerEntity.hasRoomForHarvest();
                return true;
            } else {
                return false;
            }
        }
    }

    protected void m_2832564(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        if (l > this.f_0837634 && this.f_4338408 != null) {
            villagerEntity.m_2916169().m_4814735(C_9625670.f_9913996, new C_9284621(this.f_4338408));
            BlockPos blockPos = this.f_4338408.up();
            BlockState blockState = serverWorld.getBlockState(blockPos);
            Block block = blockState.getBlock();
            if (block instanceof WheatBlock && ((WheatBlock)block).isMaxAge(blockState) && this.f_8657743) {
                serverWorld.breakBlock(blockPos, true);
            } else if (blockState.isAir() && this.f_8160205) {
                SimpleInventory simpleInventory = villagerEntity.m_7778622();

                for (int i = 0; i < simpleInventory.getSize(); i++) {
                    ItemStack itemStack = simpleInventory.getItem(i);
                    boolean bl = false;
                    if (!itemStack.isEmpty()) {
                        if (itemStack.getItem() == Items.WHEAT_SEEDS) {
                            serverWorld.setBlockState(blockPos, Blocks.WHEAT.defaultState(), 3);
                            bl = true;
                        } else if (itemStack.getItem() == Items.POTATO) {
                            serverWorld.setBlockState(blockPos, Blocks.POTATOES.defaultState(), 3);
                            bl = true;
                        } else if (itemStack.getItem() == Items.CARROT) {
                            serverWorld.setBlockState(blockPos, Blocks.CARROTS.defaultState(), 3);
                            bl = true;
                        } else if (itemStack.getItem() == Items.BEETROOT_SEEDS) {
                            serverWorld.setBlockState(blockPos, Blocks.BEETROOTS.defaultState(), 3);
                            bl = true;
                        }
                    }

                    if (bl) {
                        itemStack.decrease(1);
                        if (itemStack.isEmpty()) {
                            simpleInventory.setItem(i, ItemStack.EMPTY);
                        }
                        break;
                    }
                }
            }

            this.f_0837634 = l + 20L;
        }
    }

    protected void m_9888843(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        villagerEntity.m_2916169().m_7753808(C_9625670.f_9913996);
    }
}

