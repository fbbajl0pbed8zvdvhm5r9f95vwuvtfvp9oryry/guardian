package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.world.color.BiomeColors;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DoublePlantBlock extends PlantBlock implements Fertilizable {
    public static final EnumProperty<DoublePlantBlock.Variant> VARIANT = EnumProperty.of("variant", DoublePlantBlock.Variant.class);
    public static final EnumProperty<DoublePlantBlock.Half> HALF = EnumProperty.of("half", DoublePlantBlock.Half.class);
    public static final EnumProperty<Direction> FACING = HorizontalFacingBlock.FACING;

    public DoublePlantBlock() {
        super(Material.REPLACEABLE_PLANT);
        this.setDefaultState(
            this.stateDefinition.any().set(VARIANT, DoublePlantBlock.Variant.SUNFLOWER).set(HALF, DoublePlantBlock.Half.LOWER).set(FACING, Direction.NORTH)
        );
        this.setStrength(0.0F);
        this.setSounds(BlockSounds.GRASS);
        this.setKey("doublePlant");
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return FULL_BLOCK_SHAPE;
    }

    @Environment(EnvType.CLIENT)
    public DoublePlantBlock.Variant getVariant(WorldView worldView, BlockPos blockPos) {
        return this.getVariant(worldView, blockPos, worldView.getBlockState(blockPos));
    }

    private DoublePlantBlock.Variant getVariant(WorldView worldView, BlockPos blockPos, BlockState blockState) {
        if (blockState.getBlock() == this) {
            blockState = blockState.resolveVirtualProperties(worldView, blockPos);
            return blockState.get(VARIANT);
        } else {
            return DoublePlantBlock.Variant.FERN;
        }
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return super.canBePlaced(world, blockPos) && world.isAir(blockPos.up());
    }

    @Override
    public boolean canBeReplaced(WorldView worldView, BlockPos blockPos) {
        BlockState blockState = worldView.getBlockState(blockPos);
        if (blockState.getBlock() != this) {
            return true;
        }

        DoublePlantBlock.Variant variant = blockState.resolveVirtualProperties(worldView, blockPos).get(VARIANT);
        return variant == DoublePlantBlock.Variant.FERN || variant == DoublePlantBlock.Variant.GRASS;
    }

    @Override
    protected void canSurviveOrBreak(World world, BlockPos blockPos, BlockState blockState) {
        if (!this.canSurvive(world, blockPos, blockState)) {
            boolean bl = blockState.get(HALF) == DoublePlantBlock.Half.UPPER;
            BlockPos blockPos2 = bl ? blockPos : blockPos.up();
            BlockPos blockPos3 = bl ? blockPos.down() : blockPos;
            Block block = bl ? this : world.getBlockState(blockPos2).getBlock();
            Block block2 = bl ? world.getBlockState(blockPos3).getBlock() : this;
            if (block == this) {
                world.setBlockState(blockPos2, Blocks.AIR.defaultState(), 2);
            }

            if (block2 == this) {
                world.setBlockState(blockPos3, Blocks.AIR.defaultState(), 3);
                if (!bl) {
                    this.dropItems(world, blockPos3, blockState, 0);
                }
            }
        }
    }

    @Override
    public boolean canSurvive(World world, BlockPos blockPos, BlockState blockState) {
        if (blockState.get(HALF) == DoublePlantBlock.Half.UPPER) {
            return world.getBlockState(blockPos.down()).getBlock() == this;
        }

        BlockState blockState2 = world.getBlockState(blockPos.up());
        return blockState2.getBlock() == this && super.canSurvive(world, blockPos, blockState2);
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        if (blockState.get(HALF) == DoublePlantBlock.Half.UPPER) {
            return null;
        } else {
            DoublePlantBlock.Variant variant = blockState.get(VARIANT);
            if (variant == DoublePlantBlock.Variant.FERN) {
                return null;
            } else if (variant == DoublePlantBlock.Variant.GRASS) {
                return random.nextInt(8) == 0 ? Items.WHEAT_SEEDS : null;
            } else {
                return Item.byBlock(this);
            }
        }
    }

    @Override
    public int getDropItemMetadata(BlockState blockState) {
        return blockState.get(HALF) != DoublePlantBlock.Half.UPPER && blockState.get(VARIANT) != DoublePlantBlock.Variant.GRASS
            ? blockState.get(VARIANT).getId()
            : 0;
    }

    public void place(World world, BlockPos blockPos, DoublePlantBlock.Variant variant, int i) {
        world.setBlockState(blockPos, this.defaultState().set(HALF, DoublePlantBlock.Half.LOWER).set(VARIANT, variant), i);
        world.setBlockState(blockPos.up(), this.defaultState().set(HALF, DoublePlantBlock.Half.UPPER), i);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView worldView, BlockPos blockPos, int i) {
        DoublePlantBlock.Variant variant = this.getVariant(worldView, blockPos);
        return variant != DoublePlantBlock.Variant.GRASS && variant != DoublePlantBlock.Variant.FERN
            ? 16777215
            : BiomeColors.getGrassColor(worldView, blockPos);
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        world.setBlockState(blockPos.up(), this.defaultState().set(HALF, DoublePlantBlock.Half.UPPER), 2);
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, BlockEntity blockEntity, ItemStack itemStack
    ) {
        if (world.isClient
            || itemStack == null
            || itemStack.getItem() != Items.SHEARS
            || blockState.get(HALF) != DoublePlantBlock.Half.LOWER
            || !this.onMinedByPlayer(world, blockPos, blockState, playerEntity)) {
            super.afterMinedByPlayer(world, playerEntity, blockPos, blockState, blockEntity, itemStack);
        }
    }

    @Override
    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        if (blockState.get(HALF) == DoublePlantBlock.Half.UPPER) {
            if (world.getBlockState(blockPos.down()).getBlock() == this) {
                if (!playerEntity.abilities.creativeMode) {
                    BlockState blockState2 = world.getBlockState(blockPos.down());
                    DoublePlantBlock.Variant variant = blockState2.get(VARIANT);
                    if (variant != DoublePlantBlock.Variant.FERN && variant != DoublePlantBlock.Variant.GRASS) {
                        world.breakBlock(blockPos.down(), true);
                    } else if (!world.isClient) {
                        if (playerEntity.getItemInMainHand() != null && playerEntity.getItemInMainHand().getItem() == Items.SHEARS) {
                            this.onMinedByPlayer(world, blockPos, blockState2, playerEntity);
                            world.removeBlock(blockPos.down());
                        } else {
                            world.breakBlock(blockPos.down(), true);
                        }
                    } else {
                        world.removeBlock(blockPos.down());
                    }
                } else {
                    world.removeBlock(blockPos.down());
                }
            }
        } else if (world.getBlockState(blockPos.up()).getBlock() == this) {
            world.setBlockState(blockPos.up(), Blocks.AIR.defaultState(), 2);
        }

        super.beforeMinedByPlayer(world, blockPos, blockState, playerEntity);
    }

    private boolean onMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        DoublePlantBlock.Variant variant = blockState.get(VARIANT);
        if (variant != DoublePlantBlock.Variant.FERN && variant != DoublePlantBlock.Variant.GRASS) {
            return false;
        }

        playerEntity.incrementStat(Stats.blockMined(Block.getId(this)));
        int i = (variant == DoublePlantBlock.Variant.GRASS ? TallPlantBlock.Type.GRASS : TallPlantBlock.Type.FERN).getId();
        dropItem(world, blockPos, new ItemStack(Blocks.TALLGRASS, 2, i));
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        for (DoublePlantBlock.Variant variant : DoublePlantBlock.Variant.values()) {
            list.add(new ItemStack(item, 1, variant.getId()));
        }
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(this, 1, this.getVariant(world, blockPos, blockState).getId());
    }

    @Override
    public boolean canGrow(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        DoublePlantBlock.Variant variant = this.getVariant(world, blockPos, blockState);
        return variant != DoublePlantBlock.Variant.GRASS && variant != DoublePlantBlock.Variant.FERN;
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        dropItem(world, blockPos, new ItemStack(this, 1, this.getVariant(world, blockPos, blockState).getId()));
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return (i & 8) > 0
            ? this.defaultState().set(HALF, DoublePlantBlock.Half.UPPER)
            : this.defaultState().set(HALF, DoublePlantBlock.Half.LOWER).set(VARIANT, DoublePlantBlock.Variant.byId(i & 7));
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        if (blockState.get(HALF) == DoublePlantBlock.Half.UPPER) {
            BlockState blockState2 = worldView.getBlockState(blockPos.down());
            if (blockState2.getBlock() == this) {
                blockState = blockState.set(VARIANT, blockState2.get(VARIANT));
            }
        }

        return blockState;
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(HALF) == DoublePlantBlock.Half.UPPER ? 8 | blockState.get(FACING).getIdHorizontal() : blockState.get(VARIANT).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, HALF, VARIANT, FACING);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Block.OffsetType getOffsetType() {
        return Block.OffsetType.XZ;
    }

    public enum Half implements StringSerializable {
        UPPER,
        LOWER;

        @Override
        public String toString() {
            return this.serializeToString();
        }

        @Override
        public String serializeToString() {
            return this == UPPER ? "upper" : "lower";
        }
    }

    public enum Variant implements StringSerializable {
        SUNFLOWER(0, "sunflower"),
        SYRINGA(1, "syringa"),
        GRASS(2, "double_grass", "grass"),
        FERN(3, "double_fern", "fern"),
        ROSE(4, "double_rose", "rose"),
        PAEONIA(5, "paeonia");

        private static final DoublePlantBlock.Variant[] BY_ID = new DoublePlantBlock.Variant[values().length];
        private final int id;
        private final String key;
        private final String name;

        Variant(int i, String string) {
            this(i, string, string);
        }

        Variant(int i, String string, String string2) {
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

        public static DoublePlantBlock.Variant byId(int i) {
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
            for (DoublePlantBlock.Variant variant : values()) {
                BY_ID[variant.getId()] = variant;
            }
        }
    }
}

