package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BannerItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;
import net.minecraft.potion.Potions;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class CauldronBlock extends Block {
    public static final IntegerProperty LEVEL = IntegerProperty.of("level", 0, 3);

    public CauldronBlock() {
        super(Material.IRON, MapColor.STONE);
        this.setDefaultState(this.stateDefinition.any().set(LEVEL, 0));
    }

    @Override
    public void addCollisions(BlockState blockState, World world, BlockPos blockPos, Box box, List<Box> list, Entity entity) {
        this.setShape(new Box(0.0, 0.0, 0.0, 1.0, 0.3125, 1.0));
        super.addCollisions(blockState, world, blockPos, box, list, entity);
        float f = 0.125F;
        this.setShape(new Box(0.0, 0.0, 0.0, f, 1.0, 1.0));
        super.addCollisions(blockState, world, blockPos, box, list, entity);
        this.setShape(new Box(0.0, 0.0, 0.0, 1.0, 1.0, f));
        super.addCollisions(blockState, world, blockPos, box, list, entity);
        this.setShape(new Box(1.0F - f, 0.0, 0.0, 1.0, 1.0, 1.0));
        super.addCollisions(blockState, world, blockPos, box, list, entity);
        this.setShape(new Box(0.0, 0.0, 1.0F - f, 1.0, 1.0, 1.0));
        super.addCollisions(blockState, world, blockPos, box, list, entity);
        this.resetShape();
    }

    @Override
    public void resetShape() {
        this.setShape(new Box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public void onEntityCollision(World world, BlockPos blockPos, BlockState blockState, Entity entity) {
        int i = blockState.get(LEVEL);
        float f = blockPos.getY() + (6.0F + 3 * i) / 16.0F;
        if (!world.isClient && entity.isOnFire() && i > 0 && entity.getShape().minY <= f) {
            entity.extinguish();
            this.setLevel(world, blockPos, blockState, i - 1);
        }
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
        if (world.isClient) {
            return true;
        }

        if (itemStack == null) {
            return true;
        }

        int i = blockState.get(LEVEL);
        Item item = itemStack.getItem();
        if (item == Items.WATER_BUCKET) {
            if (i < 3) {
                if (!playerEntity.abilities.creativeMode) {
                    playerEntity.setItemInHand(interactionHand, new ItemStack(Items.BUCKET));
                }

                playerEntity.incrementStat(Stats.CAULDRONS_FILLED);
                this.setLevel(world, blockPos, blockState, 3);
            }

            return true;
        } else if (item == Items.GLASS_BOTTLE) {
            if (i > 0) {
                if (!playerEntity.abilities.creativeMode) {
                    ItemStack itemStack2 = PotionItem.setPotion(new ItemStack(Items.POTION), Potions.WATER);
                    playerEntity.incrementStat(Stats.CAULDRONS_USED);
                    if (--itemStack.size == 0) {
                        playerEntity.setItemInHand(interactionHand, itemStack2);
                    } else if (!playerEntity.inventory.addItem(itemStack2)) {
                        playerEntity.dropItem(itemStack2, false);
                    } else if (playerEntity instanceof ServerPlayerEntity) {
                        ((ServerPlayerEntity)playerEntity).setMenu(playerEntity.playerMenu);
                    }
                }

                this.setLevel(world, blockPos, blockState, i - 1);
            }

            return true;
        } else {
            if (i > 0 && item instanceof ArmorItem) {
                ArmorItem armorItem = (ArmorItem)item;
                if (armorItem.getTier() == ArmorItem.Tier.CLOTH && armorItem.hasColor(itemStack)) {
                    armorItem.removeColor(itemStack);
                    this.setLevel(world, blockPos, blockState, i - 1);
                    playerEntity.incrementStat(Stats.ARMOR_CLEANED);
                    return true;
                }
            }

            if (i > 0 && item instanceof BannerItem && BannerBlockEntity.getPatternCount(itemStack) > 0) {
                ItemStack itemStack3 = itemStack.copy();
                itemStack3.size = 1;
                BannerBlockEntity.removeLastPattern(itemStack3);
                playerEntity.incrementStat(Stats.BANNER_CLEANED);
                if (!playerEntity.abilities.creativeMode) {
                    itemStack.size--;
                }

                if (itemStack.size == 0) {
                    playerEntity.setItemInHand(interactionHand, itemStack3);
                } else if (!playerEntity.inventory.addItem(itemStack3)) {
                    playerEntity.dropItem(itemStack3, false);
                } else if (playerEntity instanceof ServerPlayerEntity) {
                    ((ServerPlayerEntity)playerEntity).setMenu(playerEntity.playerMenu);
                }

                if (!playerEntity.abilities.creativeMode) {
                    this.setLevel(world, blockPos, blockState, i - 1);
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
            BlockState blockState = world.getBlockState(blockPos);
            if (blockState.get(LEVEL) < 3) {
                world.setBlockState(blockPos, blockState.next(LEVEL), 2);
            }
        }
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.CAULDRON;
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Items.CAULDRON);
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
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(LEVEL, i);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(LEVEL);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, LEVEL);
    }
}

