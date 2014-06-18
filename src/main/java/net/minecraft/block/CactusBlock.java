package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class CactusBlock extends Block {
    private static final IntegerProperty AGE = IntegerProperty.of("age", 0, 15);

    protected CactusBlock() {
        super(Material.CACTUS);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        BlockPos var5 = var2.up();
        if (var1.isAir(var5)) {
            int var6 = 1;

            while (var1.getBlock(var2.down(var6)) == this) {
                var6++;
            }

            if (var6 < 3) {
                int var7 = (Integer)var3.get(AGE);
                if (var7 == 15) {
                    var1.setBlock(var5, this);
                    BlockState var8 = var3.set(AGE, 0);
                    var1.setBlockState(var2, var8, 4);
                    this.neighborChanged(var1, var5, var8, this);
                } else {
                    var1.setBlockState(var2, var3.set(AGE, var7 + 1), 4);
                }
            }
        }
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        float var4 = 0.0625F;
        return new Box(var2.getX() + var4, var2.getY(), var2.getZ() + var4, var2.getX() + 1 - var4, var2.getY() + 1 - var4, var2.getZ() + 1 - var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, BlockPos var2) {
        float var3 = 0.0625F;
        return new Box(var2.getX() + var3, var2.getY(), var2.getZ() + var3, var2.getX() + 1 - var3, var2.getY() + 1, var2.getZ() + 1 - var3);
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return !super.canBePlaced(var1, var2) ? false : this.canSurvive(var1, var2);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!this.canSurvive(var1, var2)) {
            var1.breakBlock(var2, true);
        }
    }

    public boolean canSurvive(World var1, BlockPos var2) {
        for (Direction var6 : Direction__Plane.HORIZONTAL.get()) {
            if (var1.getBlock(var2.offset(var6)).getMaterial().isSolid()) {
                return false;
            }
        }

        Block var7 = var1.getBlock(var2.down());
        return var7 == Blocks.CACTUS || var7 == Blocks.SAND;
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, BlockState var3, Entity var4) {
        var4.takeDamage(DamageSource.CACTUS, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(AGE, var3);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(AGE);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE);
    }
}

