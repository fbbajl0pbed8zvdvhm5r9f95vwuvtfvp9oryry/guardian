package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.Item;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public class TntBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Texture top;
    @Environment(EnvType.CLIENT)
    private Texture bottom;

    public TntBlock(int var1) {
        super(var1, Material.TNT);
        this.setItemGroup(ItemGroup.REDSTONE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var1 == 0) {
            return this.bottom;
        } else {
            return var1 == 1 ? this.top : this.side;
        }
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        super.breakNaturally(var1, var2, var3, var4);
        if (var1.isAnyFacePowered(var2, var3, var4)) {
            this.onDestroyed(var1, var2, var3, var4, 1);
            var1.method_4722(var2, var3, var4);
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        if (var1.isAnyFacePowered(var2, var3, var4)) {
            this.onDestroyed(var1, var2, var3, var4, 1);
            var1.method_4722(var2, var3, var4);
        }
    }

    @Override
    public int getDropCount(Random var1) {
        return 1;
    }

    @Override
    public void method_468(World var1, int var2, int var3, int var4, Explosion var5) {
        if (!var1.isClient) {
            TntEntity var6 = new TntEntity(var1, var2 + 0.5F, var3 + 0.5F, var4 + 0.5F, var5.getCausingEntity());
            var6.fuseTimer = var1.random.nextInt(var6.fuseTimer / 4) + var6.fuseTimer / 8;
            var1.spawnEntity(var6);
        }
    }

    @Override
    public void onDestroyed(World var1, int var2, int var3, int var4, int var5) {
        this.onTntPrimed(var1, var2, var3, var4, var5, null);
    }

    public void onTntPrimed(World var1, int var2, int var3, int var4, int var5, LivingEntity var6) {
        if (!var1.isClient) {
            if ((var5 & 1) == 1) {
                TntEntity var7 = new TntEntity(var1, var2 + 0.5F, var3 + 0.5F, var4 + 0.5F, var6);
                var1.spawnEntity(var7);
                var1.playSound(var7, "random.fuse", 1.0F, 1.0F);
            }
        }
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var5.getMainHandStack() != null && var5.getMainHandStack().id == Item.FLINT_AND_STEEL.id) {
            this.onTntPrimed(var1, var2, var3, var4, 1, var5);
            var1.method_4722(var2, var3, var4);
            var5.getMainHandStack().damage(1, var5);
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
                this.onTntPrimed(var1, var2, var3, var4, 1, var6.owner instanceof LivingEntity ? (LivingEntity)var6.owner : null);
                var1.method_4722(var2, var3, var4);
            }
        }
    }

    @Override
    public boolean shouldDropItemsOnExplosion(Explosion var1) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture(this.getTextureName() + "_side");
        this.top = var1.registerTexture(this.getTextureName() + "_top");
        this.bottom = var1.registerTexture(this.getTextureName() + "_bottom");
    }
}

