package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2177;
import net.minecraft.class_2184;
import net.minecraft.class_2220;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.color.world.GrassColors;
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

public class TallPlantBlock extends PlantBlock implements Growable {
    public static final EnumProperty TYPE = EnumProperty.of("type", class_2220.class);

    protected TallPlantBlock() {
        super(Material.REPLACEABLE_PLANT);
        this.setDefaultState(this.stateManager.getDefaultState().with(TYPE, class_2220.DEAD_BUSH));
        float var1 = 0.4F;
        this.setBoundingBox(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.8F, 0.5F + var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        return GrassColors.getColor(0.5, 1.0);
    }

    @Override
    public boolean canPlantAt(World var1, BlockPos var2, BlockState var3) {
        return this.canPlantOnTop(var1.getBlockState(var2.down()).getBlock());
    }

    @Override
    public boolean isReplaceable(World var1, BlockPos var2) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(BlockState var1) {
        if (var1.getBlock() != this) {
            return super.getColor(var1);
        }

        class_2220 var2 = (class_2220)var1.get(TYPE);
        return var2 == class_2220.DEAD_BUSH ? 16777215 : GrassColors.getColor(0.5, 1.0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getBlockColor(BlockView var1, BlockPos var2, int var3) {
        return var1.getBiome(var2).getGrassColor(var2);
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return var2.nextInt(8) == 0 ? Items.WHEAT_SEEDS : null;
    }

    @Override
    public int getBonusDrops(int var1, Random var2) {
        return 1 + var2.nextInt(var1 * 2 + 1);
    }

    @Override
    public void harvest(World var1, PlayerEntity var2, BlockPos var3, BlockState var4, BlockEntity var5) {
        if (!var1.isClient && var2.getMainHandStack() != null && var2.getMainHandStack().getItem() == Items.SHEARS) {
            var2.incrementStat(Stats.BLOCK_STATS[Block.getIdByBlock(this)]);
            onBlockBreak(var1, var3, new ItemStack(Blocks.TALLGRASS, 1, ((class_2220)var4.get(TYPE)).method_8930()));
        } else {
            super.harvest(var1, var2, var3, var4, var5);
        }
    }

    @Override
    public int getMeta(World var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        return var3.getBlock().getData(var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (int var4 = 1; var4 < 3; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Override
    public boolean canGrow(World var1, BlockPos var2, BlockState var3, boolean var4) {
        return var3.get(TYPE) != class_2220.DEAD_BUSH;
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, BlockPos var3, BlockState var4) {
        return true;
    }

    @Override
    public void grow(World var1, Random var2, BlockPos var3, BlockState var4) {
        class_2184 var5 = class_2184.GRASS;
        if (var4.get(TYPE) == class_2220.FERN) {
            var5 = class_2184.FERN;
        }

        if (Blocks.DOUBLE_PLANT.canBePlacedAtPos(var1, var3)) {
            Blocks.DOUBLE_PLANT.method_8752(var1, var3, var5, 2);
        }
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(TYPE, class_2220.method_8931(var1));
    }

    @Override
    public int getData(BlockState var1) {
        return ((class_2220)var1.get(TYPE)).method_8930();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, TYPE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public class_2177 method_8634() {
        return class_2177.XYZ;
    }
}

