package net.minecraft.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttribute;
import net.minecraft.entity.living.effect.PotionHelper;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.stat.Stats;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class PotionItem extends Item {
    private Map potionEffectsByMetadataCache = Maps.newHashMap();
    private static final Map ITEM_STACKS = Maps.newLinkedHashMap();
    @Environment(EnvType.CLIENT)
    private Sprite splashPotionSprite;
    @Environment(EnvType.CLIENT)
    private Sprite drinkablePotionSprite;
    @Environment(EnvType.CLIENT)
    private Sprite potionOverlaySprite;

    public PotionItem() {
        this.setMaxStackSize(1);
        this.setHasCustomData(true);
        this.setMaxDamage(0);
        this.setCreativeModeTab(CreativeModeTab.BREWING);
    }

    public List getPotionEffects(ItemStack var1) {
        if (var1.hasNbt() && var1.getNbt().contains("CustomPotionEffects", 9)) {
            ArrayList var7 = Lists.newArrayList();
            NbtList var3 = var1.getNbt().getList("CustomPotionEffects", 10);

            for (int var4 = 0; var4 < var3.size(); var4++) {
                NbtCompound var5 = var3.getCompound(var4);
                StatusEffectInstance var6 = StatusEffectInstance.fromNbt(var5);
                if (var6 != null) {
                    var7.add(var6);
                }
            }

            return var7;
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

        if (!var2.isClient) {
            List var4 = this.getPotionEffects(var1);
            if (var4 != null) {
                for (StatusEffectInstance var6 : var4) {
                    var3.addStatusEffect(new StatusEffectInstance(var6));
                }
            }
        }

        var3.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
        if (!var3.abilities.creativeMode) {
            if (var1.size <= 0) {
                return new ItemStack(Items.GLASS_BOTTLE);
            }

            var3.inventory.addItem(new ItemStack(Items.GLASS_BOTTLE));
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
            if (!var2.isClient) {
                var2.addEntity(new PotionEntity(var2, var3, var1));
            }

            var3.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
            return var1;
        } else {
            var3.setItemInUse(var1, this.getUseDuration(var1));
            return var1;
        }
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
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

        List var3 = Items.POTION.getPotionEffects(var1);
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
            List var5 = Items.POTION.getPotionEffects(var1);
            HashMultimap var6 = HashMultimap.create();
            if (var5 != null && !var5.isEmpty()) {
                for (StatusEffectInstance var8 : var5) {
                    Serializable var9 = I18n.translate(var8.getName()).trim();
                    StatusEffect var10 = StatusEffect.BY_ID[var8.getId()];
                    Map var11 = var10.getModifiers();
                    if (var11 != null && var11.size() > 0) {
                        for (Entry var13 : var11.entrySet()) {
                            AttributeModifier var14 = (AttributeModifier)var13.getValue();
                            AttributeModifier var15 = new AttributeModifier(
                                var14.getName(), var10.getModifier(var8.getAmplifier(), var14), var14.getOperation()
                            );
                            var6.put(((EntityAttribute)var13.getKey()).getName(), var15);
                        }
                    }

                    if (var8.getAmplifier() > 0) {
                        var9 = var9 + " " + I18n.translate("potion.potency." + var8.getAmplifier()).trim();
                    }

                    if (var8.getDuration() > 20) {
                        var9 = var9 + " (" + StatusEffect.getDurationString(var8) + ")";
                    }

                    if (var10.isHarmful()) {
                        var3.add(Formatting.RED + var9);
                    } else {
                        var3.add(Formatting.GRAY + var9);
                    }
                }
            } else {
                Serializable var7 = I18n.translate("potion.empty").trim();
                var3.add(Formatting.GRAY + var7);
            }

            if (!var6.isEmpty()) {
                var3.add("");
                var3.add(Formatting.DARK_PURPLE + I18n.translate("potion.effects.whenDrank"));

                for (Entry var18 : var6.entries()) {
                    AttributeModifier var19 = (AttributeModifier)var18.getValue();
                    double var20 = var19.get();
                    double var21;
                    if (var19.getOperation() != 1 && var19.getOperation() != 2) {
                        var21 = var19.get();
                    } else {
                        var21 = var19.get() * 100.0;
                    }

                    if (var20 > 0.0) {
                        var3.add(
                            Formatting.BLUE
                                + I18n.translate(
                                    "attribute.modifier.plus." + var19.getOperation(),
                                    ItemStack.MODIFIER_FORMAT.format(var21),
                                    I18n.translate("attribute.name." + (String)var18.getKey())
                                )
                        );
                    } else if (var20 < 0.0) {
                        var21 *= -1.0;
                        var3.add(
                            Formatting.RED
                                + I18n.translate(
                                    "attribute.modifier.take." + var19.getOperation(),
                                    ItemStack.MODIFIER_FORMAT.format(var21),
                                    I18n.translate("attribute.name." + (String)var18.getKey())
                                )
                        );
                    }
                }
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
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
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
        this.drinkablePotionSprite = var1.registerSprite(this.getSpriteName() + "_" + "bottle_drinkable");
        this.splashPotionSprite = var1.registerSprite(this.getSpriteName() + "_" + "bottle_splash");
        this.potionOverlaySprite = var1.registerSprite(this.getSpriteName() + "_" + "overlay");
    }

    @Environment(EnvType.CLIENT)
    public static Sprite getPotionSprite(String var0) {
        if (var0.equals("bottle_drinkable")) {
            return Items.POTION.drinkablePotionSprite;
        } else if (var0.equals("bottle_splash")) {
            return Items.POTION.splashPotionSprite;
        } else {
            return var0.equals("overlay") ? Items.POTION.potionOverlaySprite : null;
        }
    }
}

