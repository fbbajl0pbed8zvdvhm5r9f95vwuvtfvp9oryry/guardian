package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;

public class StoneBlock extends Block {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", StoneBlock__Variant.class);

    public StoneBlock() {
        super(Material.STONE);
        this.setDefaultState(this.stateDefinition.any().set(VARIANT, StoneBlock__Variant.STONE));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public String getName() {
        return I18n.translate(this.getTranslationKey() + "." + StoneBlock__Variant.STONE.getName() + ".name");
    }

    @Override
    public MapColor getMapColor(BlockState var1) {
        return ((StoneBlock__Variant)var1.get(VARIANT)).getColor();
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return var1.get(VARIANT) == StoneBlock__Variant.STONE ? Item.byBlock(Blocks.COBBLESTONE) : Item.byBlock(Blocks.STONE);
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return ((StoneBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (StoneBlock__Variant var7 : StoneBlock__Variant.values()) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(VARIANT, StoneBlock__Variant.byId(var1));
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((StoneBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT);
    }
}

