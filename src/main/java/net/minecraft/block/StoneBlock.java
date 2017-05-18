package net.minecraft.block;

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
import net.minecraft.util.DefaultedList;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class StoneBlock extends Block {
    public static final EnumProperty<StoneBlock.Variant> VARIANT = EnumProperty.of("variant", StoneBlock.Variant.class);

    public StoneBlock() {
        super(Material.STONE);
        this.setDefaultState(this.stateDefinition.any().set(VARIANT, StoneBlock.Variant.STONE));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public String getName() {
        return I18n.translate(this.getTranslationKey() + "." + StoneBlock.Variant.STONE.getName() + ".name");
    }

    @Override
    public MapColor getMapColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.get(VARIANT).getColor();
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return blockState.get(VARIANT) == StoneBlock.Variant.STONE ? Item.byBlock(Blocks.COBBLESTONE) : Item.byBlock(Blocks.STONE);
    }

    @Override
    public int getDropItemMetadata(BlockState blockState) {
        return blockState.get(VARIANT).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        for (StoneBlock.Variant variant : StoneBlock.Variant.values()) {
            defaultedList.add(new ItemStack(this, 1, variant.getId()));
        }
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(VARIANT, StoneBlock.Variant.byId(i));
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
        STONE(0, MapColor.STONE, "stone", true),
        GRANITE(1, MapColor.DIRT, "granite", true),
        GRANITE_SMOOTH(2, MapColor.DIRT, "smooth_granite", "graniteSmooth", false),
        DIORITE(3, MapColor.QUARTZ, "diorite", true),
        DIORITE_SMOOTH(4, MapColor.QUARTZ, "smooth_diorite", "dioriteSmooth", false),
        ANDESITE(5, MapColor.STONE, "andesite", true),
        ANDESITE_SMOOTH(6, MapColor.STONE, "smooth_andesite", "andesiteSmooth", false);

        private static final StoneBlock.Variant[] BY_ID = new StoneBlock.Variant[values().length];
        private final int id;
        private final String key;
        private final String name;
        private final MapColor color;
        private final boolean replacable;

        Variant(int i, MapColor mapColor, String string, boolean bl) {
            this(i, mapColor, string, string, bl);
        }

        Variant(int i, MapColor mapColor, String string, String string2, boolean bl) {
            this.id = i;
            this.key = string;
            this.name = string2;
            this.color = mapColor;
            this.replacable = bl;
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

        public static StoneBlock.Variant byId(int i) {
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

        public boolean isReplacable() {
            return this.replacable;
        }

        static {
            for (StoneBlock.Variant variant : values()) {
                BY_ID[variant.getId()] = variant;
            }
        }
    }
}

