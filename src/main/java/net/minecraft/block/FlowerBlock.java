package net.minecraft.block;

import com.google.common.base.Predicate;
import com.google.common.collect.Collections2;
import com.google.common.collect.Lists;
import java.util.Collection;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.Property;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.WorldView;

public abstract class FlowerBlock extends PlantBlock {
    protected EnumProperty<FlowerBlock.Type> type;

    protected FlowerBlock() {
        this.setDefaultState(
            this.stateDefinition
                .any()
                .set(this.getTypeProperty(), this.getFlowerGroup() == FlowerBlock.Group.RED ? FlowerBlock.Type.POPPY : FlowerBlock.Type.DANDELION)
        );
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return super.getShape(blockState, worldView, blockPos).move(blockState.getOffset(worldView, blockPos));
    }

    @Override
    public int getDropItemMetadata(BlockState blockState) {
        return blockState.get(this.getTypeProperty()).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        for (FlowerBlock.Type type : FlowerBlock.Type.byGroup(this.getFlowerGroup())) {
            defaultedList.add(new ItemStack(item, 1, type.getId()));
        }
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(this.getTypeProperty(), FlowerBlock.Type.byId(this.getFlowerGroup(), i));
    }

    public abstract FlowerBlock.Group getFlowerGroup();

    public Property<FlowerBlock.Type> getTypeProperty() {
        if (this.type == null) {
            this.type = EnumProperty.of("type", FlowerBlock.Type.class, new Predicate<FlowerBlock.Type>() {
                public boolean apply(@Nullable FlowerBlock.Type type) {
                    return type.getGroup() == FlowerBlock.this.getFlowerGroup();
                }
            });
        }

        return this.type;
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(this.getTypeProperty()).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, this.getTypeProperty());
    }

    @Override
    public Block.OffsetType getOffsetType() {
        return Block.OffsetType.XZ;
    }

    public enum Group {
        YELLOW,
        RED;

        public FlowerBlock getBlock() {
            return this == YELLOW ? Blocks.YELLOW_FLOWER : Blocks.RED_FLOWER;
        }
    }

    public enum Type implements StringSerializable {
        DANDELION(FlowerBlock.Group.YELLOW, 0, "dandelion"),
        POPPY(FlowerBlock.Group.RED, 0, "poppy"),
        BLUE_ORCHID(FlowerBlock.Group.RED, 1, "blue_orchid", "blueOrchid"),
        ALLIUM(FlowerBlock.Group.RED, 2, "allium"),
        HOUSTONIA(FlowerBlock.Group.RED, 3, "houstonia"),
        RED_TULIP(FlowerBlock.Group.RED, 4, "red_tulip", "tulipRed"),
        ORANGE_TULIP(FlowerBlock.Group.RED, 5, "orange_tulip", "tulipOrange"),
        WHITE_TULIP(FlowerBlock.Group.RED, 6, "white_tulip", "tulipWhite"),
        PINK_TULIP(FlowerBlock.Group.RED, 7, "pink_tulip", "tulipPink"),
        OXEY_DAISY(FlowerBlock.Group.RED, 8, "oxeye_daisy", "oxeyeDaisy");

        private static final FlowerBlock.Type[][] BY_ID_PER_GROUP = new FlowerBlock.Type[FlowerBlock.Group.values().length][];
        private final FlowerBlock.Group group;
        private final int id;
        private final String key;
        private final String name;

        Type(FlowerBlock.Group group, int i, String string) {
            this(group, i, string, string);
        }

        Type(FlowerBlock.Group group, int i, String string, String string2) {
            this.group = group;
            this.id = i;
            this.key = string;
            this.name = string2;
        }

        public FlowerBlock.Group getGroup() {
            return this.group;
        }

        public int getId() {
            return this.id;
        }

        public static FlowerBlock.Type byId(FlowerBlock.Group group, int i) {
            FlowerBlock.Type[] types = BY_ID_PER_GROUP[group.ordinal()];
            if (i < 0 || i >= types.length) {
                i = 0;
            }

            return types[i];
        }

        @Environment(EnvType.CLIENT)
        public static FlowerBlock.Type[] byGroup(FlowerBlock.Group group) {
            return BY_ID_PER_GROUP[group.ordinal()];
        }

        @Override
        public String toString() {
            return this.key;
        }

        @Override
        public String serializeToString() {
            return this.key;
        }

        public String getName() {
            return this.name;
        }

        static {
            for (final FlowerBlock.Group group : FlowerBlock.Group.values()) {
                Collection<FlowerBlock.Type> collection = Collections2.filter(Lists.newArrayList(values()), new Predicate<FlowerBlock.Type>() {
                    public boolean apply(@Nullable FlowerBlock.Type type) {
                        return type.getGroup() == group;
                    }
                });
                BY_ID_PER_GROUP[group.ordinal()] = collection.toArray(new FlowerBlock.Type[collection.size()]);
            }
        }
    }
}

