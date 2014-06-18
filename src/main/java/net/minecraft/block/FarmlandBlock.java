package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class FarmlandBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "moisture0", "moisture1", "moisture2", "moisture3", "moisture4", "moisture5", "moisture6", "moisture7"
    );
    public static final IntegerProperty MOISTURE = IntegerProperty.of("moisture", 0, 7);

    protected FarmlandBlock() {
        super(Material.DIRT);
        this.setTicksRandomly(true);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.9375F, 1.0F);
        this.setOpacity(255);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        return new Box(var2.getX(), var2.getY(), var2.getZ(), var2.getX() + 1, var2.getY() + 1, var2.getZ() + 1);
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        int var5 = (Integer)var3.get(MOISTURE);
        if (!this.isNearWater(var1, var2) && !var1.isRaining(var2.up())) {
            if (var5 > 0) {
                var1.setBlockState(var2, var3.set(MOISTURE, var5 - 1), 2);
            } else if (!this.isUnderCrop(var1, var2)) {
                var1.setBlock(var2, Blocks.DIRT);
            }
        } else if (var5 < 7) {
            var1.setBlockState(var2, var3.set(MOISTURE, 7), 2);
        }
    }

    @Override
    public void onFallenOn(World var1, BlockPos var2, Entity var3, float var4) {
        if (var3 instanceof LivingEntity) {
            if (!var1.isClient && var1.random.nextFloat() < var4 - 0.5F) {
                if (!(var3 instanceof PlayerEntity) && !var1.getGameRules().getBoolean("mobGriefing")) {
                    return;
                }

                var1.setBlock(var2, Blocks.DIRT);
            }

            super.onFallenOn(var1, var2, var3, var4);
        }
    }

    private boolean isUnderCrop(World var1, BlockPos var2) {
        Block var3 = var1.getBlock(var2.up());
        return var3 instanceof WheatBlock || var3 instanceof StemBlock;
    }

    private boolean isNearWater(World var1, BlockPos var2) {
        for (int var3 = -4; var3 <= 4; var3++) {
            for (int var4 = 0; var4 <= 1; var4++) {
                for (int var5 = -4; var5 <= 4; var5++) {
                    if (var1.getBlock(var2.add(var3, var4, var5)).getMaterial() == Material.WATER) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        super.neighborChanged(var1, var2, var3, var4);
        Material var5 = var1.getBlock(var2.up()).getMaterial();
        if (var5.isSolid()) {
            var1.setBlock(var2, Blocks.DIRT);
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Blocks.DIRT.getDropItem(Blocks.DIRT.stateDefinition().any().set(DirtBlock.VARIANT, DirtBlock__Variant.DIRT), var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.byBlock(Blocks.DIRT);
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(MOISTURE, var3 & 7);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(MOISTURE);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, MOISTURE);
    }
}

