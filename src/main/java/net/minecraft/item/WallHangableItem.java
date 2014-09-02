package net.minecraft.item;

import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class WallHangableItem extends Item {
    private final Class decorationClass;

    public WallHangableItem(Class var1) {
        this.decorationClass = var1;
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public boolean use(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var5 == Direction.DOWN) {
            return false;
        }

        if (var5 == Direction.UP) {
            return false;
        }

        BlockPos var9 = var4.offset(var5);
        if (!var2.canModify(var9, var5, var1)) {
            return false;
        }

        AbstractDecorationEntity var10 = this.createEntity(var3, var9, var5);
        if (var10 != null && var10.isPosValid()) {
            if (!var3.isClient) {
                var3.spawnEntity(var10);
            }

            var1.count--;
        }

        return true;
    }

    private AbstractDecorationEntity createEntity(World var1, BlockPos var2, Direction var3) {
        if (this.decorationClass == PaintingEntity.class) {
            return new PaintingEntity(var1, var2, var3);
        } else {
            return this.decorationClass == ItemFrameEntity.class ? new ItemFrameEntity(var1, var2, var3) : null;
        }
    }
}

