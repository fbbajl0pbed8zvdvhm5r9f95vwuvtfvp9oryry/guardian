package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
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
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;

public class C_77327573 extends C_87953623<VillagerEntity> {
    @Nullable
    private BlockPos f_95021905;
    private boolean f_10055023;
    private boolean f_50566119;
    private long f_86425335;
    private int f_58281560;

    public C_77327573() {
        super(
            ImmutableMap.of(
                C_72847347.LOOK_TARGET,
                C_10635490.VALUE_ABSENT,
                C_72847347.WALK_TARGET,
                C_10635490.VALUE_ABSENT,
                C_72847347.SECONDARY_JOB_SITE,
                C_10635490.VALUE_PRESENT
            )
        );
    }

    protected boolean m_78001225(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        if (!serverWorld.getGameRules().getBoolean("mobGriefing")) {
            return false;
        } else if (villagerEntity.m_18826860().m_90064816() != C_12106340.FARMER) {
            return false;
        } else {
            Set<BlockPos> set = villagerEntity.m_14073201()
                .m_82945195(C_72847347.SECONDARY_JOB_SITE)
                .get()
                .stream()
                .map(C_64984079::m_98408279)
                .collect(Collectors.toSet());
            BlockPos blockPos = new BlockPos(villagerEntity);
            List<BlockPos> list = ImmutableList.of(blockPos.down(), blockPos.south(), blockPos.north(), blockPos.east(), blockPos.west())
                .stream()
                .filter(set::contains)
                .collect(Collectors.toList());
            this.f_10055023 = villagerEntity.m_48383655();
            this.f_50566119 = villagerEntity.hasRoomForHarvest();
            List<BlockPos> list2 = list.stream()
                .map(BlockPos::up)
                .filter(blockPosx -> this.m_79901587(serverWorld.getBlockState(blockPosx)))
                .collect(Collectors.toList());
            if (!list2.isEmpty()) {
                this.f_95021905 = list2.get(serverWorld.getRandom().nextInt(list2.size()));
                return true;
            } else {
                return false;
            }
        }
    }

    private boolean m_79901587(BlockState blockState) {
        Block block = blockState.getBlock();
        return block instanceof WheatBlock && ((WheatBlock)block).isMaxAge(blockState) && this.f_50566119 || blockState.isAir() && this.f_10055023;
    }

    protected void m_50172486(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        if (l > this.f_86425335 && this.f_95021905 != null) {
            villagerEntity.m_14073201().m_67864849(C_72847347.LOOK_TARGET, new C_86404415(this.f_95021905));
            villagerEntity.m_14073201().m_67864849(C_72847347.WALK_TARGET, new C_13556111(new C_86404415(this.f_95021905), 0.5F, 1));
        }
    }

    protected void m_96918776(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        villagerEntity.m_14073201().m_23697047(C_72847347.LOOK_TARGET);
        villagerEntity.m_14073201().m_23697047(C_72847347.WALK_TARGET);
        this.f_58281560 = 0;
        this.f_86425335 = l + 40L;
    }

    protected void m_79892301(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        if (this.f_58281560 > 15 && this.f_95021905 != null && l > this.f_86425335) {
            BlockState blockState = serverWorld.getBlockState(this.f_95021905);
            Block block = blockState.getBlock();
            if (block instanceof WheatBlock && ((WheatBlock)block).isMaxAge(blockState) && this.f_50566119) {
                serverWorld.breakBlock(this.f_95021905, true);
            } else if (blockState.isAir() && this.f_10055023) {
                SimpleInventory simpleInventory = villagerEntity.m_64947042();

                for (int i = 0; i < simpleInventory.getSize(); i++) {
                    ItemStack itemStack = simpleInventory.getItem(i);
                    boolean bl = false;
                    if (!itemStack.isEmpty()) {
                        if (itemStack.getItem() == Items.WHEAT_SEEDS) {
                            serverWorld.setBlockState(this.f_95021905, Blocks.WHEAT.defaultState(), 3);
                            bl = true;
                        } else if (itemStack.getItem() == Items.POTATO) {
                            serverWorld.setBlockState(this.f_95021905, Blocks.POTATOES.defaultState(), 3);
                            bl = true;
                        } else if (itemStack.getItem() == Items.CARROT) {
                            serverWorld.setBlockState(this.f_95021905, Blocks.CARROTS.defaultState(), 3);
                            bl = true;
                        } else if (itemStack.getItem() == Items.BEETROOT_SEEDS) {
                            serverWorld.setBlockState(this.f_95021905, Blocks.BEETROOTS.defaultState(), 3);
                            bl = true;
                        }
                    }

                    if (bl) {
                        serverWorld.playSound(
                            null,
                            this.f_95021905.getX(),
                            this.f_95021905.getY(),
                            this.f_95021905.getZ(),
                            SoundEvents.ITEM_CROP_PLANT,
                            SoundCategory.BLOCKS,
                            1.0F,
                            1.0F
                        );
                        itemStack.decrease(1);
                        if (itemStack.isEmpty()) {
                            simpleInventory.setItem(i, ItemStack.EMPTY);
                        }
                        break;
                    }
                }
            }
        }

        this.f_58281560++;
    }

    protected boolean m_28900864(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        return this.f_58281560 < 30;
    }
}

