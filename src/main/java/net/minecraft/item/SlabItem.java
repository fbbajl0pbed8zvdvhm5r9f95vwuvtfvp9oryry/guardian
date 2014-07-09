package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.DoubleStoneSlabBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SlabBlock__Half;
import net.minecraft.block.StoneSlabBlock;
import net.minecraft.block.StoneSlabBlock__Variant;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Property;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class SlabItem extends BlockItem {
    private final boolean isDouble;
    private final SlabBlock singleSlab;
    private final SlabBlock doubleSlab;

    public SlabItem(Block var1, SlabBlock var2, SlabBlock var3, boolean var4) {
        super(var1);
        this.singleSlab = var2;
        this.doubleSlab = var3;
        this.isDouble = var4;
        this.setMaxDamage(0);
        this.setHasCustomData(true);
    }

    @Override
    public int getBlockMetadata(int var1) {
        return var1;
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        return this.singleSlab.getName(var1.getMetadata());
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (this.isDouble) {
            return super.useOn(var1, var2, var3, var4, var5, var6, var7, var8);
        }

        if (var1.size == 0) {
            return false;
        }

        if (!var2.canUseItemOn(var4, var5, var1)) {
            return false;
        }

        Object var9 = this.singleSlab.getVariant(var1);
        BlockState var10 = var3.getBlockState(var4);
        if (var10.getBlock() == this.singleSlab) {
            Property var11 = this.singleSlab.getVariantProperty();
            Comparable var12 = var10.get(var11);
            SlabBlock__Half var13 = (SlabBlock__Half)var10.get(SlabBlock.HALF);
            if ((var5 == Direction.UP && var13 == SlabBlock__Half.BOTTOM || var5 == Direction.DOWN && var13 == SlabBlock__Half.TOP) && var12 == var9) {
                BlockState var14 = this.doubleSlab.defaultState().set(var11, var12).set(DoubleStoneSlabBlock.SEAMLESS, false);
                if (var3.isUnobstructed(this.doubleSlab.getCollisionShape(var3, var4, var14)) && var3.setBlockState(var4, var14, 3)) {
                    var3.playSound(
                        var4.getX() + 0.5F,
                        var4.getY() + 0.5F,
                        var4.getZ() + 0.5F,
                        this.doubleSlab.sounds.getPlacing(),
                        (this.doubleSlab.sounds.getVolume() + 1.0F) / 2.0F,
                        this.doubleSlab.sounds.getPitch() * 0.8F
                    );
                    var1.size--;
                }

                return true;
            }
        }

        return this.combineSlabs(var1, var3, var4.offset(var5), var9) ? true : super.useOn(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean onPlace(World var1, BlockPos var2, Direction var3, PlayerEntity var4, ItemStack var5) {
        BlockPos var6 = var2;
        BlockState var7 = var1.getBlockState(var2);
        Block var8 = var7.getBlock();
        if (var8 == this.singleSlab) {
            boolean var9 = var7.get(SlabBlock.HALF) == SlabBlock__Half.TOP;
            int var10 = ((StoneSlabBlock__Variant)var7.get(StoneSlabBlock.VARIANT)).getId();
            if ((var3 == Direction.UP && !var9 || var3 == Direction.DOWN && var9) && var10 == var5.getMetadata()) {
                return true;
            }
        }

        var2 = var2.offset(var3);
        BlockState var12 = var1.getBlockState(var2);
        Block var13 = var12.getBlock();
        return var13 == this.singleSlab && ((StoneSlabBlock__Variant)var12.get(StoneSlabBlock.VARIANT)).getId() == var5.getMetadata()
            ? true
            : super.onPlace(var1, var6, var3, var4, var5);
    }

    private boolean combineSlabs(ItemStack var1, World var2, BlockPos var3, Object var4) {
        BlockState var5 = var2.getBlockState(var3);
        if (var5.getBlock() == this.singleSlab) {
            Comparable var6 = var5.get(this.singleSlab.getVariantProperty());
            if (var6 == var4) {
                BlockState var7 = this.doubleSlab.defaultState().set(this.singleSlab.getVariantProperty(), var6);
                if (var2.isUnobstructed(this.doubleSlab.getCollisionShape(var2, var3, var7)) && var2.setBlockState(var3, var7, 3)) {
                    var2.playSound(
                        var3.getX() + 0.5F,
                        var3.getY() + 0.5F,
                        var3.getZ() + 0.5F,
                        this.doubleSlab.sounds.getPlacing(),
                        (this.doubleSlab.sounds.getVolume() + 1.0F) / 2.0F,
                        this.doubleSlab.sounds.getPitch() * 0.8F
                    );
                    var1.size--;
                }

                return true;
            }
        }

        return false;
    }
}

