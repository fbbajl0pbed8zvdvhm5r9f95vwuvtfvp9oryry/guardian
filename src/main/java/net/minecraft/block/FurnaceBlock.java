package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.inventory.InventoryUtils;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;

public class FurnaceBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", Direction__Plane.HORIZONTAL);
    private final boolean lit;
    private static boolean ignoreBlockRemoval;

    protected FurnaceBlock(boolean var1) {
        super(Material.STONE);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
        this.lit = var1;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Item.byBlock(Blocks.FURNACE);
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        this.updateFacing(var1, var2, var3);
    }

    private void updateFacing(World var1, BlockPos var2, BlockState var3) {
        if (!var1.isClient) {
            Block var4 = var1.getBlockState(var2.north()).getBlock();
            Block var5 = var1.getBlockState(var2.south()).getBlock();
            Block var6 = var1.getBlockState(var2.west()).getBlock();
            Block var7 = var1.getBlockState(var2.east()).getBlock();
            Direction var8 = (Direction)var3.get(FACING);
            if (var8 == Direction.NORTH && var4.isOpaque() && !var5.isOpaque()) {
                var8 = Direction.SOUTH;
            } else if (var8 == Direction.SOUTH && var5.isOpaque() && !var4.isOpaque()) {
                var8 = Direction.NORTH;
            } else if (var8 == Direction.WEST && var6.isOpaque() && !var7.isOpaque()) {
                var8 = Direction.EAST;
            } else if (var8 == Direction.EAST && var7.isOpaque() && !var6.isOpaque()) {
                var8 = Direction.WEST;
            }

            var1.setBlockState(var2, var3.set(FACING, var8), 2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (this.lit) {
            Direction var5 = (Direction)var3.get(FACING);
            double var6 = var2.getX() + 0.5;
            double var8 = var2.getY() + var4.nextDouble() * 6.0 / 16.0;
            double var10 = var2.getZ() + 0.5;
            double var12 = 0.52;
            double var14 = var4.nextDouble() * 0.6 - 0.3;
            switch (var5) {
                case WEST:
                    var1.addParticle(ParticleType.SMOKE_NORMAL, var6 - var12, var8, var10 + var14, 0.0, 0.0, 0.0);
                    var1.addParticle(ParticleType.FLAME, var6 - var12, var8, var10 + var14, 0.0, 0.0, 0.0);
                    break;
                case EAST:
                    var1.addParticle(ParticleType.SMOKE_NORMAL, var6 + var12, var8, var10 + var14, 0.0, 0.0, 0.0);
                    var1.addParticle(ParticleType.FLAME, var6 + var12, var8, var10 + var14, 0.0, 0.0, 0.0);
                    break;
                case NORTH:
                    var1.addParticle(ParticleType.SMOKE_NORMAL, var6 + var14, var8, var10 - var12, 0.0, 0.0, 0.0);
                    var1.addParticle(ParticleType.FLAME, var6 + var14, var8, var10 - var12, 0.0, 0.0, 0.0);
                    break;
                case SOUTH:
                    var1.addParticle(ParticleType.SMOKE_NORMAL, var6 + var14, var8, var10 + var12, 0.0, 0.0, 0.0);
                    var1.addParticle(ParticleType.FLAME, var6 + var14, var8, var10 + var12, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        BlockEntity var9 = var1.getBlockEntity(var2);
        if (var9 instanceof FurnaceBlockEntity) {
            var4.openChestMenu((FurnaceBlockEntity)var9);
            var4.incrementStat(Stats.FURNACE_INTERACTIONS);
        }

        return true;
    }

    public static void updateLitState(boolean var0, World var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        BlockEntity var4 = var1.getBlockEntity(var2);
        ignoreBlockRemoval = true;
        if (var0) {
            var1.setBlockState(var2, Blocks.LIT_FURNACE.defaultState().set(FACING, var3.get(FACING)), 3);
            var1.setBlockState(var2, Blocks.LIT_FURNACE.defaultState().set(FACING, var3.get(FACING)), 3);
        } else {
            var1.setBlockState(var2, Blocks.FURNACE.defaultState().set(FACING, var3.get(FACING)), 3);
            var1.setBlockState(var2, Blocks.FURNACE.defaultState().set(FACING, var3.get(FACING)), 3);
        }

        ignoreBlockRemoval = false;
        if (var4 != null) {
            var4.cancelRemoval();
            var1.setBlockEntity(var2, var4);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new FurnaceBlockEntity();
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.defaultState().set(FACING, var8.getHorizontalFacing().getOpposite());
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        var1.setBlockState(var2, var3.set(FACING, var4.getHorizontalFacing().getOpposite()), 2);
        if (var5.hasCustomHoverName()) {
            BlockEntity var6 = var1.getBlockEntity(var2);
            if (var6 instanceof FurnaceBlockEntity) {
                ((FurnaceBlockEntity)var6).setCustomName(var5.getHoverName());
            }
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        if (!ignoreBlockRemoval) {
            BlockEntity var4 = var1.getBlockEntity(var2);
            if (var4 instanceof FurnaceBlockEntity) {
                InventoryUtils.dropItems(var1, var2, (FurnaceBlockEntity)var4);
                var1.updateNeighborComparators(var2, this);
            }
        }

        super.onRemoved(var1, var2, var3);
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, BlockPos var2) {
        return InventoryMenu.getAnalogSignal(var1.getBlockEntity(var2));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.byBlock(Blocks.FURNACE);
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        Direction var2 = Direction.byId(var1);
        if (var2.getAxis() == Direction__Axis.Y) {
            var2 = Direction.NORTH;
        }

        return this.defaultState().set(FACING, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateForRendering(BlockState var1) {
        return this.defaultState().set(FACING, Direction.SOUTH);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((Direction)var1.get(FACING)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }
}

