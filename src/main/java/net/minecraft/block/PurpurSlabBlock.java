package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.Property;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class PurpurSlabBlock extends SlabBlock {
    public static final EnumProperty<PurpurSlabBlock.Variant> VARIANT = EnumProperty.of("variant", PurpurSlabBlock.Variant.class);

    public PurpurSlabBlock() {
        super(Material.STONE, MapColor.MAGENTA);
        BlockState blockState = this.stateDefinition.any();
        if (!this.isDouble()) {
            blockState = blockState.set(HALF, SlabBlock.Half.BOTTOM);
        }

        this.setDefaultState(blockState.set(VARIANT, PurpurSlabBlock.Variant.DEFAULT));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Nullable
    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Item.byBlock(Blocks.PURPUR_SLAB);
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Blocks.PURPUR_SLAB);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        BlockState blockState = this.defaultState().set(VARIANT, PurpurSlabBlock.Variant.DEFAULT);
        if (!this.isDouble()) {
            blockState = blockState.set(HALF, (i & 8) == 0 ? SlabBlock.Half.BOTTOM : SlabBlock.Half.TOP);
        }

        return blockState;
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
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
    public String getName(int i) {
        return super.getTranslationKey();
    }

    @Override
    public Property<?> getVariantProperty() {
        return VARIANT;
    }

    @Override
    public Comparable<?> getVariant(ItemStack itemStack) {
        return PurpurSlabBlock.Variant.DEFAULT;
    }

    public static class Double extends PurpurSlabBlock {
        @Override
        public boolean isDouble() {
            return true;
        }
    }

    public static class Single extends PurpurSlabBlock {
        @Override
        public boolean isDouble() {
            return false;
        }
    }

    public enum Variant implements StringSerializable {
        DEFAULT;

        @Override
        public String serializeToString() {
            return "default";
        }
    }
}

