package net.minecraft.item;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectStrings;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.thrown.PotionEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Formatting;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

public class PotionItem extends Item {
    private HashMap field_4383 = new HashMap();
    private static final Map STATUS_EFFECTS_2 = new LinkedHashMap();
    @Environment(EnvType.CLIENT)
    private Texture field_6205;
    @Environment(EnvType.CLIENT)
    private Texture field_6207;
    @Environment(EnvType.CLIENT)
    private Texture field_6206;

    public PotionItem(int var1) {
        super(var1);
        this.setMaxCount(1);
        this.setUnbreakable(true);
        this.setMaxDamage(0);
        this.setItemGroup(ItemGroup.BREWING);
    }

    public List getCustomPotionEffects(ItemStack var1) {
        if (var1.hasNbt() && var1.getNbt().contains("CustomPotionEffects")) {
            ArrayList var6 = new ArrayList();
            NbtList var3 = var1.getNbt().getList("CustomPotionEffects");

            for (int var4 = 0; var4 < var3.size(); var4++) {
                NbtCompound var5 = (NbtCompound)var3.getItem(var4);
                var6.add(StatusEffectInstance.fromNbt(var5));
            }

            return var6;
        } else {
            List var2 = (List)this.field_4383.get(var1.getData());
            if (var2 == null) {
                var2 = StatusEffectStrings.getPotionEffects(var1.getData(), false);
                this.field_4383.put(var1.getData(), var2);
            }

            return var2;
        }
    }

    public List getPotionEffects(int var1) {
        List var2 = (List)this.field_4383.get(var1);
        if (var2 == null) {
            var2 = StatusEffectStrings.getPotionEffects(var1, false);
            this.field_4383.put(var1, var2);
        }

        return var2;
    }

    @Override
    public ItemStack onFinishUse(ItemStack var1, World var2, PlayerEntity var3) {
        if (!var3.abilities.creativeMode) {
            var1.count--;
        }

        if (!var2.isClient) {
            List var4 = this.getCustomPotionEffects(var1);
            if (var4 != null) {
                for (StatusEffectInstance var6 : var4) {
                    var3.method_2654(new StatusEffectInstance(var6));
                }
            }
        }

        if (!var3.abilities.creativeMode) {
            if (var1.count <= 0) {
                return new ItemStack(Item.GLASS_BOTTLE);
            }

            var3.inventory.insertStack(new ItemStack(Item.GLASS_BOTTLE));
        }

        return var1;
    }

    @Override
    public int getMaxUseTime(ItemStack var1) {
        return 32;
    }

    @Override
    public UseAction getUseAction(ItemStack var1) {
        return UseAction.DRINK;
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        if (isThrowable(var1.getData())) {
            if (!var3.abilities.creativeMode) {
                var1.count--;
            }

            var2.playSound((Entity)var3, "random.bow", 0.5F, 0.4F / (RANDOM.nextFloat() * 0.4F + 0.8F));
            if (!var2.isClient) {
                var2.spawnEntity(new PotionEntity(var2, var3, var1));
            }

            return var1;
        } else {
            var3.setUseItem(var1, this.getMaxUseTime(var1));
            return var1;
        }
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1) {
        return isThrowable(var1) ? this.field_6205 : this.field_6207;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture method_3369(int var1, int var2) {
        return var2 == 0 ? this.field_6206 : super.method_3369(var1, var2);
    }

    public static boolean isThrowable(int var0) {
        return (var0 & 16384) != 0;
    }

    @Override
    public String getDisplayName(ItemStack var1) {
        if (var1.getData() == 0) {
            return CommonI18n.translate("item.emptyPotion.name").trim();
        }

        String var2 = "";
        if (isThrowable(var1.getData())) {
            var2 = CommonI18n.translate("potion.prefix.grenade").trim() + " ";
        }

        List var3 = Item.POTION.getCustomPotionEffects(var1);
        if (var3 != null && !var3.isEmpty()) {
            String var5 = ((StatusEffectInstance)var3.get(0)).getTranslationKey();
            var5 = var5 + ".postfix";
            return var2 + CommonI18n.translate(var5).trim();
        } else {
            String var4 = StatusEffectStrings.method_3478(var1.getData());
            return CommonI18n.translate(var4).trim() + " " + super.getDisplayName(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    public int getColor(int var1) {
        return StatusEffectStrings.getColor(var1, false);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        return var2 > 0 ? 16777215 : this.getColor(var1.getData());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean method_3397() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public boolean isInstant(int var1) {
        List var2 = this.getPotionEffects(var1);
        if (var2 != null && !var2.isEmpty()) {
            for (StatusEffectInstance var4 : var2) {
                if (StatusEffect.STATUS_EFFECTS[var4.getEffectId()].isInstant()) {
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
    public void appendTooltip(ItemStack var1, PlayerEntity var2, List var3, boolean var4) {
        if (var1.getData() != 0) {
            List var5 = Item.POTION.getCustomPotionEffects(var1);
            if (var5 != null && !var5.isEmpty()) {
                for (StatusEffectInstance var7 : var5) {
                    Serializable var8 = CommonI18n.translate(var7.getTranslationKey()).trim();
                    if (var7.getAmplifier() > 0) {
                        var8 = var8 + " " + CommonI18n.translate("potion.potency." + var7.getAmplifier()).trim();
                    }

                    if (var7.getDuration() > 20) {
                        var8 = var8 + " (" + StatusEffect.getFormattedDuration(var7) + ")";
                    }

                    if (StatusEffect.STATUS_EFFECTS[var7.getEffectId()].isNegative()) {
                        var3.add(Formatting.RED + var8);
                    } else {
                        var3.add(Formatting.GRAY + var8);
                    }
                }
            } else {
                Serializable var6 = CommonI18n.translate("potion.empty").trim();
                var3.add(Formatting.GRAY + var6);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack var1) {
        List var2 = this.getCustomPotionEffects(var1);
        return var2 != null && !var2.isEmpty();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void method_3345(int var1, ItemGroup var2, List var3) {
        super.method_3345(var1, var2, var3);
        if (STATUS_EFFECTS_2.isEmpty()) {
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

                        List var9 = StatusEffectStrings.getPotionEffects(var8, false);
                        if (var9 != null && !var9.isEmpty()) {
                            STATUS_EFFECTS_2.put(var9, var8);
                        }
                    }
                }
            }
        }

        for (int var11 : STATUS_EFFECTS_2.values()) {
            var3.add(new ItemStack(var1, 1, var11));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_6207 = var1.registerTexture("potion");
        this.field_6205 = var1.registerTexture("potion_splash");
        this.field_6206 = var1.registerTexture("potion_contents");
    }

    @Environment(EnvType.CLIENT)
    public static Texture method_5466(String var0) {
        if (var0 == "potion") {
            return Item.POTION.field_6207;
        } else if (var0 == "potion_splash") {
            return Item.POTION.field_6205;
        } else {
            return var0 == "potion_contents" ? Item.POTION.field_6206 : null;
        }
    }
}

