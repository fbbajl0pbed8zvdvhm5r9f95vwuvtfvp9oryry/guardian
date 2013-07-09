package net.minecraft.entity.decoration;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class LeadKnotEntity extends DecorationEntity {
    public LeadKnotEntity(World var1) {
        super(var1);
    }

    public LeadKnotEntity(World var1, int var2, int var3, int var4) {
        super(var1, var2, var3, var4, 0);
        this.setPosition(var2 + 0.5, var3 + 0.5, var4 + 0.5);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
    }

    @Override
    public void setDirection(int var1) {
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
    public void onAttack(Entity var1) {
    }

    @Override
    public boolean writeNbtIfNotMount(NbtCompound var1) {
        return false;
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
    }

    @Override
    public boolean interact(PlayerEntity var1) {
        ItemStack var2 = var1.getDisplayItemInHand();
        boolean var3 = false;
        if (var2 != null && var2.id == Item.LEAD.id && !this.world.isMultiplayer) {
            double var4 = 7.0;
            List var6 = this.world
                .getEntitiesOfType(
                    MobEntity.class, Box.getPool().create(this.x - var4, this.y - var4, this.z - var4, this.x + var4, this.y + var4, this.z + var4)
                );
            if (var6 != null) {
                for (MobEntity var8 : var6) {
                    if (var8.isLeashed() && var8.getLeashHolder() == var1) {
                        var8.attachLeash(this, true);
                        var3 = true;
                    }
                }
            }
        }

        if (!this.world.isMultiplayer && !var3) {
            this.remove();
            if (var1.abilities.creativeMode) {
                double var9 = 7.0;
                List var10 = this.world
                    .getEntitiesOfType(
                        MobEntity.class, Box.getPool().create(this.x - var9, this.y - var9, this.z - var9, this.x + var9, this.y + var9, this.z + var9)
                    );
                if (var10 != null) {
                    for (MobEntity var12 : var10) {
                        if (var12.isLeashed() && var12.getLeashHolder() == this) {
                            var12.detachLeash(true, false);
                        }
                    }
                }
            }
        }

        return true;
    }

    @Override
    public boolean canSurvive() {
        int var1 = this.world.getBlock(this.blockX, this.blockY, this.blockZ);
        return Block.BY_ID[var1] != null && Block.BY_ID[var1].getRenderType() == 11;
    }

    public static LeadKnotEntity attatch(World var0, int var1, int var2, int var3) {
        LeadKnotEntity var4 = new LeadKnotEntity(var0, var1, var2, var3);
        var4.teleporting = true;
        var0.addEntity(var4);
        return var4;
    }

    public static LeadKnotEntity getOrCreate(World var0, int var1, int var2, int var3) {
        List var4 = var0.getEntitiesOfType(LeadKnotEntity.class, Box.getPool().create(var1 - 1.0, var2 - 1.0, var3 - 1.0, var1 + 1.0, var2 + 1.0, var3 + 1.0));
        Object var5 = null;
        if (var4 != null) {
            for (LeadKnotEntity var7 : var4) {
                if (var7.blockX == var1 && var7.blockY == var2 && var7.blockZ == var3) {
                    return var7;
                }
            }
        }

        return null;
    }
}

