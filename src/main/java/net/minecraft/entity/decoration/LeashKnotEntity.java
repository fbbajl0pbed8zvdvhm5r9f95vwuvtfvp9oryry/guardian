package net.minecraft.entity.decoration;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class LeashKnotEntity extends AbstractDecorationEntity {
    public LeashKnotEntity(World var1) {
        super(var1);
    }

    public LeashKnotEntity(World var1, int var2, int var3, int var4) {
        super(var1, var2, var3, var4, 0);
        this.updatePosition(var2 + 0.5, var3 + 0.5, var4 + 0.5);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
    }

    @Override
    public void method_4460(int var1) {
    }

    @Override
    public int getWidth() {
        return 9;
    }

    @Override
    public int getHeight() {
        return 9;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double var1) {
        return var1 < 1024.0;
    }

    @Override
    public void onBreak(Entity var1) {
    }

    @Override
    public boolean saveToNbt(NbtCompound var1) {
        return false;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
    }

    @Override
    public boolean openInventory(PlayerEntity var1) {
        ItemStack var2 = var1.getStackInHand();
        boolean var3 = false;
        if (var2 != null && var2.getItem() == Items.LEAD && !this.world.isClient) {
            double var4 = 7.0;
            List var6 = this.world
                .getEntitiesInBox(
                    MobEntity.class, Box.method_22400().method_22403(this.x - var4, this.y - var4, this.z - var4, this.x + var4, this.y + var4, this.z + var4)
                );
            if (var6 != null) {
                for (MobEntity var8 : var6) {
                    if (var8.isLeashed() && var8.getLeashOwner() == var1) {
                        var8.attachLeash(this, true);
                        var3 = true;
                    }
                }
            }
        }

        if (!this.world.isClient && !var3) {
            this.remove();
            if (var1.abilities.creativeMode) {
                double var9 = 7.0;
                List var10 = this.world
                    .getEntitiesInBox(
                        MobEntity.class,
                        Box.method_22400().method_22403(this.x - var9, this.y - var9, this.z - var9, this.x + var9, this.y + var9, this.z + var9)
                    );
                if (var10 != null) {
                    for (MobEntity var12 : var10) {
                        if (var12.isLeashed() && var12.getLeashOwner() == this) {
                            var12.detachLeash(true, false);
                        }
                    }
                }
            }
        }

        return true;
    }

    @Override
    public boolean isPosValid() {
        return this.world.getBlock(this.field_5329, this.field_5330, this.field_5331).getBlockType() == 11;
    }

    public static LeashKnotEntity method_6103(World var0, int var1, int var2, int var3) {
        LeashKnotEntity var4 = new LeashKnotEntity(var0, var1, var2, var3);
        var4.teleporting = true;
        var0.spawnEntity(var4);
        return var4;
    }

    public static LeashKnotEntity method_6104(World var0, int var1, int var2, int var3) {
        List var4 = var0.getEntitiesInBox(
            LeashKnotEntity.class, Box.method_22400().method_22403(var1 - 1.0, var2 - 1.0, var3 - 1.0, var1 + 1.0, var2 + 1.0, var3 + 1.0)
        );
        if (var4 != null) {
            for (LeashKnotEntity var6 : var4) {
                if (var6.field_5329 == var1 && var6.field_5330 == var2 && var6.field_5331 == var3) {
                    return var6;
                }
            }
        }

        return null;
    }
}

