package net.minecraft.enchantment;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.unmapped.C_4014472;
import net.minecraft.unmapped.C_6345313;
import net.minecraft.unmapped.C_9920407;
import net.minecraft.util.registry.Registry;

public class Enchantments {
    private static final EquipmentSlot[] f_5445228 = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    public static final Enchantment PROTECTION = m_2987493(
        "protection", new ProtectionEnchantment(Enchantment.Rarity.COMMON, ProtectionEnchantment.Type.ALL, f_5445228)
    );
    public static final Enchantment FIRE_PROTECTION = m_2987493(
        "fire_protection", new ProtectionEnchantment(Enchantment.Rarity.UNCOMMON, ProtectionEnchantment.Type.FIRE, f_5445228)
    );
    public static final Enchantment FEATHER_FALLING = m_2987493(
        "feather_falling", new ProtectionEnchantment(Enchantment.Rarity.UNCOMMON, ProtectionEnchantment.Type.FALL, f_5445228)
    );
    public static final Enchantment BLAST_PROTECTION = m_2987493(
        "blast_protection", new ProtectionEnchantment(Enchantment.Rarity.RARE, ProtectionEnchantment.Type.EXPLOSION, f_5445228)
    );
    public static final Enchantment PROJECTILE_PROTECTION = m_2987493(
        "projectile_protection", new ProtectionEnchantment(Enchantment.Rarity.UNCOMMON, ProtectionEnchantment.Type.PROJECTILE, f_5445228)
    );
    public static final Enchantment RESPIRATION = m_2987493("respiration", new RespirationEnchantment(Enchantment.Rarity.RARE, f_5445228));
    public static final Enchantment AQUA_AFFINITY = m_2987493("aqua_affinity", new AquaAffinityEnchantment(Enchantment.Rarity.RARE, f_5445228));
    public static final Enchantment THORNS = m_2987493("thorns", new ThornsEnchantment(Enchantment.Rarity.VERY_RARE, f_5445228));
    public static final Enchantment DEPTH_STRIDER = m_2987493("depth_strider", new DepthStriderEnchantment(Enchantment.Rarity.RARE, f_5445228));
    public static final Enchantment FROST_WALKER = m_2987493("frost_walker", new FrostWalkerEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.FEET));
    public static final Enchantment BINDING_CURSE = m_2987493("binding_curse", new BindingCurseEnchantment(Enchantment.Rarity.VERY_RARE, f_5445228));
    public static final Enchantment SHARPNESS = m_2987493("sharpness", new DamageEnchantment(Enchantment.Rarity.COMMON, 0, EquipmentSlot.MAIN_HAND));
    public static final Enchantment SMITE = m_2987493("smite", new DamageEnchantment(Enchantment.Rarity.UNCOMMON, 1, EquipmentSlot.MAIN_HAND));
    public static final Enchantment BANE_OF_ARTHROPODS = m_2987493(
        "bane_of_arthropods", new DamageEnchantment(Enchantment.Rarity.UNCOMMON, 2, EquipmentSlot.MAIN_HAND)
    );
    public static final Enchantment KNOCKBACK = m_2987493("knockback", new KnockbackEnchantment(Enchantment.Rarity.UNCOMMON, EquipmentSlot.MAIN_HAND));
    public static final Enchantment FIRE_ASPECT = m_2987493("fire_aspect", new FireAspectEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
    public static final Enchantment LOOTING = m_2987493(
        "looting", new BetterLootEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.WEAPON, EquipmentSlot.MAIN_HAND)
    );
    public static final Enchantment SWEEPING = m_2987493("sweeping", new SweepingEdgeEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
    public static final Enchantment EFFICIENCY = m_2987493("efficiency", new EfficiencyEnchantment(Enchantment.Rarity.COMMON, EquipmentSlot.MAIN_HAND));
    public static final Enchantment SILK_TOUCH = m_2987493("silk_touch", new SilkTouchEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.MAIN_HAND));
    public static final Enchantment UNBREAKING = m_2987493("unbreaking", new UnbreakingEnchantment(Enchantment.Rarity.UNCOMMON, EquipmentSlot.MAIN_HAND));
    public static final Enchantment FORTUNE = m_2987493(
        "fortune", new BetterLootEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.DIGGER, EquipmentSlot.MAIN_HAND)
    );
    public static final Enchantment POWER = m_2987493("power", new PowerEnchantment(Enchantment.Rarity.COMMON, EquipmentSlot.MAIN_HAND));
    public static final Enchantment PUNCH = m_2987493("punch", new PunchEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
    public static final Enchantment FLAME = m_2987493("flame", new FlameEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
    public static final Enchantment INFINITY = m_2987493("infinity", new InfinityEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.MAIN_HAND));
    public static final Enchantment LUCK_OF_THE_SEA = m_2987493(
        "luck_of_the_sea", new BetterLootEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.FISHING_ROD, EquipmentSlot.MAIN_HAND)
    );
    public static final Enchantment LURE = m_2987493(
        "lure", new LureEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.FISHING_ROD, EquipmentSlot.MAIN_HAND)
    );
    public static final Enchantment LOYALTY = m_2987493("loyalty", new LoyaltyEnchantment(Enchantment.Rarity.UNCOMMON, EquipmentSlot.MAIN_HAND));
    public static final Enchantment IMPALING = m_2987493("impaling", new ImpalingEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
    public static final Enchantment RIPTIDE = m_2987493("riptide", new RiptideEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
    public static final Enchantment CHANNELING = m_2987493("channeling", new ChannelingEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.MAIN_HAND));
    public static final Enchantment f_9443332 = m_2987493("multishot", new C_6345313(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
    public static final Enchantment f_1043930 = m_2987493("quick_charge", new C_4014472(Enchantment.Rarity.UNCOMMON, EquipmentSlot.MAIN_HAND));
    public static final Enchantment f_2307101 = m_2987493("piercing", new C_9920407(Enchantment.Rarity.COMMON, EquipmentSlot.MAIN_HAND));
    public static final Enchantment MENDING = m_2987493("mending", new MendingEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.values()));
    public static final Enchantment VANISHING_CURSE = m_2987493(
        "vanishing_curse", new VanishingCurseEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.values())
    );

    private static Enchantment m_2987493(String string, Enchantment enchantment) {
        return Registry.register(Registry.ENCHANTMENT, string, enchantment);
    }
}

