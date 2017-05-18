package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class SandBlock extends FallingBlock {
    public static final EnumProperty<SandBlock.Variant> VARIANT = EnumProperty.of("variant", SandBlock.Variant.class);

    public SandBlock() {
        this.setDefaultState(this.stateDefinition.any().set(VARIANT, SandBlock.Variant.SAND));
    }

    @Override
    public int getDropItemMetadata(BlockState blockState) {
        return blockState.get(VARIANT).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        for (SandBlock.Variant variant : SandBlock.Variant.values()) {
            defaultedList.add(new ItemStack(this, 1, variant.getId()));
        }
    }

    @Override
    public MapColor getMapColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.get(VARIANT).getColor();
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(VARIANT, SandBlock.Variant.byId(i));
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(VARIANT).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getParticleColor(BlockState blockState) {
        SandBlock.Variant variant = blockState.get(VARIANT);
        return variant.getParticleColor();
    }

    public enum Variant implements StringSerializable {
        SAND(0, "sand", "default", MapColor.SAND, -2370656),
        RED_SAND(1, "red_sand", "red", MapColor.ORANGE, -5679071);

        private static final SandBlock.Variant[] BY_ID = new SandBlock.Variant[values().length];
        private final int id;
        private final String key;
        private final MapColor color;
        private final String name;
        private final int particleColor;

        Variant(int i, String string, String string2, MapColor mapColor, int j) {
            this.id = i;
            this.key = string;
            this.color = mapColor;
            this.name = string2;
            this.particleColor = j;
        }

        @Environment(EnvType.CLIENT)
        public int getParticleColor() {
            return this.particleColor;
        }

        public int getId() {
            return this.id;
        }

        @Override
        public String toString() {
            return this.key;
        }

        public MapColor getColor() {
            return this.color;
        }

        public static SandBlock.Variant byId(int i) {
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
            for (SandBlock.Variant variant : values()) {
                BY_ID[variant.getId()] = variant;
            }
        }
    }
}

