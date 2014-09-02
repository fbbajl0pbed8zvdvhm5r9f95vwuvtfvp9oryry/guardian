package net.minecraft.enchantment;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Identifier;

public abstract class Enchantment {
    private static final Enchantment[] ENCHANTMENTS = new Enchantment[256];
    public static final Enchantment[] ALL_ENCHANTMENTS;
    private static final Map ENCHANTMENT_MAP = Maps.newHashMap();
    public static final Enchantment PROTECTION = new ProtectionEnchantment(0, new Identifier("protection"), 10, 0);
    public static final Enchantment FIRE_PROTECTION = new ProtectionEnchantment(1, new Identifier("fire_protection"), 5, 1);
    public static final Enchantment FEATHER_FALLING = new ProtectionEnchantment(2, new Identifier("feather_falling"), 5, 2);
    public static final Enchantment BLAST_PROTECTION = new ProtectionEnchantment(3, new Identifier("blast_protection"), 2, 3);
    public static final Enchantment PROJECTILE_PROTECTION = new ProtectionEnchantment(4, new Identifier("projectile_protection"), 5, 4);
    public static final Enchantment RESPIRATION = new RespirationEnchantment(5, new Identifier("respiration"), 2);
    public static final Enchantment AQUA_AFFINITY = new AquaAffinityEnchantment(6, new Identifier("aqua_affinity"), 2);
    public static final Enchantment THORNS = new ThornsEnchantment(7, new Identifier("thorns"), 1);
    public static final Enchantment DEPTH_STRIDER = new DepthStriderEnchantment(8, new Identifier("depth_strider"), 2);
    public static final Enchantment SHARPNESS = new DamageEnchantment(16, new Identifier("sharpness"), 10, 0);
    public static final Enchantment SMITE = new DamageEnchantment(17, new Identifier("smite"), 5, 1);
    public static final Enchantment BANE_OF_ARTHROPODS = new DamageEnchantment(18, new Identifier("bane_of_arthropods"), 5, 2);
    public static final Enchantment KNOCKBACK = new KnockbackEnchantment(19, new Identifier("knockback"), 5);
    public static final Enchantment FIRE_ASPECT = new FireAspectEnchantment(20, new Identifier("fire_aspect"), 2);
    public static final Enchantment LOOTING = new BetterLootEnchantment(21, new Identifier("looting"), 2, EnchantmentTarget.WEAPON);
    public static final Enchantment EFFICIENCY = new EfficiencyEnchantment(32, new Identifier("efficiency"), 10);
    public static final Enchantment SILK_TOUCH = new SilkTouchEnchantment(33, new Identifier("silk_touch"), 1);
    public static final Enchantment UNBREAKING = new UnbreakingEnchantment(34, new Identifier("unbreaking"), 5);
    public static final Enchantment FORTUNE = new BetterLootEnchantment(35, new Identifier("fortune"), 2, EnchantmentTarget.DIGGER);
    public static final Enchantment POWER = new PowerEnchantment(48, new Identifier("power"), 10);
    public static final Enchantment PUNCH = new PunchEnchantment(49, new Identifier("punch"), 2);
    public static final Enchantment FLAME = new FlameEnchantment(50, new Identifier("flame"), 2);
    public static final Enchantment INFINITY = new InfinityEnchantment(51, new Identifier("infinity"), 1);
    public static final Enchantment LUCK_OF_THE_SEA = new BetterLootEnchantment(61, new Identifier("luck_of_the_sea"), 2, EnchantmentTarget.FISHING_ROD);
    public static final Enchantment LURE = new LureEnchantment(62, new Identifier("lure"), 2, EnchantmentTarget.FISHING_ROD);
    public final int id;
    private final int enchantmentType;
    public EnchantmentTarget target;
    protected String translationKey;

    public static Enchantment byRawId(int var0) {
        return var0 >= 0 && var0 < ENCHANTMENTS.length ? ENCHANTMENTS[var0] : null;
    }

    protected Enchantment(int var1, Identifier var2, int var3, EnchantmentTarget var4) {
        this.id = var1;
        this.enchantmentType = var3;
        this.target = var4;
        if (ENCHANTMENTS[var1] != null) {
            throw new IllegalArgumentException("Duplicate enchantment id!");
        }

        ENCHANTMENTS[var1] = this;
        ENCHANTMENT_MAP.put(var2, this);
    }

    public static Enchantment getByName(String var0) {
        return (Enchantment)ENCHANTMENT_MAP.get(new Identifier(var0));
    }

    public static String[] method_8447() {
        String[] var0 = new String[ENCHANTMENT_MAP.size()];
        int var1 = 0;

        for (Identifier var3 : ENCHANTMENT_MAP.keySet()) {
            var0[var1++] = var3.toString();
        }

        return var0;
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
        ArrayList var0 = Lists.newArrayList();

        for (Enchantment var4 : ENCHANTMENTS) {
            if (var4 != null) {
                var0.add(var4);
            }
        }

        ALL_ENCHANTMENTS = var0.toArray(new Enchantment[var0.size()]);
    }
}

