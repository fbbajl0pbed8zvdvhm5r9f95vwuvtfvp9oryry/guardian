package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2192;
import net.minecraft.class_2202;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class WoodSlabBlock extends SlabBlock {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", class_2202.class);

    public WoodSlabBlock() {
        super(Material.WOOD);
        BlockState var1 = this.stateManager.getDefaultState();
        if (!this.isDoubleSlab()) {
            var1 = var1.with(HALF, class_2192.BOTTOM);
        }

        this.setDefaultState(var1.with(VARIANT, class_2202.OAK));
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public MaterialColor getMaterialColor(BlockState var1) {
        return ((class_2202)var1.get(VARIANT)).method_8844();
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Item.fromBlock(Blocks.WOODEN_SLAB);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.fromBlock(Blocks.WOODEN_SLAB);
    }

    @Override
    public String getVariantTranslationKey(int var1) {
        return super.getTranslationKey() + "." + class_2202.method_8843(var1).method_8845();
    }

    @Override
    public Property getSlabProperty() {
        return VARIANT;
    }

    @Override
    public Object getSlabType(ItemStack var1) {
        return class_2202.method_8843(var1.getData() & 7);
    }

    @Override
    public BlockState stateFromData(int var1) {
        BlockState var2 = this.getDefaultState().with(VARIANT, class_2202.method_8843(var1 & 7));
        if (!this.isDoubleSlab()) {
            var2 = var2.with(HALF, (var1 & 8) == 0 ? class_2192.BOTTOM : class_2192.TOP);
        }

        return var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        if (var1 != Item.fromBlock(Blocks.DOUBLE_WOODEN_SLAB)) {
            for (class_2202 var7 : class_2202.values()) {
                var3.add(new ItemStack(var1, 1, var7.method_8842()));
            }
        }
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((class_2202)var1.get(VARIANT)).method_8842();
        if (!this.isDoubleSlab() && var1.get(HALF) == class_2192.TOP) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return this.isDoubleSlab() ? new StateManager(this, VARIANT) : new StateManager(this, HALF, VARIANT);
    }

    @Override
    public int getMeta(BlockState var1) {
        return ((class_2202)var1.get(VARIANT)).method_8842();
    }
}

