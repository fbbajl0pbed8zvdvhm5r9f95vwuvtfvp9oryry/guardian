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

public class SandstoneBlock extends Block {
    public static final EnumProperty<SandstoneBlock.Type> TYPE = EnumProperty.of("type", SandstoneBlock.Type.class);

    public SandstoneBlock() {
        super(Material.STONE);
        this.setDefaultState(this.stateDefinition.any().set(TYPE, SandstoneBlock.Type.DEFAULT));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getDropItemMetadata(BlockState blockState) {
        return blockState.get(TYPE).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        for (SandstoneBlock.Type type : SandstoneBlock.Type.values()) {
            defaultedList.add(new ItemStack(this, 1, type.getId()));
        }
    }

    @Override
    public MapColor getMapColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return MapColor.SAND;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(TYPE, SandstoneBlock.Type.byId(i));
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
        DEFAULT(0, "sandstone", "default"),
        CHISELED(1, "chiseled_sandstone", "chiseled"),
        SMOOTH(2, "smooth_sandstone", "smooth");

        private static final SandstoneBlock.Type[] BY_ID = new SandstoneBlock.Type[values().length];
        private final int id;
        private final String key;
        private final String name;

        Type(int i, String string, String string2) {
            this.id = i;
            this.key = string;
            this.name = string2;
        }

        public int getId() {
            return this.id;
        }

        @Override
        public String toString() {
            return this.key;
        }

        public static SandstoneBlock.Type byId(int i) {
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
            for (SandstoneBlock.Type type : values()) {
                BY_ID[type.getId()] = type;
            }
        }
    }
}

