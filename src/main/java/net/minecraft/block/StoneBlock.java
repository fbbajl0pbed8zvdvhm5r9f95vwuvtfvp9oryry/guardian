package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class StoneBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "stone", "granite", "granite_smooth", "diorite", "diorite_smooth", "andesite", "andesite_smooth"
    );
    public static final EnumProperty VARIANT = EnumProperty.of("variant", StoneBlock__Variant.class);

    public StoneBlock() {
        super(Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelDefinitions() {
        return MODEL_VARIANTS;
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
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(VARIANT, StoneBlock__Variant.byId(var3));
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((StoneBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getItemModelDefinitions(String var1) {
        return Lists.newArrayList("stone", "granite", "granite_smooth", "diorite", "diorite_smooth", "andesite", "andesite_smooth");
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT);
    }
}

