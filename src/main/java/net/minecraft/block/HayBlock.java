package net.minecraft.block;

import net.minecraft.class_2558;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class HayBlock extends PillarBlock {
    public HayBlock() {
        super(Material.GRASS, MaterialColor.YELLOW);
        this.setDefaultState(this.stateManager.getDefaultState().with(AXIS, class_2558.Y));
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public BlockState stateFromData(int var1) {
        class_2558 var2 = class_2558.Y;
        int var3 = var1 & 12;
        if (var3 == 4) {
            var2 = class_2558.X;
        } else if (var3 == 8) {
            var2 = class_2558.Z;
        }

        return this.getDefaultState().with(AXIS, var2);
    }

    @Override
    public int getData(BlockState var1) {
        byte var2 = 0;
        class_2558 var3 = (class_2558)var1.get(AXIS);
        if (var3 == class_2558.X) {
            var2 |= 4;
        } else if (var3 == class_2558.Z) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, AXIS);
    }

    @Override
    protected ItemStack createStackFromBlock(BlockState var1) {
        return new ItemStack(Item.fromBlock(this), 1, 0);
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return super.getStateFromData(var1, var2, var3, var4, var5, var6, var7, var8).with(AXIS, var3.method_10538());
    }
}

