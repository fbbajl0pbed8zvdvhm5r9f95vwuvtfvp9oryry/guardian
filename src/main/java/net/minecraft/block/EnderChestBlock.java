package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2558;
import net.minecraft.class_2560;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EnderChestInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class EnderChestBlock extends BlockWithEntity {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", class_2560.HORIZONTAL);

    protected EnderChestBlock() {
        super(Material.STONE);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
        this.setItemGroup(ItemGroup.DECORATIONS);
        this.setBoundingBox(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 2;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Item.fromBlock(Blocks.OBSIDIAN);
    }

    @Override
    public int getDropCount(Random var1) {
        return 8;
    }

    @Override
    protected boolean requiresSilkTouch() {
        return true;
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.getDefaultState().with(FACING, var8.getHorizontalDirection().getOpposite());
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        var1.setBlockState(var2, var3.with(FACING, var4.getHorizontalDirection().getOpposite()), 2);
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        EnderChestInventory var9 = var4.getEnderChestInventory();
        BlockEntity var10 = var1.getBlockEntity(var2);
        if (var9 == null || !(var10 instanceof EnderChestBlockEntity)) {
            return true;
        }

        if (var1.getBlockState(var2.up()).getBlock().isFullCube()) {
            return true;
        }

        if (var1.isClient) {
            return true;
        }

        var9.setBlockEntity((EnderChestBlockEntity)var10);
        var4.openInventory(var9);
        var4.incrementStat(Stats.ENDERCHEST_OPENED);
        return true;
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new EnderChestBlockEntity();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        for (int var5 = 0; var5 < 3; var5++) {
            int var6 = var4.nextInt(2) * 2 - 1;
            int var7 = var4.nextInt(2) * 2 - 1;
            double var8 = var2.getX() + 0.5 + 0.25 * var6;
            double var10 = var2.getY() + var4.nextFloat();
            double var12 = var2.getZ() + 0.5 + 0.25 * var7;
            double var14 = var4.nextFloat() * var6;
            double var16 = (var4.nextFloat() - 0.5) * 0.125;
            double var18 = var4.nextFloat() * var7;
            var1.addParticle(ParticleType.NETHER_PORTAL, var8, var10, var12, var14, var16, var18);
        }
    }

    @Override
    public BlockState stateFromData(int var1) {
        Direction var2 = Direction.getById(var1);
        if (var2.method_10538() == class_2558.Y) {
            var2 = Direction.NORTH;
        }

        return this.getDefaultState().with(FACING, var2);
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

