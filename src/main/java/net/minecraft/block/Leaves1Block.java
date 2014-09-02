package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2202;
import net.minecraft.class_4649;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.color.world.FoliageColors;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class Leaves1Block extends LeavesBlock {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", class_2202.class, new class_4649());

    public Leaves1Block() {
        this.setDefaultState(this.stateManager.getDefaultState().with(VARIANT, class_2202.OAK).with(CHECK_DECAY, true).with(DECAYABLE, true));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(BlockState var1) {
        if (var1.getBlock() != this) {
            return super.getColor(var1);
        } else {
            class_2202 var2 = (class_2202)var1.get(VARIANT);
            if (var2 == class_2202.SPRUCE) {
                return FoliageColors.getSpruceColor();
            } else {
                return var2 == class_2202.BIRCH ? FoliageColors.getBirchColor() : super.getColor(var1);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getBlockColor(BlockView var1, BlockPos var2, int var3) {
        BlockState var4 = var1.getBlockState(var2);
        if (var4.getBlock() == this) {
            class_2202 var5 = (class_2202)var4.get(VARIANT);
            if (var5 == class_2202.SPRUCE) {
                return FoliageColors.getSpruceColor();
            }

            if (var5 == class_2202.BIRCH) {
                return FoliageColors.getBirchColor();
            }
        }

        return super.getBlockColor(var1, var2, var3);
    }

    @Override
    protected void dropApple(World var1, BlockPos var2, BlockState var3, int var4) {
        if (var3.get(VARIANT) == class_2202.OAK && var1.random.nextInt(var4) == 0) {
            onBlockBreak(var1, var2, new ItemStack(Items.APPLE, 1, 0));
        }
    }

    @Override
    protected int getSaplingDropChance(BlockState var1) {
        return var1.get(VARIANT) == class_2202.JUNGLE ? 40 : super.getSaplingDropChance(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, class_2202.OAK.method_8842()));
        var3.add(new ItemStack(var1, 1, class_2202.SPRUCE.method_8842()));
        var3.add(new ItemStack(var1, 1, class_2202.BIRCH.method_8842()));
        var3.add(new ItemStack(var1, 1, class_2202.JUNGLE.method_8842()));
    }

    @Override
    protected ItemStack createStackFromBlock(BlockState var1) {
        return new ItemStack(Item.fromBlock(this), 1, ((class_2202)var1.get(VARIANT)).method_8842());
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(VARIANT, this.method_8805(var1)).with(DECAYABLE, (var1 & 4) == 0).with(CHECK_DECAY, (var1 & 8) > 0);
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((class_2202)var1.get(VARIANT)).method_8842();
        if (!(Boolean)var1.get(DECAYABLE)) {
            var2 |= 4;
        }

        if ((Boolean)var1.get(CHECK_DECAY)) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    public class_2202 method_8805(int var1) {
        return class_2202.method_8843((var1 & 3) % 4);
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, VARIANT, CHECK_DECAY, DECAYABLE);
    }

    @Override
    public int getMeta(BlockState var1) {
        return ((class_2202)var1.get(VARIANT)).method_8842();
    }

    @Override
    public void harvest(World var1, PlayerEntity var2, BlockPos var3, BlockState var4, BlockEntity var5) {
        if (!var1.isClient && var2.getMainHandStack() != null && var2.getMainHandStack().getItem() == Items.SHEARS) {
            var2.incrementStat(Stats.BLOCK_STATS[Block.getIdByBlock(this)]);
            onBlockBreak(var1, var3, new ItemStack(Item.fromBlock(this), 1, ((class_2202)var4.get(VARIANT)).method_8842()));
        } else {
            super.harvest(var1, var2, var3, var4, var5);
        }
    }
}

