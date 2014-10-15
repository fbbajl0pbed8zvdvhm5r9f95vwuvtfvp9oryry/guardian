package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2211;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;

public class SandstoneBlock extends Block {
    public static final EnumProperty VARIANT = EnumProperty.of("type", class_2211.class);

    public SandstoneBlock() {
        super(Material.STONE);
        this.setDefaultState(this.stateManager.getDefaultState().with(VARIANT, class_2211.DEFAULT));
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int getMeta(BlockState var1) {
        return ((class_2211)var1.get(VARIANT)).method_8892();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (class_2211 var7 : class_2211.values()) {
            var3.add(new ItemStack(var1, 1, var7.method_8892()));
        }
    }

    @Override
    public MaterialColor getMaterialColor(BlockState var1) {
        return MaterialColor.SAND;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(VARIANT, class_2211.method_8893(var1));
    }

    @Override
    public int getData(BlockState var1) {
        return ((class_2211)var1.get(VARIANT)).method_8892();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, VARIANT);
    }
}

