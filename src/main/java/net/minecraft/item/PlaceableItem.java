package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

public class PlaceableItem extends Item {
    private int field_4402;

    public PlaceableItem(int var1, Block var2) {
        super(var1);
        this.field_4402 = var2.id;
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        int var11 = var3.getBlock(var4, var5, var6);
        if (var11 == Block.SNOW_LAYER.id && (var3.getBlockData(var4, var5, var6) & 7) < 1) {
            var7 = 1;
        } else if (var11 != Block.VINE.id && var11 != Block.TALLGRASS.id && var11 != Block.DEADBUSH.id) {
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
        }

        if (!var2.method_4570(var4, var5, var6, var7, var1)) {
            return false;
        }

        if (var1.count == 0) {
            return false;
        }

        if (var3.method_3602(this.field_4402, var4, var5, var6, false, var7, null, var1)) {
            Block var12 = Block.BLOCKS[this.field_4402];
            int var13 = var12.method_4185(var3, var4, var5, var6, var7, var8, var9, var10, 0);
            if (var3.method_4721(var4, var5, var6, this.field_4402, var13, 3)) {
                if (var3.getBlock(var4, var5, var6) == this.field_4402) {
                    Block.BLOCKS[this.field_4402].method_419(var3, var4, var5, var6, var2, var1);
                    Block.BLOCKS[this.field_4402].method_4186(var3, var4, var5, var6, var13);
                }

                var3.playSound(
                    var4 + 0.5F,
                    var5 + 0.5F,
                    var6 + 0.5F,
                    var12.soundGroup.getPlaceId(),
                    (var12.soundGroup.getVolume() + 1.0F) / 2.0F,
                    var12.soundGroup.getPitch() * 0.8F
                );
                var1.count--;
            }
        }

        return true;
    }
}

