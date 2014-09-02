package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2192;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SlabBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class StoneSlabItem extends BlockItem {
    private final SlabBlock singleSlab;
    private final SlabBlock doubleSlab;

    public StoneSlabItem(Block var1, SlabBlock var2, SlabBlock var3) {
        super(var1);
        this.singleSlab = var2;
        this.doubleSlab = var3;
        this.setMaxDamage(0);
        this.setUnbreakable(true);
    }

    @Override
    public int getMeta(int var1) {
        return var1;
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        return this.singleSlab.getVariantTranslationKey(var1.getData());
    }

    @Override
    public boolean use(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var1.count == 0) {
            return false;
        }

        if (!var2.canModify(var4.offset(var5), var5, var1)) {
            return false;
        }

        Object var9 = this.singleSlab.getSlabType(var1);
        BlockState var10 = var3.getBlockState(var4);
        if (var10.getBlock() == this.singleSlab) {
            Property var11 = this.singleSlab.getSlabProperty();
            Comparable var12 = var10.get(var11);
            class_2192 var13 = (class_2192)var10.get(SlabBlock.HALF);
            if ((var5 == Direction.UP && var13 == class_2192.BOTTOM || var5 == Direction.DOWN && var13 == class_2192.TOP) && var12 == var9) {
                BlockState var14 = this.doubleSlab.getDefaultState().with(var11, var12);
                if (var3.hasEntityIn(this.doubleSlab.getCollisionBox(var3, var4, var14)) && var3.setBlockState(var4, var14, 3)) {
                    var3.playSound(
                        var4.getX() + 0.5F,
                        var4.getY() + 0.5F,
                        var4.getZ() + 0.5F,
                        this.doubleSlab.soundGroup.getPlaceId(),
                        (this.doubleSlab.soundGroup.getVolume() + 1.0F) / 2.0F,
                        this.doubleSlab.soundGroup.getPitch() * 0.8F
                    );
                    var1.count--;
                }

                return true;
            }
        }

        return this.doubleSlab(var1, var3, var4.offset(var5), var9) ? true : super.use(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean canPlaceItemBlock(World var1, BlockPos var2, Direction var3, PlayerEntity var4, ItemStack var5) {
        BlockPos var6 = var2;
        Property var7 = this.singleSlab.getSlabProperty();
        Object var8 = this.singleSlab.getSlabType(var5);
        BlockState var9 = var1.getBlockState(var2);
        if (var9.getBlock() == this.singleSlab) {
            boolean var10 = var9.get(SlabBlock.HALF) == class_2192.TOP;
            if ((var3 == Direction.UP && !var10 || var3 == Direction.DOWN && var10) && var8 == var9.get(var7)) {
                return true;
            }
        }

        var2 = var2.offset(var3);
        BlockState var12 = var1.getBlockState(var2);
        return var12.getBlock() == this.singleSlab && var8 == var12.get(var7) ? true : super.canPlaceItemBlock(var1, var6, var3, var4, var5);
    }

    private boolean doubleSlab(ItemStack var1, World var2, BlockPos var3, Object var4) {
        BlockState var5 = var2.getBlockState(var3);
        if (var5.getBlock() == this.singleSlab) {
            Comparable var6 = var5.get(this.singleSlab.getSlabProperty());
            if (var6 == var4) {
                BlockState var7 = this.doubleSlab.getDefaultState().with(this.singleSlab.getSlabProperty(), var6);
                if (var2.hasEntityIn(this.doubleSlab.getCollisionBox(var2, var3, var7)) && var2.setBlockState(var3, var7, 3)) {
                    var2.playSound(
                        var3.getX() + 0.5F,
                        var3.getY() + 0.5F,
                        var3.getZ() + 0.5F,
                        this.doubleSlab.soundGroup.getPlaceId(),
                        (this.doubleSlab.soundGroup.getVolume() + 1.0F) / 2.0F,
                        this.doubleSlab.soundGroup.getPitch() * 0.8F
                    );
                    var1.count--;
                }

                return true;
            }
        }

        return false;
    }
}

