package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.Property;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class WoodenSlabBlock extends SlabBlock {
    public static final EnumProperty<PlanksBlock.Variant> VARIANT = EnumProperty.of("variant", PlanksBlock.Variant.class);

    public WoodenSlabBlock() {
        super(Material.WOOD);
        BlockState blockState = this.stateDefinition.any();
        if (!this.isDouble()) {
            blockState = blockState.set(HALF, SlabBlock.Half.BOTTOM);
        }

        this.setDefaultState(blockState.set(VARIANT, PlanksBlock.Variant.OAK));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public MapColor getMapColor(BlockState blockState) {
        return blockState.get(VARIANT).getColor();
    }

    @Nullable
    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Item.byBlock(Blocks.WOODEN_SLAB);
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Blocks.WOODEN_SLAB, 1, blockState.get(VARIANT).getId());
    }

    @Override
    public String getName(int i) {
        return super.getTranslationKey() + "." + PlanksBlock.Variant.byId(i).getName();
    }

    @Override
    public Property<?> getVariantProperty() {
        return VARIANT;
    }

    @Override
    public Comparable<?> getVariant(ItemStack itemStack) {
        return PlanksBlock.Variant.byId(itemStack.getMetadata() & 7);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        if (item != Item.byBlock(Blocks.DOUBLE_WOODEN_SLAB)) {
            for (PlanksBlock.Variant variant : PlanksBlock.Variant.values()) {
                defaultedList.add(new ItemStack(item, 1, variant.getId()));
            }
        }
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        BlockState blockState = this.defaultState().set(VARIANT, PlanksBlock.Variant.byId(i & 7));
        if (!this.isDouble()) {
            blockState = blockState.set(HALF, (i & 8) == 0 ? SlabBlock.Half.BOTTOM : SlabBlock.Half.TOP);
        }

        return blockState;
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(VARIANT).getId();
        if (!this.isDouble() && blockState.get(HALF) == SlabBlock.Half.TOP) {
            i |= 8;
        }

        return i;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return this.isDouble() ? new StateDefinition(this, VARIANT) : new StateDefinition(this, HALF, VARIANT);
    }

    @Override
    public int getDropItemMetadata(BlockState blockState) {
        return blockState.get(VARIANT).getId();
    }
}

