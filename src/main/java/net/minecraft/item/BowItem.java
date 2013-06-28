package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

public class BowItem extends Item {
    public static final String[] animationFrames = new String[]{"pulling_0", "pulling_1", "pulling_2"};
    @Environment(EnvType.CLIENT)
    private Texture[] field_6170;

    public BowItem(int var1) {
        super(var1);
        this.maxCount = 1;
        this.setMaxDamage(384);
        this.setItemGroup(ItemGroup.COMBAT);
    }

    @Override
    public void onUseStopped(ItemStack var1, World var2, PlayerEntity var3, int var4) {
        boolean var5 = var3.abilities.creativeMode || EnchantmentHelper.getLevel(Enchantment.INFINITY.id, var1) > 0;
        if (var5 || var3.inventory.method_3139(Item.ARROW.id)) {
            int var6 = this.getMaxUseTime(var1) - var4;
            float var7 = var6 / 20.0F;
            var7 = (var7 * var7 + var7 * 2.0F) / 3.0F;
            if (var7 < 0.1) {
                return;
            }

            if (var7 > 1.0F) {
                var7 = 1.0F;
            }

            AbstractArrowEntity var8 = new AbstractArrowEntity(var2, var3, var7 * 2.0F);
            if (var7 == 1.0F) {
                var8.setCritical(true);
            }

            int var9 = EnchantmentHelper.getLevel(Enchantment.POWER.id, var1);
            if (var9 > 0) {
                var8.setDamage(var8.getDamage() + var9 * 0.5 + 0.5);
            }

            int var10 = EnchantmentHelper.getLevel(Enchantment.PUNCH.id, var1);
            if (var10 > 0) {
                var8.setPunch(var10);
            }

            if (EnchantmentHelper.getLevel(Enchantment.FLAME.id, var1) > 0) {
                var8.setOnFireFor(100);
            }

            var1.damage(1, var3);
            var2.playSound((Entity)var3, "random.bow", 1.0F, 1.0F / (RANDOM.nextFloat() * 0.4F + 1.2F) + var7 * 0.5F);
            if (var5) {
                var8.pickup = 2;
            } else {
                var3.inventory.method_3137(Item.ARROW.id);
            }

            if (!var2.isClient) {
                var2.spawnEntity(var8);
            }
        }
    }

    @Override
    public ItemStack onFinishUse(ItemStack var1, World var2, PlayerEntity var3) {
        return var1;
    }

    @Override
    public int getMaxUseTime(ItemStack var1) {
        return 72000;
    }

    @Override
    public UseAction getUseAction(ItemStack var1) {
        return UseAction.BOW;
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        if (var3.abilities.creativeMode || var3.inventory.method_3139(Item.ARROW.id)) {
            var3.setUseItem(var1, this.getMaxUseTime(var1));
        }

        return var1;
    }

    @Override
    public int getEnchantability() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.texture = var1.registerTexture(this.getTextureName() + "_standby");
        this.field_6170 = new Texture[animationFrames.length];

        for (int var2 = 0; var2 < this.field_6170.length; var2++) {
            this.field_6170[var2] = var1.registerTexture(this.getTextureName() + "_" + animationFrames[var2]);
        }
    }

    @Environment(EnvType.CLIENT)
    public Texture method_5458(int var1) {
        return this.field_6170[var1];
    }
}

