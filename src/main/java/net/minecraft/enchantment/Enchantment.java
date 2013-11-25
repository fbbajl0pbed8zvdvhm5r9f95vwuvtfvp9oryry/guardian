package net.minecraft.enchantment;

import java.util.ArrayList;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.util.CommonI18n;

public abstract class Enchantment {
    public static final Enchantment[] ALL_ENCHANTMENTS = new Enchantment[256];
    public static final Enchantment[] field_5457;
    public static final Enchantment PROTECTION = new ProtectionEnchantment(0, 10, 0);
    public static final Enchantment FIRE_PROTECTION = new ProtectionEnchantment(1, 5, 1);
    public static final Enchantment FEATHER_FALLING = new ProtectionEnchantment(2, 5, 2);
    public static final Enchantment BLAST_PROTECTION = new ProtectionEnchantment(3, 2, 3);
    public static final Enchantment PROJECTILE_PROTECTION = new ProtectionEnchantment(4, 5, 4);
    public static final Enchantment RESPIRATION_ = new RespirationEnchantment(5, 2);
    public static final Enchantment AQUA_AFFINITY = new AquaAffinityEnchantment(6, 2);
    public static final Enchantment THORNS = new ThornsEnchantment(7, 1);
    public static final Enchantment SHARPNESS = new DamageEnchantment(16, 10, 0);
    public static final Enchantment SMITE = new DamageEnchantment(17, 5, 1);
    public static final Enchantment BANE_OF_ARTHROPODS = new DamageEnchantment(18, 5, 2);
    public static final Enchantment KNOCK_BACK = new KnockbackEnchantment(19, 5);
    public static final Enchantment FIRE_ASPECT = new FireAspectEnchantment(20, 2);
    public static final Enchantment LOOTING = new BetterLootEnchantment(21, 2, EnchantmentTarget.WEAPON);
    public static final Enchantment EFFICIENCY = new EfficiencyEnchantment(32, 10);
    public static final Enchantment SILK_TOUCH = new SilkTouchEnchantment(33, 1);
    public static final Enchantment UNBREAKING = new UnbreakingEnchantment(34, 5);
    public static final Enchantment FORTUNE = new BetterLootEnchantment(35, 2, EnchantmentTarget.DIGGER);
    public static final Enchantment POWER = new PowerEnchantment(48, 10);
    public static final Enchantment PUNCH = new PunchEnchantment(49, 2);
    public static final Enchantment FLAME = new FlameEnchantment(50, 2);
    public static final Enchantment INFINITY = new InfinityEnchantment(51, 1);
    public static final Enchantment LUCK_OF_THE_SEA = new BetterLootEnchantment(61, 2, EnchantmentTarget.FISHING_ROD);
    public static final Enchantment LURE = new LureEnchantment(62, 2, EnchantmentTarget.FISHING_ROD);
    public final int id;
    private final int enchantmentType;
    public EnchantmentTarget target;
    protected String translationKey;

    protected Enchantment(int var1, int var2, EnchantmentTarget var3) {
        this.id = var1;
        this.enchantmentType = var2;
        this.target = var3;
        if (ALL_ENCHANTMENTS[var1] != null) {
            throw new IllegalArgumentException("Duplicate enchantment id!");
        }

        ALL_ENCHANTMENTS[var1] = this;
    }

    public int getEnchantmentType() {
        return this.enchantmentType;
    }

    public int getMinimumLevel() {
        return 1;
    }

    public int getMaximumLevel() {
        return 1;
    }

    public int getMinimumPower(int var1) {
        return 1 + var1 * 10;
    }

    public int getMaximumPower(int var1) {
        return this.getMinimumPower(var1) + 5;
    }

    public int getProtectionAmount(int var1, DamageSource var2) {
        return 0;
    }

    public float getDamageModifier(int var1, EntityGroup var2) {
        return 0.0F;
    }

    public boolean differs(Enchantment var1) {
        return this != var1;
    }

    public Enchantment setName(String var1) {
        this.translationKey = var1;
        return this;
    }

    public String getTranslationKey() {
        return "enchantment." + this.translationKey;
    }

    public String getTranslatedName(int var1) {
        String var2 = CommonI18n.translate(this.getTranslationKey());
        return var2 + " " + CommonI18n.translate("enchantment.level." + var1);
    }

    public boolean isAcceptableItem(ItemStack var1) {
        return this.target.isCompatible(var1.getItem());
    }

    public void onDamage(LivingEntity var1, Entity var2, int var3) {
    }

    public void onDamaged(LivingEntity var1, Entity var2, int var3) {
    }

    static {
        ArrayList var0 = new ArrayList();

        for (Enchantment var4 : ALL_ENCHANTMENTS) {
            if (var4 != null) {
                var0.add(var4);
            }
        }

        field_5457 = var0.toArray(new Enchantment[0]);
    }
}

