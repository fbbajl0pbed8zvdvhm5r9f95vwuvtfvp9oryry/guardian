package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2558;
import net.minecraft.class_2560;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class FurnaceBlock extends BlockWithEntity {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", class_2560.HORIZONTAL);
    private final boolean isLit;
    private static boolean keepInventory;

    protected FurnaceBlock(boolean var1) {
        super(Material.STONE);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
        this.isLit = var1;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Item.fromBlock(Blocks.FURNACE);
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        this.setDirection(var1, var2, var3);
    }

    private void setDirection(World var1, BlockPos var2, BlockState var3) {
        if (!var1.isClient) {
            Block var4 = var1.getBlockState(var2.north()).getBlock();
            Block var5 = var1.getBlockState(var2.south()).getBlock();
            Block var6 = var1.getBlockState(var2.west()).getBlock();
            Block var7 = var1.getBlockState(var2.east()).getBlock();
            Direction var8 = (Direction)var3.get(FACING);
            if (var8 == Direction.NORTH && var4.isFullBlock() && !var5.isFullBlock()) {
                var8 = Direction.SOUTH;
            } else if (var8 == Direction.SOUTH && var5.isFullBlock() && !var4.isFullBlock()) {
                var8 = Direction.NORTH;
            } else if (var8 == Direction.WEST && var6.isFullBlock() && !var7.isFullBlock()) {
                var8 = Direction.EAST;
            } else if (var8 == Direction.EAST && var7.isFullBlock() && !var6.isFullBlock()) {
                var8 = Direction.WEST;
            }

            var1.setBlockState(var2, var3.with(FACING, var8), 2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (this.isLit) {
            Direction var5 = (Direction)var3.get(FACING);
            double var6 = var2.getX() + 0.5;
            double var8 = var2.getY() + var4.nextDouble() * 6.0 / 16.0;
            double var10 = var2.getZ() + 0.5;
            double var12 = 0.52;
            double var14 = var4.nextDouble() * 0.6 - 0.3;
            switch (var5) {
                case WEST:
                    var1.addParticle(ParticleType.SMOKE, var6 - var12, var8, var10 + var14, 0.0, 0.0, 0.0);
                    var1.addParticle(ParticleType.FIRE, var6 - var12, var8, var10 + var14, 0.0, 0.0, 0.0);
                    break;
                case EAST:
                    var1.addParticle(ParticleType.SMOKE, var6 + var12, var8, var10 + var14, 0.0, 0.0, 0.0);
                    var1.addParticle(ParticleType.FIRE, var6 + var12, var8, var10 + var14, 0.0, 0.0, 0.0);
                    break;
                case NORTH:
                    var1.addParticle(ParticleType.SMOKE, var6 + var14, var8, var10 - var12, 0.0, 0.0, 0.0);
                    var1.addParticle(ParticleType.FIRE, var6 + var14, var8, var10 - var12, 0.0, 0.0, 0.0);
                    break;
                case SOUTH:
                    var1.addParticle(ParticleType.SMOKE, var6 + var14, var8, var10 + var12, 0.0, 0.0, 0.0);
                    var1.addParticle(ParticleType.FIRE, var6 + var14, var8, var10 + var12, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        BlockEntity var9 = var1.getBlockEntity(var2);
        if (var9 instanceof FurnaceBlockEntity) {
            var4.openInventory((FurnaceBlockEntity)var9);
            var4.incrementStat(Stats.FURNACE_INTERACTION);
        }

        return true;
    }

    public static void setBlockState(boolean var0, World var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        BlockEntity var4 = var1.getBlockEntity(var2);
        keepInventory = true;
        if (var0) {
            var1.setBlockState(var2, Blocks.LIT_FURNACE.getDefaultState().with(FACING, var3.get(FACING)), 3);
            var1.setBlockState(var2, Blocks.LIT_FURNACE.getDefaultState().with(FACING, var3.get(FACING)), 3);
        } else {
            var1.setBlockState(var2, Blocks.FURNACE.getDefaultState().with(FACING, var3.get(FACING)), 3);
            var1.setBlockState(var2, Blocks.FURNACE.getDefaultState().with(FACING, var3.get(FACING)), 3);
        }

        keepInventory = false;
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
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.getDefaultState().with(FACING, var8.getHorizontalDirection().getOpposite());
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        var1.setBlockState(var2, var3.with(FACING, var4.getHorizontalDirection().getOpposite()), 2);
        if (var5.hasCustomName()) {
            BlockEntity var6 = var1.getBlockEntity(var2);
            if (var6 instanceof FurnaceBlockEntity) {
                ((FurnaceBlockEntity)var6).setCustomName(var5.getCustomName());
            }
        }
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        if (!keepInventory) {
            BlockEntity var4 = var1.getBlockEntity(var2);
            if (var4 instanceof FurnaceBlockEntity) {
                ItemScatterer.spawn(var1, var2, (FurnaceBlockEntity)var4);
                var1.updateHorizontalAdjacent(var2, this);
            }
        }

        super.onBreaking(var1, var2, var3);
    }

    @Override
    public boolean hasComparatorOutput() {
        return true;
    }

    @Override
    public int getComparatorOutput(World var1, BlockPos var2) {
        return ScreenHandler.calculateComparatorOutput(var1.getBlockEntity(var2));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.fromBlock(Blocks.FURNACE);
    }

    @Override
    public int getBlockType() {
        return 3;
    }

    @Override
    public BlockState stateFromData(int var1) {
        Direction var2 = Direction.getById(var1);
        if (var2.method_10538() == class_2558.Y) {
            var2 = Direction.NORTH;
        }

        return this.getDefaultState().with(FACING, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getRenderState(BlockState var1) {
        return this.getDefaultState().with(FACING, Direction.SOUTH);
    }

    @Override
    public int getData(BlockState var1) {
        return ((Direction)var1.get(FACING)).getId();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING);
    }
}

