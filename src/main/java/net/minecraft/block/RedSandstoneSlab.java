package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.Property;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class RedSandstoneSlab extends SlabBlock {
    public static final BooleanProperty SEAMLESS = BooleanProperty.of("seamless");
    public static final EnumProperty<RedSandstoneSlab.Variant> VARIANT = EnumProperty.of("variant", RedSandstoneSlab.Variant.class);

    public RedSandstoneSlab() {
        super(Material.STONE);
        BlockState blockState = this.stateDefinition.any();
        if (this.isDouble()) {
            blockState = blockState.set(SEAMLESS, false);
        } else {
            blockState = blockState.set(HALF, SlabBlock.Half.BOTTOM);
        }

        this.setDefaultState(blockState.set(VARIANT, RedSandstoneSlab.Variant.RED_SANDSTONE));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public String getName() {
        return I18n.translate(this.getTranslationKey() + ".red_sandstone.name");
    }

    @Nullable
    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Item.byBlock(Blocks.RED_SANDSTONE_SLAB);
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Blocks.RED_SANDSTONE_SLAB, 1, blockState.get(VARIANT).getId());
    }

    @Override
    public String getName(int i) {
        return super.getTranslationKey() + "." + RedSandstoneSlab.Variant.byId(i).getKey();
    }

    @Override
    public Property<?> getVariantProperty() {
        return VARIANT;
    }

    @Override
    public Comparable<?> getVariant(ItemStack itemStack) {
        return RedSandstoneSlab.Variant.byId(itemStack.getMetadata() & 7);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        if (item != Item.byBlock(Blocks.DOUBLE_RED_SANDSTONE_SLAB)) {
            for (RedSandstoneSlab.Variant variant : RedSandstoneSlab.Variant.values()) {
                defaultedList.add(new ItemStack(item, 1, variant.getId()));
            }
        }
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        BlockState blockState = this.defaultState().set(VARIANT, RedSandstoneSlab.Variant.byId(i & 7));
        if (this.isDouble()) {
            blockState = blockState.set(SEAMLESS, (i & 8) != 0);
        } else {
            blockState = blockState.set(HALF, (i & 8) == 0 ? SlabBlock.Half.BOTTOM : SlabBlock.Half.TOP);
        }

        return blockState;
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(VARIANT).getId();
        if (this.isDouble()) {
            if (blockState.get(SEAMLESS)) {
                i |= 8;
            }
        } else if (blockState.get(HALF) == SlabBlock.Half.TOP) {
            i |= 8;
        }

        return i;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return this.isDouble() ? new StateDefinition(this, SEAMLESS, VARIANT) : new StateDefinition(this, HALF, VARIANT);
    }

    @Override
    public MapColor getMapColor(BlockState blockState) {
        return blockState.get(VARIANT).getColor();
    }

    @Override
    public int getDropItemMetadata(BlockState blockState) {
        return blockState.get(VARIANT).getId();
    }

    public enum Variant implements StringSerializable {
        RED_SANDSTONE(0, "red_sandstone", SandBlock.Variant.RED_SAND.getColor());

        private static final RedSandstoneSlab.Variant[] BY_ID = new RedSandstoneSlab.Variant[values().length];
        private final int id;
        private final String name;
        private final MapColor color;

        Variant(int i, String string, MapColor mapColor) {
            this.id = i;
            this.name = string;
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
            return this.name;
        }

        public static RedSandstoneSlab.Variant byId(int i) {
            if (i < 0 || i >= BY_ID.length) {
                i = 0;
            }

            return BY_ID[i];
        }

        @Override
        public String serializeToString() {
            return this.name;
        }

        public String getKey() {
            return this.name;
        }

        static {
            for (RedSandstoneSlab.Variant variant : values()) {
                BY_ID[variant.getId()] = variant;
            }
        }
    }
}

