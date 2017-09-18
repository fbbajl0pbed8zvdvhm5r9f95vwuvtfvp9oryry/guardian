package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public class SandBlock extends FallingBlock {
    public static final EnumProperty<SandBlock.SandType> sandType = EnumProperty.of("variant", SandBlock.SandType.class);

    public SandBlock() {
        this.setDefaultState(this.stateManager.getDefaultState().with(sandType, SandBlock.SandType.SAND));
    }

    @Override
    public int getMeta(BlockState state) {
        return state.get(sandType).getId();
    }

    @Override
    public void addStacksForDisplay(ItemGroup group, DefaultedList<ItemStack> stacks) {
        for (SandBlock.SandType sandType : SandBlock.SandType.values()) {
            stacks.add(new ItemStack(this, 1, sandType.getId()));
        }
    }

    @Override
    public MaterialColor getMaterialColor(BlockState state, BlockView view, BlockPos pos) {
        return state.get(sandType).getColor();
    }

    @Override
    public BlockState stateFromData(int data) {
        return this.getDefaultState().with(sandType, SandBlock.SandType.getById(data));
    }

    @Override
    public int getData(BlockState state) {
        return state.get(sandType).getId();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, sandType);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(BlockState state) {
        SandBlock.SandType sandType = state.get(SandBlock.sandType);
        return sandType.method_13318();
    }

    public enum SandType implements StringIdentifiable {
        SAND(0, "sand", "default", MaterialColor.SAND, -2370656),
        RED_SAND(1, "red_sand", "red", MaterialColor.ORANGE, -5679071);

        private static final SandBlock.SandType[] TYPES = new SandBlock.SandType[values().length];
        private final int id;
        private final String name;
        private final MaterialColor color;
        private final String translationKey;
        private final int field_14835;

        SandType(int i, String string, String string2, MaterialColor materialColor, int j) {
            this.id = i;
            this.name = string;
            this.color = materialColor;
            this.translationKey = string2;
            this.field_14835 = j;
        }

        @Environment(EnvType.CLIENT)
        public int method_13318() {
            return this.field_14835;
        }

        public int getId() {
            return this.id;
        }

        @Override
        public String toString() {
            return this.name;
        }

        public MaterialColor getColor() {
            return this.color;
        }

        public static SandBlock.SandType getById(int id) {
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
            for (SandBlock.SandType sandType : values()) {
                TYPES[sandType.getId()] = sandType;
            }
        }
    }
}

