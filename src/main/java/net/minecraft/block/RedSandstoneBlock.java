package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.StringSerializable;

public class RedSandstoneBlock extends Block {
    public static final EnumProperty<RedSandstoneBlock.Type> TYPE = EnumProperty.of("type", RedSandstoneBlock.Type.class);

    public RedSandstoneBlock() {
        super(Material.STONE, SandBlock.Variant.RED_SAND.getColor());
        this.setDefaultState(this.stateDefinition.any().set(TYPE, RedSandstoneBlock.Type.DEFAULT));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getDropItemMetadata(BlockState blockState) {
        return blockState.get(TYPE).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        for (RedSandstoneBlock.Type type : RedSandstoneBlock.Type.values()) {
            defaultedList.add(new ItemStack(item, 1, type.getId()));
        }
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(TYPE, RedSandstoneBlock.Type.byId(i));
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(TYPE).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, TYPE);
    }

    public enum Type implements StringSerializable {
        DEFAULT(0, "red_sandstone", "default"),
        CHISELED(1, "chiseled_red_sandstone", "chiseled"),
        SMOOTH(2, "smooth_red_sandstone", "smooth");

        private static final RedSandstoneBlock.Type[] BY_ID = new RedSandstoneBlock.Type[values().length];
        private final int id;
        private final String name;
        private final String key;

        Type(int i, String string, String string2) {
            this.id = i;
            this.name = string;
            this.key = string2;
        }

        public int getId() {
            return this.id;
        }

        @Override
        public String toString() {
            return this.name;
        }

        public static RedSandstoneBlock.Type byId(int i) {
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
            return this.key;
        }

        static {
            for (RedSandstoneBlock.Type type : values()) {
                BY_ID[type.getId()] = type;
            }
        }
    }
}

