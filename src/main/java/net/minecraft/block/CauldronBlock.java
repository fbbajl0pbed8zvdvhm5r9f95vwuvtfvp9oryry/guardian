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
import net.minecraft.item.ArmorItem__Tier;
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
    public void addCollisions(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.3125F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6);
        float var7 = 0.125F;
        this.setShape(0.0F, 0.0F, 0.0F, var7, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var7);
        super.addCollisions(var1, var2, var3, var4, var5, var6);
        this.setShape(1.0F - var7, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6);
        this.setShape(0.0F, 0.0F, 1.0F - var7, 1.0F, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6);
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
    public void onEntityCollision(World var1, BlockPos var2, BlockState var3, Entity var4) {
        int var5 = (Integer)var3.get(LEVEL);
        float var6 = var2.getY() + (6.0F + 3 * var5) / 16.0F;
        if (!var1.isClient && var4.isOnFire() && var5 > 0 && var4.getShape().minY <= var6) {
            var4.extinguish();
            this.setLevel(var1, var2, var3, var5 - 1);
        }
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        ItemStack var9 = var4.inventory.getSelectedItem();
        if (var9 == null) {
            return true;
        }

        int var10 = (Integer)var3.get(LEVEL);
        Item var11 = var9.getItem();
        if (var11 == Items.WATER_BUCKET) {
            if (var10 < 3) {
                if (!var4.abilities.creativeMode) {
                    var4.inventory.setItem(var4.inventory.selectedSlot, new ItemStack(Items.BUCKET));
                }

                var4.incrementStat(Stats.CAULDRONS_FILLED);
                this.setLevel(var1, var2, var3, 3);
            }

            return true;
        } else if (var11 == Items.GLASS_BOTTLE) {
            if (var10 > 0) {
                if (!var4.abilities.creativeMode) {
                    ItemStack var14 = new ItemStack(Items.POTION, 1, 0);
                    if (!var4.inventory.addItem(var14)) {
                        var1.addEntity(new ItemEntity(var1, var2.getX() + 0.5, var2.getY() + 1.5, var2.getZ() + 0.5, var14));
                    } else if (var4 instanceof ServerPlayerEntity) {
                        ((ServerPlayerEntity)var4).setMenu(var4.playerMenu);
                    }

                    var4.incrementStat(Stats.CAULDRONS_USED);
                    var9.size--;
                    if (var9.size <= 0) {
                        var4.inventory.setItem(var4.inventory.selectedSlot, null);
                    }
                }

                this.setLevel(var1, var2, var3, var10 - 1);
            }

            return true;
        } else {
            if (var10 > 0 && var11 instanceof ArmorItem) {
                ArmorItem var12 = (ArmorItem)var11;
                if (var12.getTier() == ArmorItem__Tier.CLOTH && var12.hasColor(var9)) {
                    var12.removeColor(var9);
                    this.setLevel(var1, var2, var3, var10 - 1);
                    var4.incrementStat(Stats.ARMOR_CLEANED);
                    return true;
                }
            }

            if (var10 > 0 && var11 instanceof BannerItem && BannerBlockEntity.getPatternCount(var9) > 0) {
                ItemStack var13 = var9.copy();
                var13.size = 1;
                BannerBlockEntity.removeLastPattern(var13);
                if (var9.size <= 1 && !var4.abilities.creativeMode) {
                    var4.inventory.setItem(var4.inventory.selectedSlot, var13);
                } else {
                    if (!var4.inventory.addItem(var13)) {
                        var1.addEntity(new ItemEntity(var1, var2.getX() + 0.5, var2.getY() + 1.5, var2.getZ() + 0.5, var13));
                    } else if (var4 instanceof ServerPlayerEntity) {
                        ((ServerPlayerEntity)var4).setMenu(var4.playerMenu);
                    }

                    var4.incrementStat(Stats.BANNER_CLEANED);
                    if (!var4.abilities.creativeMode) {
                        var9.size--;
                    }
                }

                if (!var4.abilities.creativeMode) {
                    this.setLevel(var1, var2, var3, var10 - 1);
                }

                return true;
            } else {
                return false;
            }
        }
    }

    public void setLevel(World var1, BlockPos var2, BlockState var3, int var4) {
        var1.setBlockState(var2, var3.set(LEVEL, MathHelper.clamp(var4, 0, 3)), 2);
        var1.updateNeighborComparators(var2, this);
    }

    @Override
    public void randomPrecipitationTick(World var1, BlockPos var2) {
        if (var1.random.nextInt(20) == 1) {
            BlockState var3 = var1.getBlockState(var2);
            if ((Integer)var3.get(LEVEL) < 3) {
                var1.setBlockState(var2, var3.next(LEVEL), 2);
            }
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.CAULDRON;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.CAULDRON;
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, BlockPos var2) {
        return (Integer)var1.getBlockState(var2).get(LEVEL);
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(LEVEL, var1);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(LEVEL);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, LEVEL);
    }
}

