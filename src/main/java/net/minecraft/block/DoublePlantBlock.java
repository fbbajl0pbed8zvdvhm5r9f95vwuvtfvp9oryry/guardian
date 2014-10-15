package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2177;
import net.minecraft.class_2183;
import net.minecraft.class_2184;
import net.minecraft.class_2220;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class DoublePlantBlock extends PlantBlock implements Growable {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", class_2184.class);
    public static final EnumProperty HALF = EnumProperty.of("half", class_2183.class);
    public static final EnumProperty FACING = FacingBlock.FACING;

    public DoublePlantBlock() {
        super(Material.REPLACEABLE_PLANT);
        this.setDefaultState(this.stateManager.getDefaultState().with(VARIANT, class_2184.SUNFLOWER).with(HALF, class_2183.LOWER).with(FACING, Direction.NORTH));
        this.setStrength(0.0F);
        this.setBlockSoundGroup(GRASS_SOUND_GROUP);
        this.setTranslationKey("doublePlant");
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    public class_2184 method_8754(BlockView var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        if (var3.getBlock() == this) {
            var3 = this.getBlockState(var3, var1, var2);
            return (class_2184)var3.get(VARIANT);
        } else {
            return class_2184.FERN;
        }
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        return super.canBePlacedAtPos(var1, var2) && var1.isAir(var2.up());
    }

    @Override
    public boolean isReplaceable(World var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        if (var3.getBlock() != this) {
            return true;
        }

        class_2184 var4 = (class_2184)this.getBlockState(var3, var1, var2).get(VARIANT);
        return var4 == class_2184.FERN || var4 == class_2184.GRASS;
    }

    @Override
    protected void plantAt(World var1, BlockPos var2, BlockState var3) {
        if (!this.canPlantAt(var1, var2, var3)) {
            boolean var4 = var3.get(HALF) == class_2183.UPPER;
            BlockPos var5 = var4 ? var2 : var2.up();
            BlockPos var6 = var4 ? var2.down() : var2;
            Block var7 = var4 ? this : var1.getBlockState(var5).getBlock();
            Block var8 = var4 ? var1.getBlockState(var6).getBlock() : this;
            if (var7 == this) {
                var1.setBlockState(var5, Blocks.AIR.getDefaultState(), 2);
            }

            if (var8 == this) {
                var1.setBlockState(var6, Blocks.AIR.getDefaultState(), 3);
                if (!var4) {
                    this.dropAsItem(var1, var6, var3, 0);
                }
            }
        }
    }

    @Override
    public boolean canPlantAt(World var1, BlockPos var2, BlockState var3) {
        if (var3.get(HALF) == class_2183.UPPER) {
            return var1.getBlockState(var2.down()).getBlock() == this;
        }

        BlockState var4 = var1.getBlockState(var2.up());
        return var4.getBlock() == this && super.canPlantAt(var1, var2, var4);
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        if (var1.get(HALF) == class_2183.UPPER) {
            return null;
        } else {
            class_2184 var4 = (class_2184)var1.get(VARIANT);
            if (var4 == class_2184.FERN) {
                return null;
            } else if (var4 == class_2184.GRASS) {
                return var2.nextInt(8) == 0 ? Items.WHEAT_SEEDS : null;
            } else {
                return Item.fromBlock(this);
            }
        }
    }

    @Override
    public int getMeta(BlockState var1) {
        return var1.get(HALF) != class_2183.UPPER && var1.get(VARIANT) != class_2184.GRASS ? ((class_2184)var1.get(VARIANT)).method_8755() : 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getBlockColor(BlockView var1, BlockPos var2, int var3) {
        class_2184 var4 = this.method_8754(var1, var2);
        return var4 != class_2184.GRASS && var4 != class_2184.FERN ? 16777215 : BiomeColors.getGrassColor(var1, var2);
    }

    public void method_8752(World var1, BlockPos var2, class_2184 var3, int var4) {
        var1.setBlockState(var2, this.getDefaultState().with(HALF, class_2183.LOWER).with(VARIANT, var3), var4);
        var1.setBlockState(var2.up(), this.getDefaultState().with(HALF, class_2183.UPPER), var4);
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        var1.setBlockState(var2.up(), this.getDefaultState().with(HALF, class_2183.UPPER), 2);
    }

    @Override
    public void harvest(World var1, PlayerEntity var2, BlockPos var3, BlockState var4, BlockEntity var5) {
        if (var1.isClient
            || var2.getMainHandStack() == null
            || var2.getMainHandStack().getItem() != Items.SHEARS
            || var4.get(HALF) != class_2183.LOWER
            || !this.onBreak(var1, var3, var4, var2)) {
            super.harvest(var1, var2, var3, var4, var5);
        }
    }

    @Override
    public void onBreakByPlayer(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
        if (var3.get(HALF) == class_2183.UPPER) {
            if (var1.getBlockState(var2.down()).getBlock() == this) {
                if (!var4.abilities.creativeMode) {
                    BlockState var5 = var1.getBlockState(var2.down());
                    class_2184 var6 = (class_2184)var5.get(VARIANT);
                    if (var6 != class_2184.FERN && var6 != class_2184.GRASS) {
                        var1.removeBlock(var2.down(), true);
                    } else if (!var1.isClient) {
                        if (var4.getMainHandStack() != null && var4.getMainHandStack().getItem() == Items.SHEARS) {
                            this.onBreak(var1, var2, var5, var4);
                            var1.setAir(var2.down());
                        } else {
                            var1.removeBlock(var2.down(), true);
                        }
                    } else {
                        var1.setAir(var2.down());
                    }
                } else {
                    var1.setAir(var2.down());
                }
            }
        } else if (var4.abilities.creativeMode && var1.getBlockState(var2.up()).getBlock() == this) {
            var1.setBlockState(var2.up(), Blocks.AIR.getDefaultState(), 2);
        }

        super.onBreakByPlayer(var1, var2, var3, var4);
    }

    private boolean onBreak(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
        class_2184 var5 = (class_2184)var3.get(VARIANT);
        if (var5 != class_2184.FERN && var5 != class_2184.GRASS) {
            return false;
        }

        var4.incrementStat(Stats.BLOCK_STATS[Block.getIdByBlock(this)]);
        int var6 = (var5 == class_2184.GRASS ? class_2220.GRASS : class_2220.FERN).method_8930();
        onBlockBreak(var1, var2, new ItemStack(Blocks.TALLGRASS, 2, var6));
        return true;
    }

    @Override
    public int getMeta(World var1, BlockPos var2) {
        return this.method_8754(var1, var2).method_8755();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (class_2184 var7 : class_2184.values()) {
            var3.add(new ItemStack(var1, 1, var7.method_8755()));
        }
    }

    @Override
    public boolean canGrow(World var1, BlockPos var2, BlockState var3, boolean var4) {
        class_2184 var5 = this.method_8754(var1, var2);
        return var5 != class_2184.GRASS && var5 != class_2184.FERN;
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, BlockPos var3, BlockState var4) {
        return true;
    }

    @Override
    public void grow(World var1, Random var2, BlockPos var3, BlockState var4) {
        onBlockBreak(var1, var3, new ItemStack(this, 1, this.method_8754(var1, var3).method_8755()));
    }

    @Override
    public BlockState stateFromData(int var1) {
        return (var1 & 8) > 0
            ? this.getDefaultState().with(HALF, class_2183.UPPER)
            : this.getDefaultState().with(HALF, class_2183.LOWER).with(VARIANT, class_2184.method_8756(var1 & 7));
    }

    @Override
    public BlockState getBlockState(BlockState var1, BlockView var2, BlockPos var3) {
        if (var1.get(HALF) == class_2183.UPPER) {
            BlockState var4 = var2.getBlockState(var3.down());
            if (var4.getBlock() == this) {
                var1 = var1.with(VARIANT, var4.get(VARIANT));
            }
        }

        return var1;
    }

    @Override
    public int getData(BlockState var1) {
        return var1.get(HALF) == class_2183.UPPER ? 8 | ((Direction)var1.get(FACING)).getHorizontal() : ((class_2184)var1.get(VARIANT)).method_8755();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, HALF, VARIANT, FACING);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public class_2177 method_8634() {
        return class_2177.XZ;
    }
}

