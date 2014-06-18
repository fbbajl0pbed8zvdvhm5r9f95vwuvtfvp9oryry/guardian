package net.minecraft.enchantment;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MobType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;

public abstract class Enchantment {
    private static final Enchantment[] BY_ID = new Enchantment[256];
    public static final Enchantment[] ALL;
    public static final Enchantment PROTECTION = new ProtectionEnchantment(0, 10, 0);
    public static final Enchantment FIRE_PROTECTION = new ProtectionEnchantment(1, 5, 1);
    public static final Enchantment FEATHER_FALLING = new ProtectionEnchantment(2, 5, 2);
    public static final Enchantment BLAST_PROTECTION = new ProtectionEnchantment(3, 2, 3);
    public static final Enchantment PROJECTILE_PROTECTION = new ProtectionEnchantment(4, 5, 4);
    public static final Enchantment RESPIRATION = new RespirationEnchantment(5, 2);
    public static final Enchantment AQUA_AFFINITY = new AquaAffinityEnchantment(6, 2);
    public static final Enchantment THORNS = new ThornsEnchantment(7, 1);
    public static final Enchantment DEPTH_STRIDER = new DepthStriderEnchantment(8, 2);
    public static final Enchantment SHARPNESS = new DamageEnchantment(16, 10, 0);
    public static final Enchantment SMITE = new DamageEnchantment(17, 5, 1);
    public static final Enchantment BANE_OF_ARTHROPODS = new DamageEnchantment(18, 5, 2);
    public static final Enchantment KNOCKBACK = new KnockbackEnchantment(19, 5);
    public static final Enchantment FIRE_ASPECT = new FireAspectEnchantment(20, 2);
    public static final Enchantment LOOTING = new BetterLootEnchantment(21, 2, EnchantmentCategory.WEAPON);
    public static final Enchantment EFFICIENCY = new EfficiencyEnchantment(32, 10);
    public static final Enchantment SILK_TOUCH = new SilkTouchEnchantment(33, 1);
    public static final Enchantment UNBREAKING = new UnbreakingEnchantment(34, 5);
    public static final Enchantment FORTUNE = new BetterLootEnchantment(35, 2, EnchantmentCategory.DIGGER);
    public static final Enchantment POWER = new PowerEnchantment(48, 10);
    public static final Enchantment PUNCH = new PunchEnchantment(49, 2);
    public static final Enchantment FLAME = new FlameEnchantment(50, 2);
    public static final Enchantment INFINITY = new InfinityEnchantment(51, 1);
    public static final Enchantment LUCK_OF_THE_SEA = new BetterLootEnchantment(61, 2, EnchantmentCategory.FISHING_ROD);
    public static final Enchantment LURE = new LureEnchantment(62, 2, EnchantmentCategory.FISHING_ROD);
    public final int id;
    private final int type;
    public EnchantmentCategory category;
    protected String key;

    public static Enchantment byId(int var0) {
        return var0 >= 0 && var0 < BY_ID.length ? BY_ID[var0] : null;
    }

    protected Enchantment(int var1, int var2, EnchantmentCategory var3) {
        this.id = var1;
        this.type = var2;
        this.category = var3;
        if (BY_ID[var1] != null) {
            throw new IllegalArgumentException("Duplicate enchantment id!");
        }

        BY_ID[var1] = this;
    }

    public int getType() {
        return this.type;
    }

    public int getMinLevel() {
        return 1;
    }

    public int getMaxLevel() {
        return 1;
    }

    public int getMinXpRequirement(int var1) {
        return 1 + var1 * 10;
    }

    public int getMaxXpRequirement(int var1) {
        return this.getMinXpRequirement(var1) + 5;
    }

    public int getExtraProtection(int var1, DamageSource var2) {
        return 0;
    }

    public float getExtraDamage(int var1, MobType var2) {
        return 0.0F;
    }

    public boolean isCompatible(Enchantment var1) {
        return this != var1;
    }

    public Enchantment setKey(String var1) {
        this.key = var1;
        return this;
    }

    public String getTranslationKey() {
        return "enchantment." + this.key;
    }

    public String getName(int var1) {
        String var2 = I18n.translate(this.getTranslationKey());
        return var2 + " " + I18n.translate("enchantment.level." + var1);
    }

    public boolean canEnchant(ItemStack var1) {
        return this.category.canEnchant(var1.getItem());
    }

    public void applyDamageWildcard(LivingEntity var1, Entity var2, int var3) {
    }

    public void applyProtectionWildcard(LivingEntity var1, Entity var2, int var3) {
    }

    static {
        ArrayList var0 = Lists.newArrayList();

        for (Enchantment var4 : BY_ID) {
            if (var4 != null) {
                var0.add(var4);
            }
        }

        ALL = var0.toArray(new Enchantment[0]);
    }
}

