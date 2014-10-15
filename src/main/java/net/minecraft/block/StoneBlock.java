package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2217;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.CommonI18n;

public class StoneBlock extends Block {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", class_2217.class);

    public StoneBlock() {
        super(Material.STONE);
        this.setDefaultState(this.stateManager.getDefaultState().with(VARIANT, class_2217.STONE));
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public String getTranslatedName() {
        return CommonI18n.translate(this.getTranslationKey() + "." + class_2217.STONE.method_8922() + ".name");
    }

    @Override
    public MaterialColor getMaterialColor(BlockState var1) {
        return ((class_2217)var1.get(VARIANT)).method_8921();
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return var1.get(VARIANT) == class_2217.STONE ? Item.fromBlock(Blocks.COBBLESTONE) : Item.fromBlock(Blocks.STONE);
    }

    @Override
    public int getMeta(BlockState var1) {
        return ((class_2217)var1.get(VARIANT)).method_8919();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (class_2217 var7 : class_2217.values()) {
            var3.add(new ItemStack(var1, 1, var7.method_8919()));
        }
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(VARIANT, class_2217.method_8920(var1));
    }

    @Override
    public int getData(BlockState var1) {
        return ((class_2217)var1.get(VARIANT)).method_8919();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, VARIANT);
    }
}

