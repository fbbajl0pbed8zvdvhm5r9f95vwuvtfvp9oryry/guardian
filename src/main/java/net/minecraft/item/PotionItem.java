package net.minecraft.item;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.effect.PotionHelper;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Formatting;
import net.minecraft.world.World;

public class PotionItem extends Item {
    private HashMap potionEffectsByMetadataCache = new HashMap();
    private static final Map ITEM_STACKS = new LinkedHashMap();
    @Environment(EnvType.CLIENT)
    private Sprite splashPotionSprite;
    @Environment(EnvType.CLIENT)
    private Sprite drinkablePotionSprite;
    @Environment(EnvType.CLIENT)
    private Sprite potionOverlaySprite;

    public PotionItem(int var1) {
        super(var1);
        this.setMaxStackSize(1);
        this.setHasCustomData(true);
        this.setMaxDamage(0);
        this.setCreativeModeTab(CreativeModeTab.BREWING);
    }

    public List getPotionEffects(ItemStack var1) {
        if (var1.hasNbt() && var1.getNbt().contains("CustomPotionEffects")) {
            ArrayList var6 = new ArrayList();
            NbtList var3 = var1.getNbt().getList("CustomPotionEffects");

            for (int var4 = 0; var4 < var3.size(); var4++) {
                NbtCompound var5 = (NbtCompound)var3.get(var4);
                var6.add(StatusEffectInstance.fromNbt(var5));
            }

            return var6;
        } else {
            List var2 = (List)this.potionEffectsByMetadataCache.get(var1.getMetadata());
            if (var2 == null) {
                var2 = PotionHelper.getStatusEffects(var1.getMetadata(), false);
                this.potionEffectsByMetadataCache.put(var1.getMetadata(), var2);
            }

            return var2;
        }
    }

    public List getPotionEffects(int var1) {
        List var2 = (List)this.potionEffectsByMetadataCache.get(var1);
        if (var2 == null) {
            var2 = PotionHelper.getStatusEffects(var1, false);
            this.potionEffectsByMetadataCache.put(var1, var2);
        }

        return var2;
    }

    @Override
    public ItemStack finishUsing(ItemStack var1, World var2, PlayerEntity var3) {
        if (!var3.abilities.creativeMode) {
            var1.size--;
        }

        if (!var2.isMultiplayer) {
            List var4 = this.getPotionEffects(var1);
            if (var4 != null) {
                for (StatusEffectInstance var6 : var4) {
                    var3.addStatusEffect(new StatusEffectInstance(var6));
                }
            }
        }

        if (!var3.abilities.creativeMode) {
            if (var1.size <= 0) {
                return new ItemStack(Item.GLASS_BOTTLE);
            }

            var3.inventory.addItem(new ItemStack(Item.GLASS_BOTTLE));
        }

        return var1;
    }

    @Override
    public int getUseDuration(ItemStack var1) {
        return 32;
    }

    @Override
    public UseAction getUseAction(ItemStack var1) {
        return UseAction.DRINK;
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        if (isSplashPotion(var1.getMetadata())) {
            if (!var3.abilities.creativeMode) {
                var1.size--;
            }

            var2.playSound((Entity)var3, "random.bow", 0.5F, 0.4F / (random.nextFloat() * 0.4F + 0.8F));
            if (!var2.isMultiplayer) {
                var2.addEntity(new PotionEntity(var2, var3, var1));
            }

            return var1;
        } else {
            var3.setItemInUse(var1, this.getUseDuration(var1));
            return var1;
        }
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1) {
        return isSplashPotion(var1) ? this.splashPotionSprite : this.drinkablePotionSprite;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        return var2 == 0 ? this.potionOverlaySprite : super.getSprite(var1, var2);
    }

    public static boolean isSplashPotion(int var0) {
        return (var0 & 16384) != 0;
    }

    @Override
    public String getName(ItemStack var1) {
        if (var1.getMetadata() == 0) {
            return I18n.translate("item.emptyPotion.name").trim();
        }

        String var2 = "";
        if (isSplashPotion(var1.getMetadata())) {
            var2 = I18n.translate("potion.prefix.grenade").trim() + " ";
        }

        List var3 = Item.POTION.getPotionEffects(var1);
        if (var3 != null && !var3.isEmpty()) {
            String var5 = ((StatusEffectInstance)var3.get(0)).getName();
            var5 = var5 + ".postfix";
            return var2 + I18n.translate(var5).trim();
        } else {
            String var4 = PotionHelper.getPrefix(var1.getMetadata());
            return I18n.translate(var4).trim() + " " + super.getName(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    public int getPotionColor(int var1) {
        return PotionHelper.getColor(var1, false);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        return var2 > 0 ? 16777215 : this.getPotionColor(var1.getMetadata());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isLayered() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasInstantPotionEffect(int var1) {
        List var2 = this.getPotionEffects(var1);
        if (var2 != null && !var2.isEmpty()) {
            for (StatusEffectInstance var4 : var2) {
                if (StatusEffect.BY_ID[var4.getId()].isInstant()) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack var1, PlayerEntity var2, List var3, boolean var4) {
        if (var1.getMetadata() != 0) {
            List var5 = Item.POTION.getPotionEffects(var1);
            if (var5 != null && !var5.isEmpty()) {
                for (StatusEffectInstance var7 : var5) {
                    Serializable var8 = I18n.translate(var7.getName()).trim();
                    if (var7.getAmplifier() > 0) {
                        var8 = var8 + " " + I18n.translate("potion.potency." + var7.getAmplifier()).trim();
                    }

                    if (var7.getDuration() > 20) {
                        var8 = var8 + " (" + StatusEffect.getDurationString(var7) + ")";
                    }

                    if (StatusEffect.BY_ID[var7.getId()].isHarmful()) {
                        var3.add(Formatting.RED + var8);
                    } else {
                        var3.add(Formatting.GRAY + var8);
                    }
                }
            } else {
                Serializable var6 = I18n.translate("potion.empty").trim();
                var3.add(Formatting.GRAY + var6);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack var1) {
        List var2 = this.getPotionEffects(var1);
        return var2 != null && !var2.isEmpty();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List var3) {
        super.addToCreativeMenu(var1, var2, var3);
        if (ITEM_STACKS.isEmpty()) {
            for (int var4 = 0; var4 <= 15; var4++) {
                for (int var5 = 0; var5 <= 1; var5++) {
                    int var6 = var4;
                    if (var5 == 0) {
                        var6 |= 8192;
                    } else {
                        var6 |= 16384;
                    }

                    for (int var7 = 0; var7 <= 2; var7++) {
                        int var8 = var6;
                        if (var7 != 0) {
                            if (var7 == 1) {
                                var8 |= 32;
                            } else if (var7 == 2) {
                                var8 |= 64;
                            }
                        }

                        List var9 = PotionHelper.getStatusEffects(var8, false);
                        if (var9 != null && !var9.isEmpty()) {
                            ITEM_STACKS.put(var9, var8);
                        }
                    }
                }
            }
        }

        for (int var11 : ITEM_STACKS.values()) {
            var3.add(new ItemStack(var1, 1, var11));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.drinkablePotionSprite = var1.registerSprite("potion");
        this.splashPotionSprite = var1.registerSprite("potion_splash");
        this.potionOverlaySprite = var1.registerSprite("potion_contents");
    }

    @Environment(EnvType.CLIENT)
    public static Sprite getPotionSprite(String var0) {
        if (var0 == "potion") {
            return Item.POTION.drinkablePotionSprite;
        } else if (var0 == "potion_splash") {
            return Item.POTION.splashPotionSprite;
        } else {
            return var0 == "potion_contents" ? Item.POTION.potionOverlaySprite : null;
        }
    }
}

