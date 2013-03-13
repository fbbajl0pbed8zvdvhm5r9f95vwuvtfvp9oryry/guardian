package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.SlabBlock;
import net.minecraft.client.Texture;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

public class StoneSlabItem extends BlockItem {
    private final boolean field_4398;
    private final SlabBlock singleSlab;
    private final SlabBlock doubleSlab;

    public StoneSlabItem(int var1, SlabBlock var2, SlabBlock var3, boolean var4) {
        super(var1);
        this.singleSlab = var2;
        this.doubleSlab = var3;
        this.field_4398 = var4;
        this.setMaxDamage(0);
        this.setUnbreakable(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1) {
        return Block.BLOCKS[this.id].getTexture(2, var1);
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
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (this.field_4398) {
            return super.method_3355(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10);
        }

        if (var1.count == 0) {
            return false;
        }

        if (!var2.method_4570(var4, var5, var6, var7, var1)) {
            return false;
        }

        int var11 = var3.getBlock(var4, var5, var6);
        int var12 = var3.getBlockData(var4, var5, var6);
        int var13 = var12 & 7;
        boolean var14 = (var12 & 8) != 0;
        if ((var7 == 1 && !var14 || var7 == 0 && var14) && var11 == this.singleSlab.id && var13 == var1.getData()) {
            if (var3.hasEntityIn(this.doubleSlab.getBoundingBox(var3, var4, var5, var6)) && var3.method_4721(var4, var5, var6, this.doubleSlab.id, var13, 3)) {
                var3.playSound(
                    var4 + 0.5F,
                    var5 + 0.5F,
                    var6 + 0.5F,
                    this.doubleSlab.soundGroup.getPlaceId(),
                    (this.doubleSlab.soundGroup.getVolume() + 1.0F) / 2.0F,
                    this.doubleSlab.soundGroup.getPitch() * 0.8F
                );
                var1.count--;
            }

            return true;
        } else {
            return this.method_3462(var1, var2, var3, var4, var5, var6, var7)
                ? true
                : super.method_3355(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10);
        }
    }

    private boolean method_3462(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7) {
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

        int var8 = var3.getBlock(var4, var5, var6);
        int var9 = var3.getBlockData(var4, var5, var6);
        int var10 = var9 & 7;
        if (var8 == this.singleSlab.id && var10 == var1.getData()) {
            if (var3.hasEntityIn(this.doubleSlab.getBoundingBox(var3, var4, var5, var6)) && var3.method_4721(var4, var5, var6, this.doubleSlab.id, var10, 3)) {
                var3.playSound(
                    var4 + 0.5F,
                    var5 + 0.5F,
                    var6 + 0.5F,
                    this.doubleSlab.soundGroup.getPlaceId(),
                    (this.doubleSlab.soundGroup.getVolume() + 1.0F) / 2.0F,
                    this.doubleSlab.soundGroup.getPitch() * 0.8F
                );
                var1.count--;
            }

            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean method_3463(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6, ItemStack var7) {
        int var8 = var2;
        int var9 = var3;
        int var10 = var4;
        int var11 = var1.getBlock(var2, var3, var4);
        int var12 = var1.getBlockData(var2, var3, var4);
        int var13 = var12 & 7;
        boolean var14 = (var12 & 8) != 0;
        if ((var5 == 1 && !var14 || var5 == 0 && var14) && var11 == this.singleSlab.id && var13 == var7.getData()) {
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

        var11 = var1.getBlock(var2, var3, var4);
        var12 = var1.getBlockData(var2, var3, var4);
        var13 = var12 & 7;
        var14 = (var12 & 8) != 0;
        return var11 == this.singleSlab.id && var13 == var7.getData() ? true : super.method_3463(var1, var8, var9, var10, var5, var6, var7);
    }
}

