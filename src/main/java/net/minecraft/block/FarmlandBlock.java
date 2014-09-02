package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2180;
import net.minecraft.class_2553;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class FarmlandBlock extends Block {
    public static final IntProperty MOISTURE = IntProperty.of("moisture", 0, 7);

    protected FarmlandBlock() {
        super(Material.DIRT);
        this.setDefaultState(this.stateManager.getDefaultState().with(MOISTURE, 0));
        this.setTickRandomly(true);
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.9375F, 1.0F);
        this.setOpacity(255);
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        return new Box(var2.getX(), var2.getY(), var2.getZ(), var2.getX() + 1, var2.getY() + 1, var2.getZ() + 1);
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
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        int var5 = (Integer)var3.get(MOISTURE);
        if (!this.isWatered(var1, var2) && !var1.hasRain(var2.up())) {
            if (var5 > 0) {
                var1.setBlockState(var2, var3.with(MOISTURE, var5 - 1), 2);
            } else if (!this.hasCrop(var1, var2)) {
                var1.setBlockState(var2, Blocks.DIRT.getDefaultState());
            }
        } else if (var5 < 7) {
            var1.setBlockState(var2, var3.with(MOISTURE, 7), 2);
        }
    }

    @Override
    public void onLandedUpon(World var1, BlockPos var2, Entity var3, float var4) {
        if (var3 instanceof LivingEntity) {
            if (!var1.isClient && var1.random.nextFloat() < var4 - 0.5F) {
                if (!(var3 instanceof PlayerEntity) && !var1.getGameRules().getBoolean("mobGriefing")) {
                    return;
                }

                var1.setBlockState(var2, Blocks.DIRT.getDefaultState());
            }

            super.onLandedUpon(var1, var2, var3, var4);
        }
    }

    private boolean hasCrop(World var1, BlockPos var2) {
        Block var3 = var1.getBlockState(var2.up()).getBlock();
        return var3 instanceof CropBlock || var3 instanceof StemBlock;
    }

    private boolean isWatered(World var1, BlockPos var2) {
        for (class_2553 var4 : BlockPos.mutableIterate(var2.add(-4, 0, -4), var2.add(4, 1, 4))) {
            if (var1.getBlockState(var4).getBlock().getMaterial() == Material.WATER) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        super.neighborUpdate(var1, var2, var3, var4);
        if (var1.getBlockState(var2.up()).getBlock().getMaterial().isSolid()) {
            var1.setBlockState(var2, Blocks.DIRT.getDefaultState());
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Blocks.DIRT.getDropItem(Blocks.DIRT.getDefaultState().with(DirtBlock.VARIANT, class_2180.DIRT), var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.fromBlock(Blocks.DIRT);
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(MOISTURE, var1 & 7);
    }

    @Override
    public int getData(BlockState var1) {
        return (Integer)var1.get(MOISTURE);
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, MOISTURE);
    }
}

