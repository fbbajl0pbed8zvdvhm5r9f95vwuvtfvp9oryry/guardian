package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.collection.DefaultedList;

public class RedSandstoneBlock extends Block {
    public static final EnumProperty<RedSandstoneBlock.RedSandstoneType> TYPE = EnumProperty.of("type", RedSandstoneBlock.RedSandstoneType.class);

    public RedSandstoneBlock() {
        super(Material.STONE, SandBlock.SandType.RED_SAND.getColor());
        this.setDefaultState(this.stateManager.getDefaultState().with(TYPE, RedSandstoneBlock.RedSandstoneType.DEFAULT));
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int getMeta(BlockState state) {
        return state.get(TYPE).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void method_13700(Item item, ItemGroup itemGroup, DefaultedList<ItemStack> defaultedList) {
        for (RedSandstoneBlock.RedSandstoneType redSandstoneType : RedSandstoneBlock.RedSandstoneType.values()) {
            defaultedList.add(new ItemStack(item, 1, redSandstoneType.getId()));
        }
    }

    @Override
    public BlockState stateFromData(int data) {
        return this.getDefaultState().with(TYPE, RedSandstoneBlock.RedSandstoneType.getById(data));
    }

    @Override
    public int getData(BlockState state) {
        return state.get(TYPE).getId();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, TYPE);
    }

    public enum RedSandstoneType implements StringIdentifiable {
        DEFAULT(0, "red_sandstone", "default"),
        CHISELED(1, "chiseled_red_sandstone", "chiseled"),
        SMOOTH(2, "smooth_red_sandstone", "smooth");

        private static final RedSandstoneBlock.RedSandstoneType[] TYPES = new RedSandstoneBlock.RedSandstoneType[values().length];
        private final int id;
        private final String name;
        private final String stateName;

        RedSandstoneType(int i, String string, String string2) {
            this.id = i;
            this.name = string;
            this.stateName = string2;
        }

        public int getId() {
            return this.id;
        }

        @Override
        public String toString() {
            return this.name;
        }

        public static RedSandstoneBlock.RedSandstoneType getById(int id) {
            if (id < 0 || id >= TYPES.length) {
                id = 0;
            }

            return TYPES[id];
        }

        @Override
        public String asString() {
            return this.name;
        }

        public String getBlockStateName() {
            return this.stateName;
        }

        static {
            for (RedSandstoneBlock.RedSandstoneType redSandstoneType : values()) {
                TYPES[redSandstoneType.getId()] = redSandstoneType;
            }
        }
    }
}

