package net.minecraft.block;

import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.shape.BooleanOp;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BannerItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.DyeableArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class CauldronBlock extends Block {
    public static final IntegerProperty LEVEL = net.minecraft.state.property.Properties.LEVEL_3;
    protected static final VoxelShape INSIDE_SHAPE = Block.block(2.0, 4.0, 2.0, 14.0, 16.0, 14.0);
    protected static final VoxelShape SHAPE = VoxelShapes.join(VoxelShapes.block(), INSIDE_SHAPE, BooleanOp.ONLY_FIRST);

    public CauldronBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(LEVEL, 0));
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public boolean hasAmbientOcclusion(BlockState blockState) {
        return false;
    }

    @Override
    public VoxelShape getInteractionShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return INSIDE_SHAPE;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public void onEntityCollision(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
        int i = blockState.get(LEVEL);
        float f = blockPos.getY() + (6.0F + 3 * i) / 16.0F;
        if (!world.isClient && entity.isOnFire() && i > 0 && entity.getShape().minY <= f) {
            entity.extinguish();
            this.setLevel(world, blockPos, blockState, i - 1);
        }
    }

    @Override
    public boolean use(
        BlockState blockState,
        World world,
        BlockPos blockPos,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (itemStack.isEmpty()) {
            return true;
        }

        int i = blockState.get(LEVEL);
        Item item = itemStack.getItem();
        if (item == Items.WATER_BUCKET) {
            if (i < 3 && !world.isClient) {
                if (!playerEntity.abilities.creativeMode) {
                    playerEntity.setItemInHand(interactionHand, new ItemStack(Items.BUCKET));
                }

                playerEntity.incrementStat(Stats.CAULDRONS_FILLED);
                this.setLevel(world, blockPos, blockState, 3);
                world.playSound(null, blockPos, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }

            return true;
        } else if (item == Items.BUCKET) {
            if (i == 3 && !world.isClient) {
                if (!playerEntity.abilities.creativeMode) {
                    itemStack.decrease(1);
                    if (itemStack.isEmpty()) {
                        playerEntity.setItemInHand(interactionHand, new ItemStack(Items.WATER_BUCKET));
                    } else if (!playerEntity.inventory.addItem(new ItemStack(Items.WATER_BUCKET))) {
                        playerEntity.dropItem(new ItemStack(Items.WATER_BUCKET), false);
                    }
                }

                playerEntity.incrementStat(Stats.CAULDRONS_USED);
                this.setLevel(world, blockPos, blockState, 0);
                world.playSound(null, blockPos, SoundEvents.ITEM_BUCKET_FILL, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }

            return true;
        } else if (item == Items.GLASS_BOTTLE) {
            if (i > 0 && !world.isClient) {
                if (!playerEntity.abilities.creativeMode) {
                    ItemStack itemStack2 = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER);
                    playerEntity.incrementStat(Stats.CAULDRONS_USED);
                    itemStack.decrease(1);
                    if (itemStack.isEmpty()) {
                        playerEntity.setItemInHand(interactionHand, itemStack2);
                    } else if (!playerEntity.inventory.addItem(itemStack2)) {
                        playerEntity.dropItem(itemStack2, false);
                    } else if (playerEntity instanceof ServerPlayerEntity) {
                        ((ServerPlayerEntity)playerEntity).setMenu(playerEntity.playerMenu);
                    }
                }

                world.playSound(null, blockPos, SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.BLOCKS, 1.0F, 1.0F);
                this.setLevel(world, blockPos, blockState, i - 1);
            }

            return true;
        } else if (item == Items.POTION && PotionUtils.getPotion(itemStack) == Potions.WATER) {
            if (i < 3 && !world.isClient) {
                if (!playerEntity.abilities.creativeMode) {
                    ItemStack itemStack3 = new ItemStack(Items.GLASS_BOTTLE);
                    playerEntity.incrementStat(Stats.CAULDRONS_USED);
                    playerEntity.setItemInHand(interactionHand, itemStack3);
                    if (playerEntity instanceof ServerPlayerEntity) {
                        ((ServerPlayerEntity)playerEntity).setMenu(playerEntity.playerMenu);
                    }
                }

                world.playSound(null, blockPos, SoundEvents.ITEM_BOTTLE_EMPTY, SoundCategory.BLOCKS, 1.0F, 1.0F);
                this.setLevel(world, blockPos, blockState, i + 1);
            }

            return true;
        } else {
            if (i > 0 && item instanceof DyeableArmorItem) {
                DyeableArmorItem dyeableArmorItem = (DyeableArmorItem)item;
                if (dyeableArmorItem.hasColor(itemStack) && !world.isClient) {
                    dyeableArmorItem.removeColor(itemStack);
                    this.setLevel(world, blockPos, blockState, i - 1);
                    playerEntity.incrementStat(Stats.ARMOR_CLEANED);
                    return true;
                }
            }

            if (i > 0 && item instanceof BannerItem) {
                if (BannerBlockEntity.getPatternCount(itemStack) > 0 && !world.isClient) {
                    ItemStack itemStack4 = itemStack.copy();
                    itemStack4.setSize(1);
                    BannerBlockEntity.removeLastPattern(itemStack4);
                    playerEntity.incrementStat(Stats.BANNER_CLEANED);
                    if (!playerEntity.abilities.creativeMode) {
                        itemStack.decrease(1);
                        this.setLevel(world, blockPos, blockState, i - 1);
                    }

                    if (itemStack.isEmpty()) {
                        playerEntity.setItemInHand(interactionHand, itemStack4);
                    } else if (!playerEntity.inventory.addItem(itemStack4)) {
                        playerEntity.dropItem(itemStack4, false);
                    } else if (playerEntity instanceof ServerPlayerEntity) {
                        ((ServerPlayerEntity)playerEntity).setMenu(playerEntity.playerMenu);
                    }
                }

                return true;
            } else if (i > 0 && item instanceof BlockItem) {
                Block block = ((BlockItem)item).getBlock();
                if (block instanceof ShulkerBoxBlock && !world.isClient()) {
                    ItemStack itemStack5 = new ItemStack(Blocks.SHULKER_BOX, 1);
                    if (itemStack.hasNbt()) {
                        itemStack5.setNbt(itemStack.getNbt().copy());
                    }

                    playerEntity.setItemInHand(interactionHand, itemStack5);
                    this.setLevel(world, blockPos, blockState, i - 1);
                    playerEntity.incrementStat(Stats.CLEAN_SHULKER_BOX);
                }

                return true;
            } else {
                return false;
            }
        }
    }

    public void setLevel(World world, BlockPos blockPos, BlockState blockState, int i) {
        world.setBlockState(blockPos, blockState.set(LEVEL, MathHelper.clamp(i, 0, 3)), 2);
        world.updateNeighborComparators(blockPos, this);
    }

    @Override
    public void randomPrecipitationTick(World world, BlockPos blockPos) {
        if (world.random.nextInt(20) == 1) {
            float f = world.getBiome(blockPos).getTemperature(blockPos);
            if (!(f < 0.15F)) {
                BlockState blockState = world.getBlockState(blockPos);
                if (blockState.get(LEVEL) < 3) {
                    world.setBlockState(blockPos, blockState.m_70434050(LEVEL), 2);
                }
            }
        }
    }

    @Override
    public boolean isAnalogSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        return blockState.get(LEVEL);
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL);
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        if (direction == Direction.UP) {
            return FaceShape.BOWL;
        } else {
            return direction == Direction.DOWN ? FaceShape.UNDEFINED : FaceShape.SOLID;
        }
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }
}

