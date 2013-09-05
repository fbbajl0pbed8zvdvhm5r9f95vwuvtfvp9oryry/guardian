package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.SlabBlock;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.entity.living.player.PlayerEntity;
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
        return Block.byItem(this).getSprite(2, var1);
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
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (this.isDouble) {
            return super.useOn(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10);
        }

        if (var1.size == 0) {
            return false;
        }

        if (!var2.canUseItemOn(var4, var5, var6, var7, var1)) {
            return false;
        }

        Block var11 = var3.getBlock(var4, var5, var6);
        int var12 = var3.getBlockMetadata(var4, var5, var6);
        int var13 = var12 & 7;
        boolean var14 = (var12 & 8) != 0;
        if ((var7 == 1 && !var14 || var7 == 0 && var14) && var11 == this.singleSlab && var13 == var1.getMetadata()) {
            if (var3.isUnobstructed(this.doubleSlab.getCollisionShape(var3, var4, var5, var6))
                && var3.setBlockWithMetadata(var4, var5, var6, this.doubleSlab, var13, 3)) {
                var3.playSound(
                    var4 + 0.5F,
                    var5 + 0.5F,
                    var6 + 0.5F,
                    this.doubleSlab.sounds.getPlacing(),
                    (this.doubleSlab.sounds.getVolume() + 1.0F) / 2.0F,
                    this.doubleSlab.sounds.getPitch() * 0.8F,
                    SoundCategory.BLOCKS
                );
                var1.size--;
            }

            return true;
        } else {
            return this.combineSlabs(var1, var2, var3, var4, var5, var6, var7)
                ? true
                : super.useOn(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10);
        }
    }

    private boolean combineSlabs(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7) {
        if (var7 == 0) {
            var5--;
        }

        if (var7 == 1) {
            var5++;
        }

        if (var7 == 2) {
            var6--;
        }

        if (var7 == 3) {
            var6++;
        }

        if (var7 == 4) {
            var4--;
        }

        if (var7 == 5) {
            var4++;
        }

        Block var8 = var3.getBlock(var4, var5, var6);
        int var9 = var3.getBlockMetadata(var4, var5, var6);
        int var10 = var9 & 7;
        if (var8 == this.singleSlab && var10 == var1.getMetadata()) {
            if (var3.isUnobstructed(this.doubleSlab.getCollisionShape(var3, var4, var5, var6))
                && var3.setBlockWithMetadata(var4, var5, var6, this.doubleSlab, var10, 3)) {
                var3.playSound(
                    var4 + 0.5F,
                    var5 + 0.5F,
                    var6 + 0.5F,
                    this.doubleSlab.sounds.getPlacing(),
                    (this.doubleSlab.sounds.getVolume() + 1.0F) / 2.0F,
                    this.doubleSlab.sounds.getPitch() * 0.8F,
                    SoundCategory.BLOCKS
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
    public boolean onPlace(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6, ItemStack var7) {
        int var8 = var2;
        int var9 = var3;
        int var10 = var4;
        Block var11 = var1.getBlock(var2, var3, var4);
        int var12 = var1.getBlockMetadata(var2, var3, var4);
        int var13 = var12 & 7;
        boolean var14 = (var12 & 8) != 0;
        if ((var5 == 1 && !var14 || var5 == 0 && var14) && var11 == this.singleSlab && var13 == var7.getMetadata()) {
            return true;
        }

        if (var5 == 0) {
            var3--;
        }

        if (var5 == 1) {
            var3++;
        }

        if (var5 == 2) {
            var4--;
        }

        if (var5 == 3) {
            var4++;
        }

        if (var5 == 4) {
            var2--;
        }

        if (var5 == 5) {
            var2++;
        }

        Block var15 = var1.getBlock(var2, var3, var4);
        int var16 = var1.getBlockMetadata(var2, var3, var4);
        var13 = var16 & 7;
        return var15 == this.singleSlab && var13 == var7.getMetadata() ? true : super.onPlace(var1, var8, var9, var10, var5, var6, var7);
    }
}

