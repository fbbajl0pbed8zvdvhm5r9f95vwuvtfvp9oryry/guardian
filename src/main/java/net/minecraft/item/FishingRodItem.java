package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.FishingBobberEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;

public class FishingRodItem extends Item {
    @Environment(EnvType.CLIENT)
    private Sprite fishingRodSprite;

    public FishingRodItem() {
        this.setMaxDamage(64);
        this.setMaxStackSize(1);
        this.setCreativeModeTab(CreativeModeTab.TOOLS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isHandheld() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRotate() {
        return true;
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        if (var3.fishingBobber != null) {
            int var4 = var3.fishingBobber.retrieve();
            var1.takeDamageAndBreak(var4, var3);
            var3.swingArm();
        } else {
            var2.playSound((Entity)var3, "random.bow", 0.5F, 0.4F / (random.nextFloat() * 0.4F + 0.8F));
            if (!var2.isClient) {
                var2.addEntity(new FishingBobberEntity(var2, var3));
            }

            var3.swingArm();
            var3.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
        }

        return var1;
    }

    @Override
    public boolean isEnchantable(ItemStack var1) {
        return super.isEnchantable(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName() + "_uncast");
        this.fishingRodSprite = var1.registerSprite(this.getSpriteName() + "_cast");
    }

    @Environment(EnvType.CLIENT)
    public Sprite getFishingRodSprite() {
        return this.fishingRodSprite;
    }

    @Override
    public int getEnchantability() {
        return 1;
    }
}

