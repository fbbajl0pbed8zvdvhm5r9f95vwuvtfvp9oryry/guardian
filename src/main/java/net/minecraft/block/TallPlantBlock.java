package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.world.color.GrassColors;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TallPlantBlock extends PlantBlock implements Fertilizable {
    public static final EnumProperty<TallPlantBlock.Type> TYPE = EnumProperty.of("type", TallPlantBlock.Type.class);
    protected static final Box SHAPE = new Box(0.099999994F, 0.0, 0.099999994F, 0.9F, 0.8F, 0.9F);

    protected TallPlantBlock() {
        super(Material.REPLACEABLE_PLANT);
        this.setDefaultState(this.stateDefinition.any().set(TYPE, TallPlantBlock.Type.DEAD_BUSH));
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        return GrassColors.getColor(0.5, 1.0);
    }

    @Override
    public boolean canSurvive(World world, BlockPos blockPos, BlockState blockState) {
        return this.canBePlacedOn(world.getBlockState(blockPos.down()).getBlock());
    }

    @Override
    public boolean canBeReplaced(World world, BlockPos blockPos) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(BlockState blockState) {
        if (blockState.getBlock() != this) {
            return super.getColor(blockState);
        }

        TallPlantBlock.Type type = blockState.get(TYPE);
        return type == TallPlantBlock.Type.DEAD_BUSH ? 16777215 : GrassColors.getColor(0.5, 1.0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView worldView, BlockPos blockPos, int i) {
        return worldView.getBiome(blockPos).getGrassColor(blockPos);
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return random.nextInt(8) == 0 ? Items.WHEAT_SEEDS : null;
    }

    @Override
    public int getDropCount(int i, Random random) {
        return 1 + random.nextInt(i * 2 + 1);
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, BlockEntity blockEntity, ItemStack itemStack
    ) {
        if (!world.isClient && itemStack != null && itemStack.getItem() == Items.SHEARS) {
            playerEntity.incrementStat(Stats.blockMined(Block.getId(this)));
            dropItem(world, blockPos, new ItemStack(Blocks.TALLGRASS, 1, blockState.get(TYPE).getId()));
        } else {
            super.afterMinedByPlayer(world, playerEntity, blockPos, blockState, blockEntity, itemStack);
        }
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(this, 1, blockState.getBlock().getMetadataFromState(blockState));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        for (int i = 1; i < 3; i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    public boolean canGrow(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        return blockState.get(TYPE) != TallPlantBlock.Type.DEAD_BUSH;
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        DoublePlantBlock.Variant variant = DoublePlantBlock.Variant.GRASS;
        if (blockState.get(TYPE) == TallPlantBlock.Type.FERN) {
            variant = DoublePlantBlock.Variant.FERN;
        }

        if (Blocks.DOUBLE_PLANT.canBePlaced(world, blockPos)) {
            Blocks.DOUBLE_PLANT.place(world, blockPos, variant, 2);
        }
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(TYPE, TallPlantBlock.Type.byId(i));
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(TYPE).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, TYPE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Block.OffsetType getOffsetType() {
        return Block.OffsetType.XYZ;
    }

    public enum Type implements StringSerializable {
        DEAD_BUSH(0, "dead_bush"),
        GRASS(1, "tall_grass"),
        FERN(2, "fern");

        private static final TallPlantBlock.Type[] BY_ID = new TallPlantBlock.Type[values().length];
        private final int id;
        private final String key;

        Type(int i, String string) {
            this.id = i;
            this.key = string;
        }

        public int getId() {
            return this.id;
        }

        @Override
        public String toString() {
            return this.key;
        }

        public static TallPlantBlock.Type byId(int i) {
            if (i < 0 || i >= BY_ID.length) {
                i = 0;
            }

            return BY_ID[i];
        }

        @Override
        public String serializeToString() {
            return this.key;
        }

        static {
            for (TallPlantBlock.Type type : values()) {
                BY_ID[type.getId()] = type;
            }
        }
    }
}

