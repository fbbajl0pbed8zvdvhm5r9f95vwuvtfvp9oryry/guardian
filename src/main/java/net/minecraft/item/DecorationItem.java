package net.minecraft.item;

import net.minecraft.entity.decoration.DecorationEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.util.math.Facings;
import net.minecraft.world.World;

public class DecorationItem extends Item {
    private final Class<? extends DecorationEntity> type;

    public DecorationItem(int var1, Class<? extends DecorationEntity> var2) {
        super(var1);
        this.type = var2;
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var7 == 0) {
            return false;
        }

        if (var7 == 1) {
            return false;
        }

        int var11 = Facings.FROM_DIR[var7];
        DecorationEntity var12 = this.place(var3, var4, var5, var6, var11);
        if (!var2.canUseItemOn(var4, var5, var6, var7, var1)) {
            return false;
        }

        if (var12 != null && var12.canSurvive()) {
            if (!var3.isMultiplayer) {
                var3.addEntity(var12);
            }

            var1.size--;
        }

        return true;
    }

    private DecorationEntity place(World var1, int var2, int var3, int var4, int var5) {
        if (this.type == PaintingEntity.class) {
            return new PaintingEntity(var1, var2, var3, var4, var5);
        } else {
            return this.type == ItemFrameEntity.class ? new ItemFrameEntity(var1, var2, var3, var4, var5) : null;
        }
    }
}

