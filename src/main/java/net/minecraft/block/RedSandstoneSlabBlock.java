package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2192;
import net.minecraft.class_2201;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Property;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class RedSandstoneSlabBlock extends SlabBlock {
    public static final BooleanProperty SEAMLESS = BooleanProperty.of("seamless");
    public static final EnumProperty VARIANT = EnumProperty.of("variant", class_2201.class);

    public RedSandstoneSlabBlock() {
        super(Material.STONE);
        BlockState var1 = this.stateManager.getDefaultState();
        if (this.isDoubleSlab()) {
            var1 = var1.with(SEAMLESS, false);
        } else {
            var1 = var1.with(HALF, class_2192.BOTTOM);
        }

        this.setDefaultState(var1.with(VARIANT, class_2201.RED_SANDSTONE));
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public String getTranslatedName() {
        return CommonI18n.translate(this.getTranslationKey() + ".red_sandstone.name");
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Item.fromBlock(Blocks.STONE_SLAB2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.fromBlock(Blocks.STONE_SLAB2);
    }

    @Override
    public String getVariantTranslationKey(int var1) {
        return super.getTranslationKey() + "." + class_2201.method_8836(var1).method_8838();
    }

    @Override
    public Property getSlabProperty() {
        return VARIANT;
    }

    @Override
    public Object getSlabType(ItemStack var1) {
        return class_2201.method_8836(var1.getData() & 7);
    }

    @Override
    public BlockState stateFromData(int var1) {
        BlockState var2 = this.getDefaultState().with(VARIANT, class_2201.method_8836(var1 & 7));
        if (this.isDoubleSlab()) {
            var2 = var2.with(SEAMLESS, (var1 & 8) != 0);
        } else {
            var2 = var2.with(HALF, (var1 & 8) == 0 ? class_2192.BOTTOM : class_2192.TOP);
        }

        return var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        if (var1 != Item.fromBlock(Blocks.DOUBLE_STONE_SLAB2)) {
            for (class_2201 var7 : class_2201.values()) {
                var3.add(new ItemStack(var1, 1, var7.method_8835()));
            }
        }
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((class_2201)var1.get(VARIANT)).method_8835();
        if (this.isDoubleSlab()) {
            if ((Boolean)var1.get(SEAMLESS)) {
                var2 |= 8;
            }
        } else if (var1.get(HALF) == class_2192.TOP) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return this.isDoubleSlab() ? new StateManager(this, SEAMLESS, VARIANT) : new StateManager(this, HALF, VARIANT);
    }

    @Override
    public MaterialColor getMaterialColor(BlockState var1) {
        return ((class_2201)var1.get(VARIANT)).method_8837();
    }

    @Override
    public int getMeta(BlockState var1) {
        return ((class_2201)var1.get(VARIANT)).method_8835();
    }
}

