package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public class TntBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Sprite topSprite;
    @Environment(EnvType.CLIENT)
    private Sprite bottomSprite;

    public TntBlock(int var1) {
        super(var1, Material.TNT);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if (var1 == 0) {
            return this.bottomSprite;
        } else {
            return var1 == 1 ? this.topSprite : this.sprite;
        }
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        super.onAdded(var1, var2, var3, var4);
        if (var1.hasNeighborSignal(var2, var3, var4)) {
            this.onBroken(var1, var2, var3, var4, 1);
            var1.removeBlock(var2, var3, var4);
        }
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        if (var1.hasNeighborSignal(var2, var3, var4)) {
            this.onBroken(var1, var2, var3, var4, 1);
            var1.removeBlock(var2, var3, var4);
        }
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 1;
    }

    @Override
    public void onExploded(World var1, int var2, int var3, int var4, Explosion var5) {
        if (!var1.isMultiplayer) {
            PrimedTntEntity var6 = new PrimedTntEntity(var1, var2 + 0.5F, var3 + 0.5F, var4 + 0.5F, var5.getSource());
            var6.fuseTimer = var1.random.nextInt(var6.fuseTimer / 4) + var6.fuseTimer / 8;
            var1.addEntity(var6);
        }
    }

    @Override
    public void onBroken(World var1, int var2, int var3, int var4, int var5) {
        this.ignite(var1, var2, var3, var4, var5, null);
    }

    public void ignite(World var1, int var2, int var3, int var4, int var5, LivingEntity var6) {
        if (!var1.isMultiplayer) {
            if ((var5 & 1) == 1) {
                PrimedTntEntity var7 = new PrimedTntEntity(var1, var2 + 0.5F, var3 + 0.5F, var4 + 0.5F, var6);
                var1.addEntity(var7);
                var1.playSound(var7, "random.fuse", 1.0F, 1.0F);
            }
        }
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var5.getItemInHand() != null && var5.getItemInHand().id == Item.FLINT_AND_STEEL.id) {
            this.ignite(var1, var2, var3, var4, 1, var5);
            var1.removeBlock(var2, var3, var4);
            var5.getItemInHand().takeDamageAndBreak(1, var5);
            return true;
        } else {
            return super.use(var1, var2, var3, var4, var5, var6, var7, var8, var9);
        }
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        if (var5 instanceof ArrowEntity && !var1.isMultiplayer) {
            ArrowEntity var6 = (ArrowEntity)var5;
            if (var6.isOnFire()) {
                this.ignite(var1, var2, var3, var4, 1, var6.shooter instanceof LivingEntity ? (LivingEntity)var6.shooter : null);
                var1.removeBlock(var2, var3, var4);
            }
        }
    }

    @Override
    public boolean shouldDropItemsOnExplosion(Explosion var1) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName() + "_side");
        this.topSprite = var1.registerSprite(this.getSpriteName() + "_top");
        this.bottomSprite = var1.registerSprite(this.getSpriteName() + "_bottom");
    }
}

