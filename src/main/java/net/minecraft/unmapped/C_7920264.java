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

public class C_7920264 extends C_2956943<VillagerEntity> {
    @Nullable
    private BlockPos f_4338408;
    private boolean f_8160205;
    private boolean f_8657743;
    private long f_0837634;
    private int f_6451260;

    public C_7920264() {
        super(ImmutableMap.of(C_9625670.f_9913996, C_6869777.f_9124570, C_9625670.f_4659237, C_6869777.f_9124570, C_9625670.f_1679933, C_6869777.f_0436064));
    }

    protected boolean m_0488171(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        if (!serverWorld.getGameRules().getBoolean("mobGriefing")) {
            return false;
        } else if (villagerEntity.m_4252004().m_9965113() != C_2686800.f_8752463) {
            return false;
        } else {
            Set<BlockPos> set = villagerEntity.m_2916169().m_4635818(C_9625670.f_1679933).get().stream().map(C_9000156::m_3536034).collect(Collectors.toSet());
            BlockPos blockPos = new BlockPos(villagerEntity);
            List<BlockPos> list = ImmutableList.of(blockPos.down(), blockPos.south(), blockPos.north(), blockPos.east(), blockPos.west())
                .stream()
                .filter(set::contains)
                .collect(Collectors.toList());
            this.f_8160205 = villagerEntity.m_6099376();
            this.f_8657743 = villagerEntity.hasRoomForHarvest();
            List<BlockPos> list2 = list.stream()
                .map(BlockPos::up)
                .filter(blockPosx -> this.m_9297772(serverWorld.getBlockState(blockPosx)))
                .collect(Collectors.toList());
            if (!list2.isEmpty()) {
                this.f_4338408 = list2.get(serverWorld.getRandom().nextInt(list2.size()));
                return true;
            } else {
                return false;
            }
        }
    }

    private boolean m_9297772(BlockState blockState) {
        Block block = blockState.getBlock();
        return block instanceof WheatBlock && ((WheatBlock)block).isMaxAge(blockState) && this.f_8657743 || blockState.isAir() && this.f_8160205;
    }

    protected void m_2832564(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        if (l > this.f_0837634 && this.f_4338408 != null) {
            villagerEntity.m_2916169().m_4814735(C_9625670.f_9913996, new C_9284621(this.f_4338408));
            villagerEntity.m_2916169().m_4814735(C_9625670.f_4659237, new C_8555533(new C_9284621(this.f_4338408), 0.5F, 1));
        }
    }

    protected void m_9888843(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        villagerEntity.m_2916169().m_7753808(C_9625670.f_9913996);
        villagerEntity.m_2916169().m_7753808(C_9625670.f_4659237);
        this.f_6451260 = 0;
        this.f_0837634 = l + 40L;
    }

    protected void m_0616353(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        if (this.f_6451260 > 15 && this.f_4338408 != null && l > this.f_0837634) {
            BlockState blockState = serverWorld.getBlockState(this.f_4338408);
            Block block = blockState.getBlock();
            if (block instanceof WheatBlock && ((WheatBlock)block).isMaxAge(blockState) && this.f_8657743) {
                serverWorld.breakBlock(this.f_4338408, true);
            } else if (blockState.isAir() && this.f_8160205) {
                SimpleInventory simpleInventory = villagerEntity.m_7778622();

                for (int i = 0; i < simpleInventory.getSize(); i++) {
                    ItemStack itemStack = simpleInventory.getItem(i);
                    boolean bl = false;
                    if (!itemStack.isEmpty()) {
                        if (itemStack.getItem() == Items.WHEAT_SEEDS) {
                            serverWorld.setBlockState(this.f_4338408, Blocks.WHEAT.defaultState(), 3);
                            bl = true;
                        } else if (itemStack.getItem() == Items.POTATO) {
                            serverWorld.setBlockState(this.f_4338408, Blocks.POTATOES.defaultState(), 3);
                            bl = true;
                        } else if (itemStack.getItem() == Items.CARROT) {
                            serverWorld.setBlockState(this.f_4338408, Blocks.CARROTS.defaultState(), 3);
                            bl = true;
                        } else if (itemStack.getItem() == Items.BEETROOT_SEEDS) {
                            serverWorld.setBlockState(this.f_4338408, Blocks.BEETROOTS.defaultState(), 3);
                            bl = true;
                        }
                    }

                    if (bl) {
                        serverWorld.playSound(
                            null,
                            this.f_4338408.getX(),
                            this.f_4338408.getY(),
                            this.f_4338408.getZ(),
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

        this.f_6451260++;
    }

    protected boolean m_8716717(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        return this.f_6451260 < 30;
    }
}

