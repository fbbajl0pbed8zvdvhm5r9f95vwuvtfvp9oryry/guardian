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

public class C_7920264 extends C_2956943<VillagerEntity> {
    @Nullable
    private BlockPos f_4338408;
    private boolean f_8160205;
    private boolean f_8657743;
    private long f_0837634;
    private int f_6451260;
    private final List<BlockPos> f_9691303 = Lists.newArrayList();

    public C_7920264() {
        super(ImmutableMap.of(C_9625670.f_9913996, C_6869777.f_9124570, C_9625670.f_4659237, C_6869777.f_9124570, C_9625670.f_1679933, C_6869777.f_0436064));
    }

    protected boolean m_0488171(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        if (!serverWorld.getGameRules().getBoolean(GameRules.MOB_GRIEFING)) {
            return false;
        }

        if (villagerEntity.m_4252004().m_9965113() != C_2686800.f_8752463) {
            return false;
        }

        this.f_8160205 = villagerEntity.m_6099376();
        this.f_8657743 = false;
        SimpleInventory simpleInventory = villagerEntity.m_7778622();
        int i = simpleInventory.getSize();

        for (int j = 0; j < i; j++) {
            ItemStack itemStack = simpleInventory.getItem(j);
            if (itemStack.isEmpty()) {
                this.f_8657743 = true;
                break;
            }

            if (itemStack.getItem() == Items.WHEAT_SEEDS || itemStack.getItem() == Items.BEETROOT_SEEDS) {
                this.f_8657743 = true;
                break;
            }
        }

        BlockPos.Mutable mutable = new BlockPos.Mutable(villagerEntity.x, villagerEntity.y, villagerEntity.z);
        this.f_9691303.clear();

        for (int k = -1; k <= 1; k++) {
            for (int l = -1; l <= 1; l++) {
                for (int m = -1; m <= 1; m++) {
                    mutable.set(villagerEntity.x + k, villagerEntity.y + l, villagerEntity.z + m);
                    if (this.m_2209802(mutable, serverWorld)) {
                        this.f_9691303.add(new BlockPos(mutable));
                    }
                }
            }
        }

        this.f_4338408 = this.m_2753296(serverWorld);
        return (this.f_8160205 || this.f_8657743) && this.f_4338408 != null;
    }

    @Nullable
    private BlockPos m_2753296(ServerWorld serverWorld) {
        return this.f_9691303.isEmpty() ? null : this.f_9691303.get(serverWorld.getRandom().nextInt(this.f_9691303.size()));
    }

    private boolean m_2209802(BlockPos blockPos, ServerWorld serverWorld) {
        BlockState blockState = serverWorld.getBlockState(blockPos);
        Block block = blockState.getBlock();
        Block block2 = serverWorld.getBlockState(blockPos.down()).getBlock();
        return block instanceof WheatBlock && ((WheatBlock)block).isMaxAge(blockState) && this.f_8657743
            || blockState.isAir() && block2 instanceof FarmlandBlock && this.f_8160205;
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
        if (this.f_4338408 != null && l > this.f_0837634) {
            BlockState blockState = serverWorld.getBlockState(this.f_4338408);
            Block block = blockState.getBlock();
            Block block2 = serverWorld.getBlockState(this.f_4338408.down()).getBlock();
            if (block instanceof WheatBlock && ((WheatBlock)block).isMaxAge(blockState) && this.f_8657743) {
                serverWorld.breakBlock(this.f_4338408, true);
            }

            if (blockState.isAir() && block2 instanceof FarmlandBlock && this.f_8160205) {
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

            if (block instanceof WheatBlock && !((WheatBlock)block).isMaxAge(blockState)) {
                this.f_9691303.remove(this.f_4338408);
                this.f_4338408 = this.m_2753296(serverWorld);
                if (this.f_4338408 != null) {
                    this.f_0837634 = l + 20L;
                    villagerEntity.m_2916169().m_4814735(C_9625670.f_4659237, new C_8555533(new C_9284621(this.f_4338408), 0.5F, 1));
                    villagerEntity.m_2916169().m_4814735(C_9625670.f_9913996, new C_9284621(this.f_4338408));
                }
            }
        }

        this.f_6451260++;
    }

    protected boolean m_8716717(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        return this.f_6451260 < 200;
    }
}

