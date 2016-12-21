package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Property;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class StoneSlabBlock extends SlabBlock {
    public static final BooleanProperty SEAMLESS = BooleanProperty.of("seamless");
    public static final EnumProperty<StoneSlabBlock.SlabType> VARIANT = EnumProperty.of("variant", StoneSlabBlock.SlabType.class);

    public StoneSlabBlock() {
        super(Material.STONE);
        BlockState blockState = this.stateManager.getDefaultState();
        if (this.isDoubleSlab()) {
            blockState = blockState.with(SEAMLESS, false);
        } else {
            blockState = blockState.with(HALF, SlabBlock.SlabType.BOTTOM);
        }

        this.setDefaultState(blockState.with(VARIANT, StoneSlabBlock.SlabType.STONE));
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public Item getDropItem(BlockState state, Random random, int id) {
        return Item.fromBlock(Blocks.STONE_SLAB);
    }

    @Override
    public ItemStack getItemStack(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Blocks.STONE_SLAB, 1, blockState.get(VARIANT).getId());
    }

    @Override
    public String getVariantTranslationKey(int slabType) {
        return super.getTranslationKey() + "." + StoneSlabBlock.SlabType.getById(slabType).getTranslationKey();
    }

    @Override
    public Property<?> getSlabProperty() {
        return VARIANT;
    }

    @Override
    public Comparable<?> method_11615(ItemStack itemStack) {
        return StoneSlabBlock.SlabType.getById(itemStack.getData() & 7);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void method_13700(Item item, ItemGroup itemGroup, DefaultedList<ItemStack> defaultedList) {
        if (item != Item.fromBlock(Blocks.DOUBLE_STONE_SLAB)) {
            for (StoneSlabBlock.SlabType slabType : StoneSlabBlock.SlabType.values()) {
                if (slabType != StoneSlabBlock.SlabType.WOOD) {
                    defaultedList.add(new ItemStack(item, 1, slabType.getId()));
                }
            }
        }
    }

    @Override
    public BlockState stateFromData(int data) {
        BlockState blockState = this.getDefaultState().with(VARIANT, StoneSlabBlock.SlabType.getById(data & 7));
        if (this.isDoubleSlab()) {
            blockState = blockState.with(SEAMLESS, (data & 8) != 0);
        } else {
            blockState = blockState.with(HALF, (data & 8) == 0 ? SlabBlock.SlabType.BOTTOM : SlabBlock.SlabType.TOP);
        }

        return blockState;
    }

    @Override
    public int getData(BlockState state) {
        int i = 0;
        i |= state.get(VARIANT).getId();
        if (this.isDoubleSlab()) {
            if (state.get(SEAMLESS)) {
                i |= 8;
            }
        } else if (state.get(HALF) == SlabBlock.SlabType.TOP) {
            i |= 8;
        }

        return i;
    }

    @Override
    protected StateManager appendProperties() {
        return this.isDoubleSlab() ? new StateManager(this, SEAMLESS, VARIANT) : new StateManager(this, HALF, VARIANT);
    }

    @Override
    public int getMeta(BlockState state) {
        return state.get(VARIANT).getId();
    }

    @Override
    public MaterialColor getMaterialColor(BlockState state) {
        return state.get(VARIANT).getMaterialColor();
    }

    public enum SlabType implements StringIdentifiable {
        STONE(0, MaterialColor.STONE, "stone"),
        SANDSTONE(1, MaterialColor.SAND, "sandstone", "sand"),
        WOOD(2, MaterialColor.WOOD, "wood_old", "wood"),
        COBBLESTONE(3, MaterialColor.STONE, "cobblestone", "cobble"),
        BRICK(4, MaterialColor.RED, "brick"),
        STONE_BRICK(5, MaterialColor.STONE, "stone_brick", "smoothStoneBrick"),
        NETHER_BRICK(6, MaterialColor.NETHER, "nether_brick", "netherBrick"),
        QUARTZ(7, MaterialColor.QUARTZ, "quartz");

        private static final StoneSlabBlock.SlabType[] TYPES = new StoneSlabBlock.SlabType[values().length];
        private final int id;
        private final MaterialColor color;
        private final String name;
        private final String translationKey;

        SlabType(int i, MaterialColor materialColor, String string) {
            this(i, materialColor, string, string);
        }

        SlabType(int i, MaterialColor materialColor, String string, String string2) {
            this.id = i;
            this.color = materialColor;
            this.name = string;
            this.translationKey = string2;
        }

        public int getId() {
            return this.id;
        }

        public MaterialColor getMaterialColor() {
            return this.color;
        }

        @Override
        public String toString() {
            return this.name;
        }

        public static StoneSlabBlock.SlabType getById(int id) {
            if (id < 0 || id >= TYPES.length) {
                id = 0;
            }

            return TYPES[id];
        }

        @Override
        public String asString() {
            return this.name;
        }

        public String getTranslationKey() {
            return this.translationKey;
        }

        static {
            for (StoneSlabBlock.SlabType slabType : values()) {
                TYPES[slabType.getId()] = slabType;
            }
        }
    }
}

