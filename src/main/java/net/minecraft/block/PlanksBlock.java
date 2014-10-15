package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2202;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;

public class PlanksBlock extends Block {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", class_2202.class);

    public PlanksBlock() {
        super(Material.WOOD);
        this.setDefaultState(this.stateManager.getDefaultState().with(VARIANT, class_2202.OAK));
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int getMeta(BlockState var1) {
        return ((class_2202)var1.get(VARIANT)).method_8842();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (class_2202 var7 : class_2202.values()) {
            var3.add(new ItemStack(var1, 1, var7.method_8842()));
        }
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(VARIANT, class_2202.method_8843(var1));
    }

    @Override
    public MaterialColor getMaterialColor(BlockState var1) {
        return ((class_2202)var1.get(VARIANT)).method_8844();
    }

    @Override
    public int getData(BlockState var1) {
        return ((class_2202)var1.get(VARIANT)).method_8842();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, VARIANT);
    }
}

