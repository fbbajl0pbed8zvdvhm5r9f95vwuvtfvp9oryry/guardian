package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DoublePlantBlock extends PlantBlock implements Fertilizable {
    private static final List MODEL_VARIANTS = Lists.newArrayList("bottom", "top");
    private static final List MODEL_DEFINITIONS = Lists.newArrayList("sunflower", "syringa", "double_grass", "double_fern", "double_rose", "paeonia");
    public static EnumProperty VARIANT = EnumProperty.of("variant", DoublePlantBlock__Variant.class);
    public static EnumProperty HALF = EnumProperty.of("half", DoublePlantBlock__Half.class);
    public static DirectionProperty FACING = DirectionProperty.of("facing", Direction__Plane.HORIZONTAL);

    public DoublePlantBlock() {
        super(Material.PLANT);
        this.setStrength(0.0F);
        this.setSounds(GRASS_SOUNDS);
        this.setKey("doublePlant");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getItemModelDefinitions(String var1) {
        return MODEL_DEFINITIONS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelDefinitions() {
        return MODEL_DEFINITIONS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants(String var1) {
        return MODEL_VARIANTS;
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return super.canBePlaced(var1, var2) && var1.isAir(var2.up());
    }

    @Environment(EnvType.CLIENT)
    public int getVariant(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        return !isBottomHalf(var3) ? var3 & 7 : var1.getBlockMetadata(var2.down()) & 7;
    }

    @Override
    protected void canSurviveOrBreak(World var1, BlockPos var2, BlockState var3) {
        if (!this.canSurvive(var1, var2, var3)) {
            boolean var4 = var3.get(HALF) == DoublePlantBlock__Half.UPPER;
            BlockPos var5 = var4 ? var2 : var2.up();
            BlockPos var6 = var4 ? var2.down() : var2;
            Block var7 = var4 ? this : var1.getBlock(var5);
            Block var8 = var4 ? var1.getBlock(var6) : this;
            if (var7 == this) {
                var1.setBlockState(var5, Blocks.AIR.defaultState(), 3);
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
            return var1.getBlock(var2.down()) == this;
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
            } else {
                return var4 == DoublePlantBlock__Variant.GRASS && var2.nextInt(8) == 0 ? Items.WHEAT_SEEDS : Item.byBlock(this);
            }
        }
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return var1.get(HALF) == DoublePlantBlock__Half.UPPER ? 0 : ((DoublePlantBlock__Variant)var1.get(VARIANT)).getId();
    }

    public static boolean isBottomHalf(int var0) {
        return (var0 & 8) != 0;
    }

    public static int getVariant(int var0) {
        return var0 & 7;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2, int var3) {
        int var4 = this.getVariant(var1, var2);
        if (var4 != DoublePlantBlock__Variant.GRASS.getId() && var4 != DoublePlantBlock__Variant.FERN.getId()) {
            return 16777215;
        }

        int var5 = 0;
        int var6 = 0;
        int var7 = 0;

        for (int var8 = -1; var8 <= 1; var8++) {
            for (int var9 = -1; var9 <= 1; var9++) {
                int var10 = var1.getBiome(var2.add(var9, 0, var8)).getGrassColor(var2.add(var9, 0, var8));
                var5 += (var10 & 0xFF0000) >> 16;
                var6 += (var10 & 0xFF00) >> 8;
                var7 += var10 & 0xFF;
            }
        }

        return (var5 / 9 & 0xFF) << 16 | (var6 / 9 & 0xFF) << 8 | var7 / 9 & 0xFF;
    }

    public void place(World var1, BlockPos var2, DoublePlantBlock__Variant var3, int var4) {
        var1.setBlockState(var2, this.defaultState().set(HALF, DoublePlantBlock__Half.LOWER).set(VARIANT, var3), var4);
        var1.setBlockState(var2.up(), this.defaultState().set(HALF, DoublePlantBlock__Half.UPPER), var4);
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        int var6 = ((MathHelper.floor(var4.yaw * 4.0F / 360.0F + 0.5) & 3) + 2) % 4;
        var1.setBlockWithMetadata(var2.up(), this, 8 | var6, 2);
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, BlockPos var3, BlockState var4) {
        if (var1.isClient
            || var2.getItemInHand() == null
            || var2.getItemInHand().getItem() != Items.SHEARS
            || var4.get(HALF) != DoublePlantBlock__Half.LOWER
            || !this.onMinedByPlayer(var1, var3, var4, var2)) {
            super.afterMinedByPlayer(var1, var2, var3, var4);
        }
    }

    @Override
    public void beforeMinedByPlayer(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
        if (var3.get(HALF) == DoublePlantBlock__Half.UPPER) {
            if (var1.getBlock(var2.down()) == this) {
                if (!var4.abilities.creativeMode) {
                    BlockState var5 = var1.getBlockState(var2.down());
                    DoublePlantBlock__Variant var6 = (DoublePlantBlock__Variant)var5.get(VARIANT);
                    if (var6 != DoublePlantBlock__Variant.FERN && var6 != DoublePlantBlock__Variant.GRASS) {
                        var1.breakBlock(var2.down(), true);
                    } else {
                        if (!var1.isClient && var4.getItemInHand() != null && var4.getItemInHand().getItem() == Items.SHEARS) {
                            this.onMinedByPlayer(var1, var2, var5, var4);
                        }

                        var1.removeBlock(var2.down());
                    }
                } else {
                    var1.removeBlock(var2.down());
                }
            }
        } else if (var4.abilities.creativeMode && var1.getBlock(var2.up()) == this) {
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
        DoublePlantBlock__Variant var6 = DoublePlantBlock__Variant.GRASS;
        if (var5 == DoublePlantBlock__Variant.FERN) {
            var6 = DoublePlantBlock__Variant.FERN;
        }

        this.dropItem(var1, var2, new ItemStack(Blocks.TALLGRASS, 2, var6.getId()));
        return true;
    }

    @Override
    public int getPickItemMetadata(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        return isBottomHalf(var3) ? getVariant(var1.getBlockMetadata(var2.down())) : getVariant(var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (int var4 = 0; var4 < DoublePlantBlock__Variant.values().length; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Override
    public boolean canGrow(World var1, BlockPos var2, BlockState var3, boolean var4) {
        BlockState var5 = var3.get(HALF) == DoublePlantBlock__Half.UPPER ? var1.getBlockState(var2.down()) : var3;
        DoublePlantBlock__Variant var6 = (DoublePlantBlock__Variant)var5.get(VARIANT);
        return var6 != DoublePlantBlock__Variant.GRASS && var6 != DoublePlantBlock__Variant.FERN;
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, BlockPos var3, BlockState var4) {
        return true;
    }

    @Override
    public void grow(World var1, Random var2, BlockPos var3, BlockState var4) {
        BlockState var5 = var4.get(HALF) == DoublePlantBlock__Half.UPPER ? var1.getBlockState(var3.down()) : var4;
        this.dropItem(var1, var3, new ItemStack(this, 1, ((DoublePlantBlock__Variant)var5.get(VARIANT)).getId()));
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return (var1 & 8) > 0
            ? this.defaultState().set(HALF, DoublePlantBlock__Half.UPPER).set(FACING, Direction.byIdHorizontal(var1 & 7))
            : this.defaultState().set(HALF, DoublePlantBlock__Half.LOWER).set(VARIANT, DoublePlantBlock__Variant.byId(getVariant(var1)));
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        if (var1.get(HALF) == DoublePlantBlock__Half.UPPER) {
            var2 |= 8;
            var2 |= ((Direction)var1.get(FACING)).getIdHorizontal();
        } else {
            var2 |= ((DoublePlantBlock__Variant)var1.get(VARIANT)).getId();
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, HALF, FACING, VARIANT);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Block__OffsetType getOffsetType() {
        return Block__OffsetType.XZ;
    }
}

