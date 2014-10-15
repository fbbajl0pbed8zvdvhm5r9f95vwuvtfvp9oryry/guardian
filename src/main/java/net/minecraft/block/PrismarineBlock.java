package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2204;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.CommonI18n;

public class PrismarineBlock extends Block {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", class_2204.class);
    public static final int ROUGH_ID = class_2204.ROUGH.method_8857();
    public static final int BRICKS_ID = class_2204.BRICKS.method_8857();
    public static final int DARK_ID = class_2204.DARK.method_8857();

    public PrismarineBlock() {
        super(Material.STONE);
        this.setDefaultState(this.stateManager.getDefaultState().with(VARIANT, class_2204.ROUGH));
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public String getTranslatedName() {
        return CommonI18n.translate(this.getTranslationKey() + "." + class_2204.ROUGH.method_8859() + ".name");
    }

    @Override
    public MaterialColor getMaterialColor(BlockState var1) {
        return var1.get(VARIANT) == class_2204.ROUGH ? MaterialColor.CYAN : MaterialColor.DIAMOND;
    }

    @Override
    public int getMeta(BlockState var1) {
        return ((class_2204)var1.get(VARIANT)).method_8857();
    }

    @Override
    public int getData(BlockState var1) {
        return ((class_2204)var1.get(VARIANT)).method_8857();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, VARIANT);
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(VARIANT, class_2204.method_8858(var1));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, ROUGH_ID));
        var3.add(new ItemStack(var1, 1, BRICKS_ID));
        var3.add(new ItemStack(var1, 1, DARK_ID));
    }
}

