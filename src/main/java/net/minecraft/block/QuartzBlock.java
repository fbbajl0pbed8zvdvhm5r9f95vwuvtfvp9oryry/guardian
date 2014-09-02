package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2205;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class QuartzBlock extends Block {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", class_2205.class);

    public QuartzBlock() {
        super(Material.STONE);
        this.setDefaultState(this.stateManager.getDefaultState().with(VARIANT, class_2205.DEFAULT));
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        if (var7 == class_2205.LINES_Y.method_8867()) {
            switch (var3.method_10538()) {
                case Z:
                    return this.getDefaultState().with(VARIANT, class_2205.LINES_Z);
                case X:
                    return this.getDefaultState().with(VARIANT, class_2205.LINES_X);
                case Y:
                default:
                    return this.getDefaultState().with(VARIANT, class_2205.LINES_Y);
            }
        } else {
            return var7 == class_2205.CHISELED.method_8867()
                ? this.getDefaultState().with(VARIANT, class_2205.CHISELED)
                : this.getDefaultState().with(VARIANT, class_2205.DEFAULT);
        }
    }

    @Override
    public int getMeta(BlockState var1) {
        class_2205 var2 = (class_2205)var1.get(VARIANT);
        return var2 != class_2205.LINES_X && var2 != class_2205.LINES_Z ? var2.method_8867() : class_2205.LINES_Y.method_8867();
    }

    @Override
    protected ItemStack createStackFromBlock(BlockState var1) {
        class_2205 var2 = (class_2205)var1.get(VARIANT);
        return var2 != class_2205.LINES_X && var2 != class_2205.LINES_Z
            ? super.createStackFromBlock(var1)
            : new ItemStack(Item.fromBlock(this), 1, class_2205.LINES_Y.method_8867());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, class_2205.DEFAULT.method_8867()));
        var3.add(new ItemStack(var1, 1, class_2205.CHISELED.method_8867()));
        var3.add(new ItemStack(var1, 1, class_2205.LINES_Y.method_8867()));
    }

    @Override
    public MaterialColor getMaterialColor(BlockState var1) {
        return MaterialColor.QUARTZ;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(VARIANT, class_2205.method_8868(var1));
    }

    @Override
    public int getData(BlockState var1) {
        return ((class_2205)var1.get(VARIANT)).method_8867();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, VARIANT);
    }
}

