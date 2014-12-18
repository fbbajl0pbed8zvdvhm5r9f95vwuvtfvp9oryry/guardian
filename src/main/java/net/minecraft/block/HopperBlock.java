package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4634;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class HopperBlock extends BlockWithEntity {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", new class_4634());
    public static final BooleanProperty ENABLED = BooleanProperty.of("enabled");

    public HopperBlock() {
        super(Material.IRON, MaterialColor.STONE);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.DOWN).with(ENABLED, true));
        this.setItemGroup(ItemGroup.REDSTONE);
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void appendCollisionBoxes(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.625F, 1.0F);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
        float var7 = 0.125F;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, var7, 1.0F, 1.0F);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var7);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
        this.setBoundingBox(1.0F - var7, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
        this.setBoundingBox(0.0F, 0.0F, 1.0F - var7, 1.0F, 1.0F, 1.0F);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        Direction var9 = var3.getOpposite();
        if (var9 == Direction.UP) {
            var9 = Direction.DOWN;
        }

        return this.getDefaultState().with(FACING, var9).with(ENABLED, true);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new HopperBlockEntity();
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        super.onPlaced(var1, var2, var3, var4, var5);
        if (var5.hasCustomName()) {
            BlockEntity var6 = var1.getBlockEntity(var2);
            if (var6 instanceof HopperBlockEntity) {
                ((HopperBlockEntity)var6).setCustomName(var5.getCustomName());
            }
        }
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        this.updateEnabled(var1, var2, var3);
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        BlockEntity var9 = var1.getBlockEntity(var2);
        if (var9 instanceof HopperBlockEntity) {
            var4.openInventory((HopperBlockEntity)var9);
            var4.incrementStat(Stats.INTERACTIONS_WITH_HOPPER);
        }

        return true;
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        this.updateEnabled(var1, var2, var3);
    }

    private void updateEnabled(World var1, BlockPos var2, BlockState var3) {
        boolean var4 = !var1.isReceivingRedstonePower(var2);
        if (var4 != (Boolean)var3.get(ENABLED)) {
            var1.setBlockState(var2, var3.with(ENABLED, var4), 4);
        }
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        BlockEntity var4 = var1.getBlockEntity(var2);
        if (var4 instanceof HopperBlockEntity) {
            ItemScatterer.spawn(var1, var2, (HopperBlockEntity)var4);
            var1.updateHorizontalAdjacent(var2, this);
        }

        super.onBreaking(var1, var2, var3);
    }

    @Override
    public int getBlockType() {
        return 3;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isSideInvisible(BlockView var1, BlockPos var2, Direction var3) {
        return true;
    }

    public static Direction getDirection(int var0) {
        return Direction.getById(var0 & 7);
    }

    public static boolean isEnabled(int var0) {
        return (var0 & 8) != 8;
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
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT_MIPPED;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(FACING, getDirection(var1)).with(ENABLED, isEnabled(var1));
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getId();
        if (!(Boolean)var1.get(ENABLED)) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING, ENABLED);
    }
}

