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
import net.minecraft.util.DefaultedList;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class StoneSlabBlock extends SlabBlock {
    public static final BooleanProperty SEAMLESS = BooleanProperty.of("seamless");
    public static final EnumProperty<StoneSlabBlock.Variant> VARIANT = EnumProperty.of("variant", StoneSlabBlock.Variant.class);

    public StoneSlabBlock() {
        super(Material.STONE);
        BlockState blockState = this.stateDefinition.any();
        if (this.isDouble()) {
            blockState = blockState.set(SEAMLESS, false);
        } else {
            blockState = blockState.set(HALF, SlabBlock.Half.BOTTOM);
        }

        this.setDefaultState(blockState.set(VARIANT, StoneSlabBlock.Variant.STONE));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Nullable
    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Item.byBlock(Blocks.STONE_SLAB);
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Blocks.STONE_SLAB, 1, blockState.get(VARIANT).getId());
    }

    @Override
    public String getName(int i) {
        return super.getTranslationKey() + "." + StoneSlabBlock.Variant.byId(i).getName();
    }

    @Override
    public Property<?> getVariantProperty() {
        return VARIANT;
    }

    @Override
    public Comparable<?> getVariant(ItemStack itemStack) {
        return StoneSlabBlock.Variant.byId(itemStack.getMetadata() & 7);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        if (item != Item.byBlock(Blocks.DOUBLE_STONE_SLAB)) {
            for (StoneSlabBlock.Variant variant : StoneSlabBlock.Variant.values()) {
                if (variant != StoneSlabBlock.Variant.WOOD) {
                    defaultedList.add(new ItemStack(item, 1, variant.getId()));
                }
            }
        }
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        BlockState blockState = this.defaultState().set(VARIANT, StoneSlabBlock.Variant.byId(i & 7));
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
    public int getDropItemMetadata(BlockState blockState) {
        return blockState.get(VARIANT).getId();
    }

    @Override
    public MapColor getMapColor(BlockState blockState) {
        return blockState.get(VARIANT).getColor();
    }

    public enum Variant implements StringSerializable {
        STONE(0, MapColor.STONE, "stone"),
        SAND(1, MapColor.SAND, "sandstone", "sand"),
        WOOD(2, MapColor.WOOD, "wood_old", "wood"),
        COBBLESTONE(3, MapColor.STONE, "cobblestone", "cobble"),
        BRICK(4, MapColor.RED, "brick"),
        SMOOTHBRICK(5, MapColor.STONE, "stone_brick", "smoothStoneBrick"),
        NETHERBRICK(6, MapColor.NETHER, "nether_brick", "netherBrick"),
        QUARTZ(7, MapColor.QUARTZ, "quartz");

        private static final StoneSlabBlock.Variant[] BY_ID = new StoneSlabBlock.Variant[values().length];
        private final int id;
        private final MapColor color;
        private final String key;
        private final String name;

        Variant(int i, MapColor mapColor, String string) {
            this(i, mapColor, string, string);
        }

        Variant(int i, MapColor mapColor, String string, String string2) {
            this.id = i;
            this.color = mapColor;
            this.key = string;
            this.name = string2;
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

        public static StoneSlabBlock.Variant byId(int i) {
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
            for (StoneSlabBlock.Variant variant : values()) {
                BY_ID[variant.getId()] = variant;
            }
        }
    }
}

