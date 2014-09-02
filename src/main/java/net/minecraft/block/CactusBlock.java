package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2560;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class CactusBlock extends Block {
    public static final IntProperty AGE = IntProperty.of("age", 0, 15);

    protected CactusBlock() {
        super(Material.CACTUS);
        this.setDefaultState(this.stateManager.getDefaultState().with(AGE, 0));
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        BlockPos var5 = var2.up();
        if (var1.isAir(var5)) {
            int var6 = 1;

            while (var1.getBlockState(var2.down(var6)).getBlock() == this) {
                var6++;
            }

            if (var6 < 3) {
                int var7 = (Integer)var3.get(AGE);
                if (var7 == 15) {
                    var1.setBlockState(var5, this.getDefaultState());
                    BlockState var8 = var3.with(AGE, 0);
                    var1.setBlockState(var2, var8, 4);
                    this.neighborUpdate(var1, var5, var8, this);
                } else {
                    var1.setBlockState(var2, var3.with(AGE, var7 + 1), 4);
                }
            }
        }
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        float var4 = 0.0625F;
        return new Box(var2.getX() + var4, var2.getY(), var2.getZ() + var4, var2.getX() + 1 - var4, var2.getY() + 1 - var4, var2.getZ() + 1 - var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getSelectionBox(World var1, BlockPos var2) {
        float var3 = 0.0625F;
        return new Box(var2.getX() + var3, var2.getY(), var2.getZ() + var3, var2.getX() + 1 - var3, var2.getY() + 1, var2.getZ() + 1 - var3);
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        return super.canBePlacedAtPos(var1, var2) ? this.canPlaceCactusAt(var1, var2) : false;
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!this.canPlaceCactusAt(var1, var2)) {
            var1.removeBlock(var2, true);
        }
    }

    public boolean canPlaceCactusAt(World var1, BlockPos var2) {
        for (Direction var4 : class_2560.HORIZONTAL) {
            if (var1.getBlockState(var2.offset(var4)).getBlock().getMaterial().isSolid()) {
                return false;
            }
        }

        Block var5 = var1.getBlockState(var2.down()).getBlock();
        return var5 == Blocks.CACTUS || var5 == Blocks.SAND;
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, BlockState var3, Entity var4) {
        var4.damage(DamageSource.CACTUS, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(AGE, var1);
    }

    @Override
    public int getData(BlockState var1) {
        return (Integer)var1.get(AGE);
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, AGE);
    }
}

