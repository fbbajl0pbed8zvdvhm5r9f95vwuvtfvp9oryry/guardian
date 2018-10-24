package net.minecraft.enchantment;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.unmapped.C_46029038;
import net.minecraft.unmapped.C_86052048;
import net.minecraft.unmapped.C_96552577;
import net.minecraft.util.registry.Registry;

public class Enchantments {
    private static final EquipmentSlot[] f_04543390 = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    public static final Enchantment PROTECTION = m_10413967(
        "protection", new ProtectionEnchantment(Enchantment.Rarity.COMMON, ProtectionEnchantment.Type.ALL, f_04543390)
    );
    public static final Enchantment FIRE_PROTECTION = m_10413967(
        "fire_protection", new ProtectionEnchantment(Enchantment.Rarity.UNCOMMON, ProtectionEnchantment.Type.FIRE, f_04543390)
    );
    public static final Enchantment FEATHER_FALLING = m_10413967(
        "feather_falling", new ProtectionEnchantment(Enchantment.Rarity.UNCOMMON, ProtectionEnchantment.Type.FALL, f_04543390)
    );
    public static final Enchantment BLAST_PROTECTION = m_10413967(
        "blast_protection", new ProtectionEnchantment(Enchantment.Rarity.RARE, ProtectionEnchantment.Type.EXPLOSION, f_04543390)
    );
    public static final Enchantment PROJECTILE_PROTECTION = m_10413967(
        "projectile_protection", new ProtectionEnchantment(Enchantment.Rarity.UNCOMMON, ProtectionEnchantment.Type.PROJECTILE, f_04543390)
    );
    public static final Enchantment RESPIRATION = m_10413967("respiration", new RespirationEnchantment(Enchantment.Rarity.RARE, f_04543390));
    public static final Enchantment AQUA_AFFINITY = m_10413967("aqua_affinity", new AquaAffinityEnchantment(Enchantment.Rarity.RARE, f_04543390));
    public static final Enchantment THORNS = m_10413967("thorns", new ThornsEnchantment(Enchantment.Rarity.VERY_RARE, f_04543390));
    public static final Enchantment DEPTH_STRIDER = m_10413967("depth_strider", new DepthStriderEnchantment(Enchantment.Rarity.RARE, f_04543390));
    public static final Enchantment FROST_WALKER = m_10413967("frost_walker", new FrostWalkerEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.FEET));
    public static final Enchantment BINDING_CURSE = m_10413967("binding_curse", new BindingCurseEnchantment(Enchantment.Rarity.VERY_RARE, f_04543390));
    public static final Enchantment SHARPNESS = m_10413967("sharpness", new DamageEnchantment(Enchantment.Rarity.COMMON, 0, EquipmentSlot.MAIN_HAND));
    public static final Enchantment SMITE = m_10413967("smite", new DamageEnchantment(Enchantment.Rarity.UNCOMMON, 1, EquipmentSlot.MAIN_HAND));
    public static final Enchantment BANE_OF_ARTHROPODS = m_10413967(
        "bane_of_arthropods", new DamageEnchantment(Enchantment.Rarity.UNCOMMON, 2, EquipmentSlot.MAIN_HAND)
    );
    public static final Enchantment KNOCKBACK = m_10413967("knockback", new KnockbackEnchantment(Enchantment.Rarity.UNCOMMON, EquipmentSlot.MAIN_HAND));
    public static final Enchantment FIRE_ASPECT = m_10413967("fire_aspect", new FireAspectEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
    public static final Enchantment LOOTING = m_10413967(
        "looting", new BetterLootEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.WEAPON, EquipmentSlot.MAIN_HAND)
    );
    public static final Enchantment SWEEPING = m_10413967("sweeping", new SweepingEdgeEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
    public static final Enchantment EFFICIENCY = m_10413967("efficiency", new EfficiencyEnchantment(Enchantment.Rarity.COMMON, EquipmentSlot.MAIN_HAND));
    public static final Enchantment SILK_TOUCH = m_10413967("silk_touch", new SilkTouchEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.MAIN_HAND));
    public static final Enchantment UNBREAKING = m_10413967("unbreaking", new UnbreakingEnchantment(Enchantment.Rarity.UNCOMMON, EquipmentSlot.MAIN_HAND));
    public static final Enchantment FORTUNE = m_10413967(
        "fortune", new BetterLootEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.DIGGER, EquipmentSlot.MAIN_HAND)
    );
    public static final Enchantment POWER = m_10413967("power", new PowerEnchantment(Enchantment.Rarity.COMMON, EquipmentSlot.MAIN_HAND));
    public static final Enchantment PUNCH = m_10413967("punch", new PunchEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
    public static final Enchantment FLAME = m_10413967("flame", new FlameEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
    public static final Enchantment INFINITY = m_10413967("infinity", new InfinityEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.MAIN_HAND));
    public static final Enchantment LUCK_OF_THE_SEA = m_10413967(
        "luck_of_the_sea", new BetterLootEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.FISHING_ROD, EquipmentSlot.MAIN_HAND)
    );
    public static final Enchantment LURE = m_10413967(
        "lure", new LureEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.FISHING_ROD, EquipmentSlot.MAIN_HAND)
    );
    public static final Enchantment LOYALTY = m_10413967("loyalty", new LoyaltyEnchantment(Enchantment.Rarity.UNCOMMON, EquipmentSlot.MAIN_HAND));
    public static final Enchantment IMPALING = m_10413967("impaling", new ImpalingEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
    public static final Enchantment RIPTIDE = m_10413967("riptide", new RiptideEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
    public static final Enchantment CHANNELING = m_10413967("channeling", new ChannelingEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.MAIN_HAND));
    public static final Enchantment MULTISHOT = m_10413967("multishot", new C_46029038(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
    public static final Enchantment QUICK_CHARGE = m_10413967("quick_charge", new C_86052048(Enchantment.Rarity.UNCOMMON, EquipmentSlot.MAIN_HAND));
    public static final Enchantment PIERCING = m_10413967("piercing", new C_96552577(Enchantment.Rarity.COMMON, EquipmentSlot.MAIN_HAND));
    public static final Enchantment MENDING = m_10413967("mending", new MendingEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.values()));
    public static final Enchantment VANISHING_CURSE = m_10413967(
        "vanishing_curse", new VanishingCurseEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.values())
    );

    private static Enchantment m_10413967(String string, Enchantment enchantment) {
        return Registry.register(Registry.ENCHANTMENT, string, enchantment);
    }
}

