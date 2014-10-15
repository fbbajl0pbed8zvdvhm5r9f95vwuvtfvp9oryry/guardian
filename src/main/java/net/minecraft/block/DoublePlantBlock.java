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
import net.minecraft.client.world.color.BiomeColors;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DoublePlantBlock extends PlantBlock implements Fertilizable {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", DoublePlantBlock__Variant.class);
    public static final EnumProperty HALF = EnumProperty.of("half", DoublePlantBlock__Half.class);
    public static final EnumProperty FACING = HorizontalFacingBlock.FACING;

    public DoublePlantBlock() {
        super(Material.REPLACEABLE_PLANT);
        this.setDefaultState(
            this.stateDefinition.any().set(VARIANT, DoublePlantBlock__Variant.SUNFLOWER).set(HALF, DoublePlantBlock__Half.LOWER).set(FACING, Direction.NORTH)
        );
        this.setStrength(0.0F);
        this.setSounds(GRASS_SOUNDS);
        this.setKey("doublePlant");
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    public DoublePlantBlock__Variant getVariant(WorldView var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        if (var3.getBlock() == this) {
            var3 = this.resolveVirtualProperties(var3, var1, var2);
            return (DoublePlantBlock__Variant)var3.get(VARIANT);
        } else {
            return DoublePlantBlock__Variant.FERN;
        }
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return super.canBePlaced(var1, var2) && var1.isAir(var2.up());
    }

    @Override
    public boolean canBeReplaced(World var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        if (var3.getBlock() != this) {
            return true;
        }

        DoublePlantBlock__Variant var4 = (DoublePlantBlock__Variant)this.resolveVirtualProperties(var3, var1, var2).get(VARIANT);
        return var4 == DoublePlantBlock__Variant.FERN || var4 == DoublePlantBlock__Variant.GRASS;
    }

    @Override
    protected void canSurviveOrBreak(World var1, BlockPos var2, BlockState var3) {
        if (!this.canSurvive(var1, var2, var3)) {
            boolean var4 = var3.get(HALF) == DoublePlantBlock__Half.UPPER;
            BlockPos var5 = var4 ? var2 : var2.up();
            BlockPos var6 = var4 ? var2.down() : var2;
            Block var7 = var4 ? this : var1.getBlockState(var5).getBlock();
            Block var8 = var4 ? var1.getBlockState(var6).getBlock() : this;
            if (var7 == this) {
                var1.setBlockState(var5, Blocks.AIR.defaultState(), 2);
            }

            if (var8 == this) {
                var1.setBlockState(var6, Blocks.AIR.defaultState(), 3);
                if (!var4) {
                    this.dropItems(var1, var6, var3, 0);
                }
            }
        }
    }

    @Override
    public boolean canSurvive(World var1, BlockPos var2, BlockState var3) {
        if (var3.get(HALF) == DoublePlantBlock__Half.UPPER) {
            return var1.getBlockState(var2.down()).getBlock() == this;
        }

        BlockState var4 = var1.getBlockState(var2.up());
        return var4.getBlock() == this && super.canSurvive(var1, var2, var4);
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        if (var1.get(HALF) == DoublePlantBlock__Half.UPPER) {
            return null;
        } else {
            DoublePlantBlock__Variant var4 = (DoublePlantBlock__Variant)var1.get(VARIANT);
            if (var4 == DoublePlantBlock__Variant.FERN) {
                return null;
            } else if (var4 == DoublePlantBlock__Variant.GRASS) {
                return var2.nextInt(8) == 0 ? Items.WHEAT_SEEDS : null;
            } else {
                return Item.byBlock(this);
            }
        }
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return var1.get(HALF) != DoublePlantBlock__Half.UPPER && var1.get(VARIANT) != DoublePlantBlock__Variant.GRASS
            ? ((DoublePlantBlock__Variant)var1.get(VARIANT)).getId()
            : 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2, int var3) {
        DoublePlantBlock__Variant var4 = this.getVariant(var1, var2);
        return var4 != DoublePlantBlock__Variant.GRASS && var4 != DoublePlantBlock__Variant.FERN ? 16777215 : BiomeColors.getGrassColor(var1, var2);
    }

    public void place(World var1, BlockPos var2, DoublePlantBlock__Variant var3, int var4) {
        var1.setBlockState(var2, this.defaultState().set(HALF, DoublePlantBlock__Half.LOWER).set(VARIANT, var3), var4);
        var1.setBlockState(var2.up(), this.defaultState().set(HALF, DoublePlantBlock__Half.UPPER), var4);
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        var1.setBlockState(var2.up(), this.defaultState().set(HALF, DoublePlantBlock__Half.UPPER), 2);
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, BlockPos var3, BlockState var4, BlockEntity var5) {
        if (var1.isClient
            || var2.getItemInHand() == null
            || var2.getItemInHand().getItem() != Items.SHEARS
            || var4.get(HALF) != DoublePlantBlock__Half.LOWER
            || !this.onMinedByPlayer(var1, var3, var4, var2)) {
            super.afterMinedByPlayer(var1, var2, var3, var4, var5);
        }
    }

    @Override
    public void beforeMinedByPlayer(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
        if (var3.get(HALF) == DoublePlantBlock__Half.UPPER) {
            if (var1.getBlockState(var2.down()).getBlock() == this) {
                if (!var4.abilities.creativeMode) {
                    BlockState var5 = var1.getBlockState(var2.down());
                    DoublePlantBlock__Variant var6 = (DoublePlantBlock__Variant)var5.get(VARIANT);
                    if (var6 != DoublePlantBlock__Variant.FERN && var6 != DoublePlantBlock__Variant.GRASS) {
                        var1.breakBlock(var2.down(), true);
                    } else if (!var1.isClient) {
                        if (var4.getItemInHand() != null && var4.getItemInHand().getItem() == Items.SHEARS) {
                            this.onMinedByPlayer(var1, var2, var5, var4);
                            var1.removeBlock(var2.down());
                        } else {
                            var1.breakBlock(var2.down(), true);
                        }
                    } else {
                        var1.removeBlock(var2.down());
                    }
                } else {
                    var1.removeBlock(var2.down());
                }
            }
        } else if (var4.abilities.creativeMode && var1.getBlockState(var2.up()).getBlock() == this) {
            var1.setBlockState(var2.up(), Blocks.AIR.defaultState(), 2);
        }

        super.beforeMinedByPlayer(var1, var2, var3, var4);
    }

    private boolean onMinedByPlayer(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
        DoublePlantBlock__Variant var5 = (DoublePlantBlock__Variant)var3.get(VARIANT);
        if (var5 != DoublePlantBlock__Variant.FERN && var5 != DoublePlantBlock__Variant.GRASS) {
            return false;
        }

        var4.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)]);
        int var6 = (var5 == DoublePlantBlock__Variant.GRASS ? TallPlantBlock__Type.GRASS : TallPlantBlock__Type.FERN).getId();
        dropItem(var1, var2, new ItemStack(Blocks.TALLGRASS, 2, var6));
        return true;
    }

    @Override
    public int getPickItemMetadata(World var1, BlockPos var2) {
        return this.getVariant(var1, var2).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (DoublePlantBlock__Variant var7 : DoublePlantBlock__Variant.values()) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
    }

    @Override
    public boolean canGrow(World var1, BlockPos var2, BlockState var3, boolean var4) {
        DoublePlantBlock__Variant var5 = this.getVariant(var1, var2);
        return var5 != DoublePlantBlock__Variant.GRASS && var5 != DoublePlantBlock__Variant.FERN;
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, BlockPos var3, BlockState var4) {
        return true;
    }

    @Override
    public void grow(World var1, Random var2, BlockPos var3, BlockState var4) {
        dropItem(var1, var3, new ItemStack(this, 1, this.getVariant(var1, var3).getId()));
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return (var1 & 8) > 0
            ? this.defaultState().set(HALF, DoublePlantBlock__Half.UPPER)
            : this.defaultState().set(HALF, DoublePlantBlock__Half.LOWER).set(VARIANT, DoublePlantBlock__Variant.byId(var1 & 7));
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState var1, WorldView var2, BlockPos var3) {
        if (var1.get(HALF) == DoublePlantBlock__Half.UPPER) {
            BlockState var4 = var2.getBlockState(var3.down());
            if (var4.getBlock() == this) {
                var1 = var1.set(VARIANT, var4.get(VARIANT));
            }
        }

        return var1;
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return var1.get(HALF) == DoublePlantBlock__Half.UPPER
            ? 8 | ((Direction)var1.get(FACING)).getIdHorizontal()
            : ((DoublePlantBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, HALF, VARIANT, FACING);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Block__OffsetType getOffsetType() {
        return Block__OffsetType.XZ;
    }
}

