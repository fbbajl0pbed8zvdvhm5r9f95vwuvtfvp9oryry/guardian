package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DirtBlock extends Block {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", DirtBlock__Variant.class);
    public static final BooleanProperty SNOWY = BooleanProperty.of("snowy");

    protected DirtBlock() {
        super(Material.DIRT);
        this.setDefaultState(this.stateDefinition.any().set(VARIANT, DirtBlock__Variant.DIRT).set(SNOWY, false));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public MapColor getMapColor(BlockState var1) {
        return ((DirtBlock__Variant)var1.get(VARIANT)).getColor();
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState var1, WorldView var2, BlockPos var3) {
        if (var1.get(VARIANT) == DirtBlock__Variant.PODZOL) {
            Block var4 = var2.getBlockState(var3.up()).getBlock();
            var1 = var1.set(SNOWY, var4 == Blocks.SNOW || var4 == Blocks.SNOW_LAYER);
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(this, 1, DirtBlock__Variant.DIRT.getId()));
        var3.add(new ItemStack(this, 1, DirtBlock__Variant.COARSE_DIRT.getId()));
        var3.add(new ItemStack(this, 1, DirtBlock__Variant.PODZOL.getId()));
    }

    @Override
    public int getPickItemMetadata(World var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        return var3.getBlock() != this ? 0 : ((DirtBlock__Variant)var3.get(VARIANT)).getId();
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(VARIANT, DirtBlock__Variant.byId(var1));
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((DirtBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT, SNOWY);
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        DirtBlock__Variant var2 = (DirtBlock__Variant)var1.get(VARIANT);
        if (var2 == DirtBlock__Variant.PODZOL) {
            var2 = DirtBlock__Variant.DIRT;
        }

        return var2.getId();
    }
}

