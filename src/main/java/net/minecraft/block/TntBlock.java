package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.Item;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public class TntBlock extends Block {
    public TntBlock(int var1, int var2) {
        super(var1, var2, Material.TNT);
        this.setItemGroup(ItemGroup.REDSTONE);
    }

    @Override
    public int method_395(int var1) {
        if (var1 == 0) {
            return this.field_439 + 2;
        } else {
            return var1 == 1 ? this.field_439 + 1 : this.field_439;
        }
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        super.breakNaturally(var1, var2, var3, var4);
        if (var1.isAnyFacePowered(var2, var3, var4)) {
            this.onDestroyed(var1, var2, var3, var4, 1);
            var1.method_3690(var2, var3, var4, 0);
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        if (var5 > 0 && Block.BLOCKS[var5].emitsRedstonePower() && var1.isAnyFacePowered(var2, var3, var4)) {
            this.onDestroyed(var1, var2, var3, var4, 1);
            var1.method_3690(var2, var3, var4, 0);
        }
    }

    @Override
    public int getDropCount(Random var1) {
        return 1;
    }

    @Override
    public void method_468(World var1, int var2, int var3, int var4) {
        if (!var1.isClient) {
            TntEntity var5 = new TntEntity(var1, var2 + 0.5F, var3 + 0.5F, var4 + 0.5F);
            var5.fuseTimer = var1.random.nextInt(var5.fuseTimer / 4) + var5.fuseTimer / 8;
            var1.spawnEntity(var5);
        }
    }

    @Override
    public void onDestroyed(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.isClient) {
            if ((var5 & 1) == 1) {
                TntEntity var6 = new TntEntity(var1, var2 + 0.5F, var3 + 0.5F, var4 + 0.5F);
                var1.spawnEntity(var6);
                var1.playSound(var6, "random.fuse", 1.0F, 1.0F);
            }
        }
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var5.getMainHandStack() != null && var5.getMainHandStack().id == Item.FLINT_AND_STEEL.id) {
            this.onDestroyed(var1, var2, var3, var4, 1);
            var1.method_3690(var2, var3, var4, 0);
            return true;
        } else {
            return super.onActivated(var1, var2, var3, var4, var5, var6, var7, var8, var9);
        }
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        if (var5 instanceof AbstractArrowEntity && !var1.isClient) {
            AbstractArrowEntity var6 = (AbstractArrowEntity)var5;
            if (var6.isOnFire()) {
                this.onDestroyed(var1, var2, var3, var4, 1);
                var1.method_3690(var2, var3, var4, 0);
            }
        }
    }

    @Override
    public boolean shouldDropItemsOnExplosion(Explosion var1) {
        return false;
    }
}

