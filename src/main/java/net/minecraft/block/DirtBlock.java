package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2180;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class DirtBlock extends Block {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", class_2180.class);
    public static final BooleanProperty SNOWY = BooleanProperty.of("snowy");

    protected DirtBlock() {
        super(Material.DIRT);
        this.setDefaultState(this.stateManager.getDefaultState().with(VARIANT, class_2180.DIRT).with(SNOWY, false));
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public MaterialColor getMaterialColor(BlockState var1) {
        return ((class_2180)var1.get(VARIANT)).method_8739();
    }

    @Override
    public BlockState getBlockState(BlockState var1, BlockView var2, BlockPos var3) {
        if (var1.get(VARIANT) == class_2180.PODZOL) {
            Block var4 = var2.getBlockState(var3.up()).getBlock();
            var1 = var1.with(SNOWY, var4 == Blocks.SNOW || var4 == Blocks.SNOW_LAYER);
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(this, 1, class_2180.DIRT.method_8736()));
        var3.add(new ItemStack(this, 1, class_2180.COARSE_DIRT.method_8736()));
        var3.add(new ItemStack(this, 1, class_2180.PODZOL.method_8736()));
    }

    @Override
    public int getMeta(World var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        return var3.getBlock() != this ? 0 : ((class_2180)var3.get(VARIANT)).method_8736();
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(VARIANT, class_2180.method_8737(var1));
    }

    @Override
    public int getData(BlockState var1) {
        return ((class_2180)var1.get(VARIANT)).method_8736();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, VARIANT, SNOWY);
    }

    @Override
    public int getMeta(BlockState var1) {
        class_2180 var2 = (class_2180)var1.get(VARIANT);
        if (var2 == class_2180.PODZOL) {
            var2 = class_2180.DIRT;
        }

        return var2.method_8736();
    }
}

