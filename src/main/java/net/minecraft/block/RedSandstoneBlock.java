package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2208;
import net.minecraft.class_2210;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;

public class RedSandstoneBlock extends Block {
    public static final EnumProperty TYPE = EnumProperty.of("type", class_2208.class);

    public RedSandstoneBlock() {
        super(Material.STONE, class_2210.RED_SAND.method_8890());
        this.setDefaultState(this.stateManager.getDefaultState().with(TYPE, class_2208.DEFAULT));
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int getMeta(BlockState var1) {
        return ((class_2208)var1.get(TYPE)).method_8869();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (class_2208 var7 : class_2208.values()) {
            var3.add(new ItemStack(var1, 1, var7.method_8869()));
        }
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(TYPE, class_2208.method_8870(var1));
    }

    @Override
    public int getData(BlockState var1) {
        return ((class_2208)var1.get(TYPE)).method_8869();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, TYPE);
    }
}

