package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.FlowerPotBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.locale.I18n;
import net.minecraft.stat.Stats;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class FlowerPotBlock extends BlockWithBlockEntity {
    public static final IntegerProperty LEGACY_DATA = IntegerProperty.of("legacy_data", 0, 15);
    public static final EnumProperty<FlowerPotBlock.Contents> CONTENTS = EnumProperty.of("contents", FlowerPotBlock.Contents.class);

    public FlowerPotBlock() {
        super(Material.DECORATION);
        this.setDefaultState(this.stateDefinition.any().set(CONTENTS, FlowerPotBlock.Contents.EMPTY).set(LEGACY_DATA, 0));
        this.resetShape();
    }

    @Override
    public String getName() {
        return I18n.translate("item.flowerPot.name");
    }

    @Override
    public void resetShape() {
        float f = 0.375F;
        float g = f / 2.0F;
        this.setShape(0.5F - g, 0.0F, 0.5F - g, 0.5F + g, f, 0.5F + g);
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView worldView, BlockPos blockPos, int i) {
        BlockEntity blockEntity = worldView.getBlockEntity(blockPos);
        if (blockEntity instanceof FlowerPotBlockEntity) {
            Item item = ((FlowerPotBlockEntity)blockEntity).getPlant();
            if (item instanceof BlockItem) {
                return Block.byItem(item).getColor(worldView, blockPos, i);
            }
        }

        return 16777215;
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        ItemStack itemStack,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (itemStack != null && itemStack.getItem() instanceof BlockItem) {
            FlowerPotBlockEntity flowerPotBlockEntity = this.getFlowerPotBlockEntity(world, blockPos);
            if (flowerPotBlockEntity == null) {
                return false;
            }

            if (flowerPotBlockEntity.getPlant() != null) {
                return false;
            }

            Block block = Block.byItem(itemStack.getItem());
            if (!this.isPottablePlant(block, itemStack.getMetadata())) {
                return false;
            }

            flowerPotBlockEntity.setPlant(itemStack.getItem(), itemStack.getMetadata());
            flowerPotBlockEntity.markDirty();
            world.notifyBlockChanged(blockPos);
            playerEntity.incrementStat(Stats.FLOWERS_POTTED);
            if (!playerEntity.abilities.creativeMode) {
                itemStack.size--;
            }

            return true;
        } else {
            return false;
        }
    }

    private boolean isPottablePlant(Block block, int i) {
        return block == Blocks.YELLOW_FLOWER
                || block == Blocks.RED_FLOWER
                || block == Blocks.CACTUS
                || block == Blocks.BROWN_MUSHROOM
                || block == Blocks.RED_MUSHROOM
                || block == Blocks.SAPLING
                || block == Blocks.DEADBUSH
            ? true
            : block == Blocks.TALLGRASS && i == TallPlantBlock.Type.FERN.getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World world, BlockPos blockPos) {
        FlowerPotBlockEntity flowerPotBlockEntity = this.getFlowerPotBlockEntity(world, blockPos);
        return flowerPotBlockEntity != null && flowerPotBlockEntity.getPlant() != null ? flowerPotBlockEntity.getPlant() : Items.FLOWER_POT;
    }

    @Override
    public int getPickItemMetadata(World world, BlockPos blockPos) {
        FlowerPotBlockEntity flowerPotBlockEntity = this.getFlowerPotBlockEntity(world, blockPos);
        return flowerPotBlockEntity != null && flowerPotBlockEntity.getPlant() != null ? flowerPotBlockEntity.getMetadata() : 0;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return super.canBePlaced(world, blockPos) && World.hasSolidTop(world, blockPos.down());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasPickItemMetadata() {
        return true;
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        if (!World.hasSolidTop(world, blockPos.down())) {
            this.dropItems(world, blockPos, blockState, 0);
            world.removeBlock(blockPos);
        }
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        FlowerPotBlockEntity flowerPotBlockEntity = this.getFlowerPotBlockEntity(world, blockPos);
        if (flowerPotBlockEntity != null && flowerPotBlockEntity.getPlant() != null) {
            dropItem(world, blockPos, new ItemStack(flowerPotBlockEntity.getPlant(), 1, flowerPotBlockEntity.getMetadata()));
        }

        super.onRemoved(world, blockPos, blockState);
    }

    @Override
    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        super.beforeMinedByPlayer(world, blockPos, blockState, playerEntity);
        if (playerEntity.abilities.creativeMode) {
            FlowerPotBlockEntity flowerPotBlockEntity = this.getFlowerPotBlockEntity(world, blockPos);
            if (flowerPotBlockEntity != null) {
                flowerPotBlockEntity.setPlant(null, 0);
            }
        }
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.FLOWER_POT;
    }

    private FlowerPotBlockEntity getFlowerPotBlockEntity(World world, BlockPos blockPos) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        return blockEntity instanceof FlowerPotBlockEntity ? (FlowerPotBlockEntity)blockEntity : null;
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        Block block = null;
        int j = 0;
        switch (i) {
            case 1:
                block = Blocks.RED_FLOWER;
                j = FlowerBlock.Type.POPPY.getId();
                break;
            case 2:
                block = Blocks.YELLOW_FLOWER;
                break;
            case 3:
                block = Blocks.SAPLING;
                j = PlanksBlock.Variant.OAK.getId();
                break;
            case 4:
                block = Blocks.SAPLING;
                j = PlanksBlock.Variant.SPRUCE.getId();
                break;
            case 5:
                block = Blocks.SAPLING;
                j = PlanksBlock.Variant.BIRCH.getId();
                break;
            case 6:
                block = Blocks.SAPLING;
                j = PlanksBlock.Variant.JUNGLE.getId();
                break;
            case 7:
                block = Blocks.RED_MUSHROOM;
                break;
            case 8:
                block = Blocks.BROWN_MUSHROOM;
                break;
            case 9:
                block = Blocks.CACTUS;
                break;
            case 10:
                block = Blocks.DEADBUSH;
                break;
            case 11:
                block = Blocks.TALLGRASS;
                j = TallPlantBlock.Type.FERN.getId();
                break;
            case 12:
                block = Blocks.SAPLING;
                j = PlanksBlock.Variant.ACACIA.getId();
                break;
            case 13:
                block = Blocks.SAPLING;
                j = PlanksBlock.Variant.DARK_OAK.getId();
        }

        return new FlowerPotBlockEntity(Item.byBlock(block), j);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, CONTENTS, LEGACY_DATA);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(LEGACY_DATA);
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        FlowerPotBlock.Contents contents = FlowerPotBlock.Contents.EMPTY;
        BlockEntity blockEntity = worldView.getBlockEntity(blockPos);
        if (blockEntity instanceof FlowerPotBlockEntity) {
            FlowerPotBlockEntity flowerPotBlockEntity = (FlowerPotBlockEntity)blockEntity;
            Item item = flowerPotBlockEntity.getPlant();
            if (item instanceof BlockItem) {
                int i = flowerPotBlockEntity.getMetadata();
                Block block = Block.byItem(item);
                if (block == Blocks.SAPLING) {
                    switch (PlanksBlock.Variant.byId(i)) {
                        case OAK:
                            contents = FlowerPotBlock.Contents.OAK_SAPLING;
                            break;
                        case SPRUCE:
                            contents = FlowerPotBlock.Contents.SPRUCE_SAPLING;
                            break;
                        case BIRCH:
                            contents = FlowerPotBlock.Contents.BIRCH_SAPLING;
                            break;
                        case JUNGLE:
                            contents = FlowerPotBlock.Contents.JUNGLE_SAPLING;
                            break;
                        case ACACIA:
                            contents = FlowerPotBlock.Contents.ACACIA_SAPLING;
                            break;
                        case DARK_OAK:
                            contents = FlowerPotBlock.Contents.DARK_OAK_SAPLING;
                            break;
                        default:
                            contents = FlowerPotBlock.Contents.EMPTY;
                    }
                } else if (block == Blocks.TALLGRASS) {
                    switch (i) {
                        case 0:
                            contents = FlowerPotBlock.Contents.DEAD_BUSH;
                            break;
                        case 2:
                            contents = FlowerPotBlock.Contents.FERN;
                            break;
                        default:
                            contents = FlowerPotBlock.Contents.EMPTY;
                    }
                } else if (block == Blocks.YELLOW_FLOWER) {
                    contents = FlowerPotBlock.Contents.DANDELION;
                } else if (block == Blocks.RED_FLOWER) {
                    switch (FlowerBlock.Type.byId(FlowerBlock.Group.RED, i)) {
                        case POPPY:
                            contents = FlowerPotBlock.Contents.POPPY;
                            break;
                        case BLUE_ORCHID:
                            contents = FlowerPotBlock.Contents.BLUE_ORCHID;
                            break;
                        case ALLIUM:
                            contents = FlowerPotBlock.Contents.ALLIUM;
                            break;
                        case HOUSTONIA:
                            contents = FlowerPotBlock.Contents.HOUSTONIA;
                            break;
                        case RED_TULIP:
                            contents = FlowerPotBlock.Contents.RED_TULIP;
                            break;
                        case ORANGE_TULIP:
                            contents = FlowerPotBlock.Contents.ORANGE_TULIP;
                            break;
                        case WHITE_TULIP:
                            contents = FlowerPotBlock.Contents.WHITE_TULIP;
                            break;
                        case PINK_TULIP:
                            contents = FlowerPotBlock.Contents.PINK_TULIP;
                            break;
                        case OXEY_DAISY:
                            contents = FlowerPotBlock.Contents.OXEYE_DAISY;
                            break;
                        default:
                            contents = FlowerPotBlock.Contents.EMPTY;
                    }
                } else if (block == Blocks.RED_MUSHROOM) {
                    contents = FlowerPotBlock.Contents.MUSHROOM_RED;
                } else if (block == Blocks.BROWN_MUSHROOM) {
                    contents = FlowerPotBlock.Contents.MUSHROOM_BROWN;
                } else if (block == Blocks.DEADBUSH) {
                    contents = FlowerPotBlock.Contents.DEAD_BUSH;
                } else if (block == Blocks.CACTUS) {
                    contents = FlowerPotBlock.Contents.CACTUS;
                }
            }
        }

        return blockState.set(CONTENTS, contents);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    public enum Contents implements StringSerializable {
        EMPTY("empty"),
        POPPY("rose"),
        BLUE_ORCHID("blue_orchid"),
        ALLIUM("allium"),
        HOUSTONIA("houstonia"),
        RED_TULIP("red_tulip"),
        ORANGE_TULIP("orange_tulip"),
        WHITE_TULIP("white_tulip"),
        PINK_TULIP("pink_tulip"),
        OXEYE_DAISY("oxeye_daisy"),
        DANDELION("dandelion"),
        OAK_SAPLING("oak_sapling"),
        SPRUCE_SAPLING("spruce_sapling"),
        BIRCH_SAPLING("birch_sapling"),
        JUNGLE_SAPLING("jungle_sapling"),
        ACACIA_SAPLING("acacia_sapling"),
        DARK_OAK_SAPLING("dark_oak_sapling"),
        MUSHROOM_RED("mushroom_red"),
        MUSHROOM_BROWN("mushroom_brown"),
        DEAD_BUSH("dead_bush"),
        FERN("fern"),
        CACTUS("cactus");

        private final String name;

        Contents(String string) {
            this.name = string;
        }

        @Override
        public String toString() {
            return this.name;
        }

        @Override
        public String serializeToString() {
            return this.name;
        }
    }
}

