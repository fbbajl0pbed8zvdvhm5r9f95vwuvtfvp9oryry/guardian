package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.inventory.EnderChestInventory;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;

public class EnderChestBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", Direction__Plane.HORIZONTAL);

    protected EnderChestBlock() {
        super(Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.setShape(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(FACING, Direction.NORTH);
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
    public int getRenderType() {
        return 2;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Item.byBlock(Blocks.OBSIDIAN);
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 8;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.defaultState().set(FACING, var8.getHorizontalFacing().getOpposite());
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        var1.setBlockState(var2, var3.set(FACING, var4.getHorizontalFacing().getOpposite()), 2);
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        EnderChestInventory var9 = var4.getEnderChestInventory();
        EnderChestBlockEntity var10 = (EnderChestBlockEntity)var1.getBlockEntity(var2);
        if (var9 == null || var10 == null) {
            return true;
        }

        if (var1.getBlockState(var2.up()).getBlock().isSolid()) {
            return true;
        }

        if (var1.isClient) {
            return true;
        }

        var9.setCurrentBlockEntity(var10);
        var4.openChestMenu(var9);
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
            double var6 = var2.getX() + var4.nextFloat();
            double var8 = var2.getY() + var4.nextFloat();
            double var10 = var2.getZ() + var4.nextFloat();
            double var12 = 0.0;
            double var14 = 0.0;
            double var16 = 0.0;
            int var18 = var4.nextInt(2) * 2 - 1;
            int var19 = var4.nextInt(2) * 2 - 1;
            var12 = (var4.nextFloat() - 0.5) * 0.125;
            var14 = (var4.nextFloat() - 0.5) * 0.125;
            var16 = (var4.nextFloat() - 0.5) * 0.125;
            var10 = var2.getZ() + 0.5 + 0.25 * var19;
            var16 = var4.nextFloat() * 1.0F * var19;
            var6 = var2.getX() + 0.5 + 0.25 * var18;
            var12 = var4.nextFloat() * 1.0F * var18;
            var1.addParticle(ParticleType.PORTAL, var6, var8, var10, var12, var14, var16);
        }
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(FACING, Direction.byId(var1));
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

