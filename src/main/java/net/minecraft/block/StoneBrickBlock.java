package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2218;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;

public class StoneBrickBlock extends Block {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", class_2218.class);
    public static final int DEFAULT_ID = class_2218.DEFAULT.method_8923();
    public static final int MOSSY_ID = class_2218.MOSSY.method_8923();
    public static final int CRACKED_ID = class_2218.CRACKED.method_8923();
    public static final int CHISELED_ID = class_2218.CHISELED.method_8923();

    public StoneBrickBlock() {
        super(Material.STONE);
        this.setDefaultState(this.stateManager.getDefaultState().with(VARIANT, class_2218.DEFAULT));
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int getMeta(BlockState var1) {
        return ((class_2218)var1.get(VARIANT)).method_8923();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (class_2218 var7 : class_2218.values()) {
            var3.add(new ItemStack(var1, 1, var7.method_8923()));
        }
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(VARIANT, class_2218.method_8924(var1));
    }

    @Override
    public int getData(BlockState var1) {
        return ((class_2218)var1.get(VARIANT)).method_8923();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, VARIANT);
    }
}

