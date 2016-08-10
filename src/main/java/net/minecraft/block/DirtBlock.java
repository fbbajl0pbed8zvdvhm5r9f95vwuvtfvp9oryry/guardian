package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DirtBlock extends Block {
    public static final EnumProperty<DirtBlock.Variant> VARIANT = EnumProperty.of("variant", DirtBlock.Variant.class);
    public static final BooleanProperty SNOWY = BooleanProperty.of("snowy");

    protected DirtBlock() {
        super(Material.DIRT);
        this.setDefaultState(this.stateDefinition.any().set(VARIANT, DirtBlock.Variant.DIRT).set(SNOWY, false));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public MapColor getMapColor(BlockState blockState) {
        return blockState.get(VARIANT).getColor();
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        if (blockState.get(VARIANT) == DirtBlock.Variant.PODZOL) {
            Block block = worldView.getBlockState(blockPos.up()).getBlock();
            blockState = blockState.set(SNOWY, block == Blocks.SNOW || block == Blocks.SNOW_LAYER);
        }

        return blockState;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        defaultedList.add(new ItemStack(this, 1, DirtBlock.Variant.DIRT.getId()));
        defaultedList.add(new ItemStack(this, 1, DirtBlock.Variant.COARSE_DIRT.getId()));
        defaultedList.add(new ItemStack(this, 1, DirtBlock.Variant.PODZOL.getId()));
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(this, 1, blockState.get(VARIANT).getId());
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(VARIANT, DirtBlock.Variant.byId(i));
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(VARIANT).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT, SNOWY);
    }

    @Override
    public int getDropItemMetadata(BlockState blockState) {
        DirtBlock.Variant variant = blockState.get(VARIANT);
        if (variant == DirtBlock.Variant.PODZOL) {
            variant = DirtBlock.Variant.DIRT;
        }

        return variant.getId();
    }

    public enum Variant implements StringSerializable {
        DIRT(0, "dirt", "default", MapColor.DIRT),
        COARSE_DIRT(1, "coarse_dirt", "coarse", MapColor.DIRT),
        PODZOL(2, "podzol", MapColor.SPRUCE);

        private static final DirtBlock.Variant[] BY_ID = new DirtBlock.Variant[values().length];
        private final int id;
        private final String key;
        private final String name;
        private final MapColor color;

        Variant(int i, String string, MapColor mapColor) {
            this(i, string, string, mapColor);
        }

        Variant(int i, String string, String string2, MapColor mapColor) {
            this.id = i;
            this.key = string;
            this.name = string2;
            this.color = mapColor;
        }

        public int getId() {
            return this.id;
        }

        public String getName() {
            return this.name;
        }

        public MapColor getColor() {
            return this.color;
        }

        @Override
        public String toString() {
            return this.key;
        }

        public static DirtBlock.Variant byId(int i) {
            if (i < 0 || i >= BY_ID.length) {
                i = 0;
            }

            return BY_ID[i];
        }

        @Override
        public String serializeToString() {
            return this.key;
        }

        static {
            for (DirtBlock.Variant variant : values()) {
                BY_ID[variant.getId()] = variant;
            }
        }
    }
}

