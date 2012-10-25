package net.minecraft.item;

import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.Axis;
import net.minecraft.world.World;

public class WallHangableItem extends Item {
    private final Class decorationClass;

    public WallHangableItem(int var1, Class var2) {
        super(var1);
        this.decorationClass = var2;
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var7 == 0) {
            return false;
        }

        if (var7 == 1) {
            return false;
        }

        int var11 = Axis.DIRECTION_TO_AXIS[var7];
        AbstractDecorationEntity var12 = this.method_4614(var3, var4, var5, var6, var11);
        if (!var2.method_4570(var4, var5, var6, var7, var1)) {
            return false;
        }

        if (var12 != null && var12.isPosValid()) {
            if (!var3.isClient) {
                var3.spawnEntity(var12);
            }

            var1.count--;
        }

        return true;
    }

    private AbstractDecorationEntity method_4614(World var1, int var2, int var3, int var4, int var5) {
        if (this.decorationClass == PaintingEntity.class) {
            return new PaintingEntity(var1, var2, var3, var4, var5);
        } else {
            return this.decorationClass == ItemFrameEntity.class ? new ItemFrameEntity(var1, var2, var3, var4, var5) : null;
        }
    }
}

