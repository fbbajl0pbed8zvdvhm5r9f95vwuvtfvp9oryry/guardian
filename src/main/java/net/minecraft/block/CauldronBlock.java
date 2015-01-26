package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BannerItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class CauldronBlock extends Block {
    public static final IntegerProperty LEVEL = IntegerProperty.of("level", 0, 3);

    public CauldronBlock() {
        super(Material.IRON, MapColor.STONE);
        this.setDefaultState(this.stateDefinition.any().set(LEVEL, 0));
    }

    @Override
    public void addCollisions(World world, BlockPos blockPos, BlockState blockState, Box box, List<Box> list, Entity entity) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.3125F, 1.0F);
        super.addCollisions(world, blockPos, blockState, box, list, entity);
        float f = 0.125F;
        this.setShape(0.0F, 0.0F, 0.0F, f, 1.0F, 1.0F);
        super.addCollisions(world, blockPos, blockState, box, list, entity);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, f);
        super.addCollisions(world, blockPos, blockState, box, list, entity);
        this.setShape(1.0F - f, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        super.addCollisions(world, blockPos, blockState, box, list, entity);
        this.setShape(0.0F, 0.0F, 1.0F - f, 1.0F, 1.0F, 1.0F);
        super.addCollisions(world, blockPos, blockState, box, list, entity);
        this.resetShape();
    }

    @Override
    public void resetShape() {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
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
    public boolean use(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity, Direction direction, float f, float g, float h) {
        if (world.isClient) {
            return true;
        }

        ItemStack itemStack = playerEntity.inventory.getSelectedItem();
        if (itemStack == null) {
            return true;
        }

        int i = blockState.get(LEVEL);
        Item item = itemStack.getItem();
        if (item == Items.WATER_BUCKET) {
            if (i < 3) {
                if (!playerEntity.abilities.creativeMode) {
                    playerEntity.inventory.setItem(playerEntity.inventory.selectedSlot, new ItemStack(Items.BUCKET));
                }

                playerEntity.incrementStat(Stats.CAULDRONS_FILLED);
                this.setLevel(world, blockPos, blockState, 3);
            }

            return true;
        } else if (item == Items.GLASS_BOTTLE) {
            if (i > 0) {
                if (!playerEntity.abilities.creativeMode) {
                    ItemStack itemStack2 = new ItemStack(Items.POTION, 1, 0);
                    if (!playerEntity.inventory.addItem(itemStack2)) {
                        world.addEntity(new ItemEntity(world, blockPos.getX() + 0.5, blockPos.getY() + 1.5, blockPos.getZ() + 0.5, itemStack2));
                    } else if (playerEntity instanceof ServerPlayerEntity) {
                        ((ServerPlayerEntity)playerEntity).setMenu(playerEntity.playerMenu);
                    }

                    playerEntity.incrementStat(Stats.CAULDRONS_USED);
                    itemStack.size--;
                    if (itemStack.size <= 0) {
                        playerEntity.inventory.setItem(playerEntity.inventory.selectedSlot, null);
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
                if (itemStack.size <= 1 && !playerEntity.abilities.creativeMode) {
                    playerEntity.inventory.setItem(playerEntity.inventory.selectedSlot, itemStack3);
                } else {
                    if (!playerEntity.inventory.addItem(itemStack3)) {
                        world.addEntity(new ItemEntity(world, blockPos.getX() + 0.5, blockPos.getY() + 1.5, blockPos.getZ() + 0.5, itemStack3));
                    } else if (playerEntity instanceof ServerPlayerEntity) {
                        ((ServerPlayerEntity)playerEntity).setMenu(playerEntity.playerMenu);
                    }

                    playerEntity.incrementStat(Stats.BANNER_CLEANED);
                    if (!playerEntity.abilities.creativeMode) {
                        itemStack.size--;
                    }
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

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World world, BlockPos blockPos) {
        return Items.CAULDRON;
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World world, BlockPos blockPos) {
        return world.getBlockState(blockPos).get(LEVEL);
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

