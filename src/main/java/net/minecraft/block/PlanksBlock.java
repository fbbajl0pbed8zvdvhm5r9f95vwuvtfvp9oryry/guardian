package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class PlanksBlock extends Block {
    public static final EnumProperty<PlanksBlock.Variant> VARIANT = EnumProperty.of("variant", PlanksBlock.Variant.class);

    public PlanksBlock() {
        super(Material.WOOD);
        this.setDefaultState(this.stateDefinition.any().set(VARIANT, PlanksBlock.Variant.OAK));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getDropItemMetadata(BlockState blockState) {
        return blockState.get(VARIANT).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        for (PlanksBlock.Variant variant : PlanksBlock.Variant.values()) {
            defaultedList.add(new ItemStack(this, 1, variant.getId()));
        }
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(VARIANT, PlanksBlock.Variant.byId(i));
    }

    @Override
    public MapColor getMapColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.get(VARIANT).getColor();
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(VARIANT).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT);
    }

    public enum Variant implements StringSerializable {
        OAK(0, "oak", MapColor.WOOD),
        SPRUCE(1, "spruce", MapColor.SPRUCE),
        BIRCH(2, "birch", MapColor.SAND),
        JUNGLE(3, "jungle", MapColor.DIRT),
        ACACIA(4, "acacia", MapColor.ORANGE),
        DARK_OAK(5, "dark_oak", "big_oak", MapColor.BROWN);

        private static final PlanksBlock.Variant[] BY_ID = new PlanksBlock.Variant[values().length];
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

        public MapColor getColor() {
            return this.color;
        }

        @Override
        public String toString() {
            return this.key;
        }

        public static PlanksBlock.Variant byId(int i) {
            if (i < 0 || i >= BY_ID.length) {
                i = 0;
            }

            return BY_ID[i];
        }

        @Override
        public String serializeToString() {
            return this.key;
        }

        public String getName() {
            return this.name;
        }

        static {
            for (PlanksBlock.Variant variant : values()) {
                BY_ID[variant.getId()] = variant;
            }
        }
    }
}

