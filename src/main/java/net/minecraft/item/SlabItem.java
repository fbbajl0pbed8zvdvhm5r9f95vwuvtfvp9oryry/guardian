package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.SlabBlock;
import net.minecraft.client.render.texture.Sprite;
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

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1) {
        return Block.byItem(this).getSprite(Direction.NORTH, var1);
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

        Block var9 = var3.getBlock(var4);
        int var10 = var3.getBlockMetadata(var4);
        int var11 = var10 & 7;
        boolean var12 = (var10 & 8) != 0;
        if ((var5 == Direction.UP && !var12 || var5 == Direction.DOWN && var12) && var9 == this.singleSlab && var11 == var1.getMetadata()) {
            if (var3.isUnobstructed(this.doubleSlab.getCollisionShape(var3, var4)) && var3.setBlockWithMetadata(var4, this.doubleSlab, var11, 3)) {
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
        } else {
            return this.combineSlabs(var1, var2, var3, var4, var5) ? true : super.useOn(var1, var2, var3, var4, var5, var6, var7, var8);
        }
    }

    private boolean combineSlabs(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5) {
        var4 = var4.offset(var5);
        Block var6 = var3.getBlock(var4);
        int var7 = var3.getBlockMetadata(var4);
        int var8 = var7 & 7;
        if (var6 == this.singleSlab && var8 == var1.getMetadata()) {
            if (var3.isUnobstructed(this.doubleSlab.getCollisionShape(var3, var4)) && var3.setBlockWithMetadata(var4, this.doubleSlab, var8, 3)) {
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
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean onPlace(World var1, BlockPos var2, Direction var3, PlayerEntity var4, ItemStack var5) {
        BlockPos var6 = var2;
        Block var7 = var1.getBlock(var2);
        int var8 = var1.getBlockMetadata(var2);
        int var9 = var8 & 7;
        boolean var10 = (var8 & 8) != 0;
        if ((var3 == Direction.UP && !var10 || var3 == Direction.DOWN && var10) && var7 == this.singleSlab && var9 == var5.getMetadata()) {
            return true;
        }

        var2 = var2.offset(var3);
        Block var11 = var1.getBlock(var2);
        int var12 = var1.getBlockMetadata(var2);
        var9 = var12 & 7;
        return var11 == this.singleSlab && var9 == var5.getMetadata() ? true : super.onPlace(var1, var6, var3, var4, var5);
    }
}

