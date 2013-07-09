package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SignItem extends Item {
    public SignItem(int var1) {
        super(var1);
        this.maxStackSize = 16;
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var7 == 0) {
            return false;
        }

        if (!var3.getMaterial(var4, var5, var6).isSolid()) {
            return false;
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

        if (!var2.canUseItemOn(var4, var5, var6, var7, var1)) {
            return false;
        }

        if (!Block.STANDING_SIGN.canBePlaced(var3, var4, var5, var6)) {
            return false;
        }

        if (var3.isMultiplayer) {
            return true;
        }

        if (var7 == 1) {
            int var11 = MathHelper.floor((var2.yaw + 180.0F) * 16.0F / 360.0F + 0.5) & 15;
            var3.setBlockWithMetadata(var4, var5, var6, Block.STANDING_SIGN.id, var11, 3);
        } else {
            var3.setBlockWithMetadata(var4, var5, var6, Block.WALL_SIGN.id, var7, 3);
        }

        var1.size--;
        SignBlockEntity var12 = (SignBlockEntity)var3.getBlockEntity(var4, var5, var6);
        if (var12 != null) {
            var2.openSignEditor(var12);
        }

        return true;
    }
}

