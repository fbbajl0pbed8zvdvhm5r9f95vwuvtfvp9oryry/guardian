package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FarmlandBlock;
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
import net.minecraft.world.GameRules;

public class C_77327573 extends C_87953623<VillagerEntity> {
    @Nullable
    private BlockPos f_95021905;
    private boolean f_10055023;
    private boolean f_50566119;
    private long f_86425335;
    private int f_58281560;
    private final List<BlockPos> f_94382018 = Lists.newArrayList();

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
        if (!serverWorld.getGameRules().getBoolean(GameRules.MOB_GRIEFING)) {
            return false;
        }

        if (villagerEntity.m_18826860().m_90064816() != C_12106340.FARMER) {
            return false;
        }

        this.f_10055023 = villagerEntity.m_48383655();
        this.f_50566119 = false;
        SimpleInventory simpleInventory = villagerEntity.m_64947042();
        int i = simpleInventory.getSize();

        for (int j = 0; j < i; j++) {
            ItemStack itemStack = simpleInventory.getItem(j);
            if (itemStack.isEmpty()) {
                this.f_50566119 = true;
                break;
            }

            if (itemStack.getItem() == Items.WHEAT_SEEDS || itemStack.getItem() == Items.BEETROOT_SEEDS) {
                this.f_50566119 = true;
                break;
            }
        }

        BlockPos.Mutable mutable = new BlockPos.Mutable(villagerEntity.x, villagerEntity.y, villagerEntity.z);
        this.f_94382018.clear();

        for (int k = -1; k <= 1; k++) {
            for (int l = -1; l <= 1; l++) {
                for (int m = -1; m <= 1; m++) {
                    mutable.set(villagerEntity.x + k, villagerEntity.y + l, villagerEntity.z + m);
                    if (this.m_60119219(mutable, serverWorld)) {
                        this.f_94382018.add(new BlockPos(mutable));
                    }
                }
            }
        }

        this.f_95021905 = this.m_06637183(serverWorld);
        return (this.f_10055023 || this.f_50566119) && this.f_95021905 != null;
    }

    @Nullable
    private BlockPos m_06637183(ServerWorld serverWorld) {
        return this.f_94382018.isEmpty() ? null : this.f_94382018.get(serverWorld.getRandom().nextInt(this.f_94382018.size()));
    }

    private boolean m_60119219(BlockPos blockPos, ServerWorld serverWorld) {
        BlockState blockState = serverWorld.getBlockState(blockPos);
        Block block = blockState.getBlock();
        Block block2 = serverWorld.getBlockState(blockPos.down()).getBlock();
        return block instanceof WheatBlock && ((WheatBlock)block).isMaxAge(blockState) && this.f_50566119
            || blockState.isAir() && block2 instanceof FarmlandBlock && this.f_10055023;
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
        if (this.f_95021905 != null && l > this.f_86425335) {
            BlockState blockState = serverWorld.getBlockState(this.f_95021905);
            Block block = blockState.getBlock();
            Block block2 = serverWorld.getBlockState(this.f_95021905.down()).getBlock();
            if (block instanceof WheatBlock && ((WheatBlock)block).isMaxAge(blockState) && this.f_50566119) {
                serverWorld.breakBlock(this.f_95021905, true);
            }

            if (blockState.isAir() && block2 instanceof FarmlandBlock && this.f_10055023) {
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

            if (block instanceof WheatBlock && !((WheatBlock)block).isMaxAge(blockState)) {
                this.f_94382018.remove(this.f_95021905);
                this.f_95021905 = this.m_06637183(serverWorld);
                if (this.f_95021905 != null) {
                    this.f_86425335 = l + 20L;
                    villagerEntity.m_14073201().m_67864849(C_72847347.WALK_TARGET, new C_13556111(new C_86404415(this.f_95021905), 0.5F, 1));
                    villagerEntity.m_14073201().m_67864849(C_72847347.LOOK_TARGET, new C_86404415(this.f_95021905));
                }
            }
        }

        this.f_58281560++;
    }

    protected boolean m_28900864(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        return this.f_58281560 < 200;
    }
}

