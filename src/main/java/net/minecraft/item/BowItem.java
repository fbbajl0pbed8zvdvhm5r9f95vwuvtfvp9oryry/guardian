package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;

public class BowItem extends Item {
    public static final String[] BOW_PULLING_LEVELS = new String[]{"pulling_0", "pulling_1", "pulling_2"};
    @Environment(EnvType.CLIENT)
    private Sprite[] bowSprites;

    public BowItem() {
        this.maxStackSize = 1;
        this.setMaxDamage(384);
        this.setCreativeModeTab(CreativeModeTab.COMBAT);
    }

    @Override
    public void stopUsing(ItemStack var1, World var2, PlayerEntity var3, int var4) {
        boolean var5 = var3.abilities.creativeMode || EnchantmentHelper.getLevel(Enchantment.INFINITY.id, var1) > 0;
        if (var5 || var3.inventory.contains(Items.ARROW)) {
            int var6 = this.getUseDuration(var1) - var4;
            float var7 = var6 / 20.0F;
            var7 = (var7 * var7 + var7 * 2.0F) / 3.0F;
            if (var7 < 0.1) {
                return;
            }

            if (var7 > 1.0F) {
                var7 = 1.0F;
            }

            ArrowEntity var8 = new ArrowEntity(var2, var3, var7 * 2.0F);
            if (var7 == 1.0F) {
                var8.setCritical(true);
            }

            int var9 = EnchantmentHelper.getLevel(Enchantment.POWER.id, var1);
            if (var9 > 0) {
                var8.setDamage(var8.getDamage() + var9 * 0.5 + 0.5);
            }

            int var10 = EnchantmentHelper.getLevel(Enchantment.PUNCH.id, var1);
            if (var10 > 0) {
                var8.setPunchLevel(var10);
            }

            if (EnchantmentHelper.getLevel(Enchantment.FLAME.id, var1) > 0) {
                var8.setOnFireFor(100);
            }

            var1.takeDamageAndBreak(1, var3);
            var2.playSound((Entity)var3, "random.bow", 1.0F, 1.0F / (random.nextFloat() * 0.4F + 1.2F) + var7 * 0.5F);
            if (var5) {
                var8.pickup = 2;
            } else {
                var3.inventory.removeOne(Items.ARROW);
            }

            var3.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
            if (!var2.isClient) {
                var2.addEntity(var8);
            }
        }
    }

    @Override
    public ItemStack finishUsing(ItemStack var1, World var2, PlayerEntity var3) {
        return var1;
    }

    @Override
    public int getUseDuration(ItemStack var1) {
        return 72000;
    }

    @Override
    public UseAction getUseAction(ItemStack var1) {
        return UseAction.BOW;
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        if (var3.abilities.creativeMode || var3.inventory.contains(Items.ARROW)) {
            var3.setItemInUse(var1, this.getUseDuration(var1));
        }

        return var1;
    }

    @Override
    public int getEnchantability() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName() + "_standby");
        this.bowSprites = new Sprite[BOW_PULLING_LEVELS.length];

        for (int var2 = 0; var2 < this.bowSprites.length; var2++) {
            this.bowSprites[var2] = var1.registerSprite(this.getSpriteName() + "_" + BOW_PULLING_LEVELS[var2]);
        }
    }

    @Environment(EnvType.CLIENT)
    public Sprite getBowSprite(int var1) {
        return this.bowSprites[var1];
    }
}

