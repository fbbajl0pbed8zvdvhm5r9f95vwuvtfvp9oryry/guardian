package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.collection.DefaultedList;

public class SandstoneBlock extends Block {
    public static final EnumProperty<SandstoneBlock.SandstoneType> VARIANT = EnumProperty.of("type", SandstoneBlock.SandstoneType.class);

    public SandstoneBlock() {
        super(Material.STONE);
        this.setDefaultState(this.stateManager.getDefaultState().with(VARIANT, SandstoneBlock.SandstoneType.DEFAULT));
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int getMeta(BlockState state) {
        return state.get(VARIANT).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void method_13700(Item item, ItemGroup itemGroup, DefaultedList<ItemStack> defaultedList) {
        for (SandstoneBlock.SandstoneType sandstoneType : SandstoneBlock.SandstoneType.values()) {
            defaultedList.add(new ItemStack(item, 1, sandstoneType.getId()));
        }
    }

    @Override
    public MaterialColor getMaterialColor(BlockState state) {
        return MaterialColor.SAND;
    }

    @Override
    public BlockState stateFromData(int data) {
        return this.getDefaultState().with(VARIANT, SandstoneBlock.SandstoneType.getById(data));
    }

    @Override
    public int getData(BlockState state) {
        return state.get(VARIANT).getId();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, VARIANT);
    }

    public enum SandstoneType implements StringIdentifiable {
        DEFAULT(0, "sandstone", "default"),
        CHISELED(1, "chiseled_sandstone", "chiseled"),
        SMOOTH(2, "smooth_sandstone", "smooth");

        private static final SandstoneBlock.SandstoneType[] TYPES = new SandstoneBlock.SandstoneType[values().length];
        private final int id;
        private final String name;
        private final String stateName;

        SandstoneType(int i, String string, String string2) {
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

        public static SandstoneBlock.SandstoneType getById(int id) {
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
            for (SandstoneBlock.SandstoneType sandstoneType : values()) {
                TYPES[sandstoneType.getId()] = sandstoneType;
            }
        }
    }
}

