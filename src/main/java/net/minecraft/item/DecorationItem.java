package net.minecraft.item;

import net.minecraft.entity.decoration.DecorationEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Facings;
import net.minecraft.world.World;

public class DecorationItem extends Item {
    private final Class type;

    public DecorationItem(Class var1) {
        this.type = var1;
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var5 == Direction.DOWN) {
            return false;
        }

        if (var5 == Direction.UP) {
            return false;
        }

        int var9 = Facings.FROM_DIR[var5.getId()];
        DecorationEntity var10 = this.place(var3, var4, var9);
        if (!var2.canUseItemOn(var4, var5, var1)) {
            return false;
        }

        if (var10 != null && var10.canSurvive()) {
            if (!var3.isClient) {
                var3.addEntity(var10);
            }

            var1.size--;
        }

        return true;
    }

    private DecorationEntity place(World var1, BlockPos var2, int var3) {
        if (this.type == PaintingEntity.class) {
            return new PaintingEntity(var1, var2.getX(), var2.getY(), var2.getZ(), var3);
        } else {
            return this.type == ItemFrameEntity.class ? new ItemFrameEntity(var1, var2.getX(), var2.getY(), var2.getZ(), var3) : null;
        }
    }
}

