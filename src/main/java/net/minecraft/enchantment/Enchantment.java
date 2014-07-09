package net.minecraft.enchantment;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MobType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.resource.Identifier;

public abstract class Enchantment {
    private static final Enchantment[] BY_ID = new Enchantment[256];
    public static final Enchantment[] ALL;
    private static final Map BY_KEY = Maps.newHashMap();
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
    public static final Enchantment LOOTING = new BetterLootEnchantment(21, new Identifier("looting"), 2, EnchantmentCategory.WEAPON);
    public static final Enchantment EFFICIENCY = new EfficiencyEnchantment(32, new Identifier("efficiency"), 10);
    public static final Enchantment SILK_TOUCH = new SilkTouchEnchantment(33, new Identifier("silk_touch"), 1);
    public static final Enchantment UNBREAKING = new UnbreakingEnchantment(34, new Identifier("unbreaking"), 5);
    public static final Enchantment FORTUNE = new BetterLootEnchantment(35, new Identifier("fortune"), 2, EnchantmentCategory.DIGGER);
    public static final Enchantment POWER = new PowerEnchantment(48, new Identifier("power"), 10);
    public static final Enchantment PUNCH = new PunchEnchantment(49, new Identifier("punch"), 2);
    public static final Enchantment FLAME = new FlameEnchantment(50, new Identifier("flame"), 2);
    public static final Enchantment INFINITY = new InfinityEnchantment(51, new Identifier("infinity"), 1);
    public static final Enchantment LUCK_OF_THE_SEA = new BetterLootEnchantment(61, new Identifier("luck_of_the_sea"), 2, EnchantmentCategory.FISHING_ROD);
    public static final Enchantment LURE = new LureEnchantment(62, new Identifier("lure"), 2, EnchantmentCategory.FISHING_ROD);
    public final int id;
    private final int type;
    public EnchantmentCategory category;
    protected String key;

    public static Enchantment byId(int var0) {
        return var0 >= 0 && var0 < BY_ID.length ? BY_ID[var0] : null;
    }

    protected Enchantment(int var1, Identifier var2, int var3, EnchantmentCategory var4) {
        this.id = var1;
        this.type = var3;
        this.category = var4;
        if (BY_ID[var1] != null) {
            throw new IllegalArgumentException("Duplicate enchantment id!");
        }

        BY_ID[var1] = this;
        BY_KEY.put(var2, this);
    }

    public static Enchantment byKey(String var0) {
        return (Enchantment)BY_KEY.get(new Identifier(var0));
    }

    public static String[] getKeys() {
        String[] var0 = new String[BY_KEY.size()];
        int var1 = 0;

        for (Identifier var3 : BY_KEY.keySet()) {
            var0[var1++] = var3.toString();
        }

        return var0;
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

        ALL = var0.toArray(new Enchantment[var0.size()]);
    }
}

