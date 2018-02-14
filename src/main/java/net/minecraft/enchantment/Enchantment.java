package net.minecraft.enchantment;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MobType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.registry.IdRegistry;

public abstract class Enchantment {
    public static final IdRegistry<Identifier, Enchantment> REGISTRY = new IdRegistry<>();
    private final EquipmentSlot[] slots;
    private final Enchantment.Rarity rarity;
    @Nullable
    public EnchantmentCategory category;
    protected String key;

    @Nullable
    public static Enchantment byId(int i) {
        return REGISTRY.get(i);
    }

    public static int getId(Enchantment enchantment) {
        return REGISTRY.getId(enchantment);
    }

    protected Enchantment(Enchantment.Rarity rarity, EnchantmentCategory enchantmentCategory, EquipmentSlot[] equipmentSlots) {
        this.rarity = rarity;
        this.category = enchantmentCategory;
        this.slots = equipmentSlots;
    }

    public List<ItemStack> getEquipment(LivingEntity livingEntity) {
        List<ItemStack> list = Lists.newArrayList();

        for (EquipmentSlot equipmentSlot : this.slots) {
            ItemStack itemStack = livingEntity.getEquipment(equipmentSlot);
            if (!itemStack.isEmpty()) {
                list.add(itemStack);
            }
        }

        return list;
    }

    public Enchantment.Rarity getRarity() {
        return this.rarity;
    }

    public int getMinLevel() {
        return 1;
    }

    public int getMaxLevel() {
        return 1;
    }

    public int getMinXpRequirement(int i) {
        return 1 + i * 10;
    }

    public int getMaxXpRequirement(int i) {
        return this.getMinXpRequirement(i) + 5;
    }

    public int getExtraProtection(int i, DamageSource damageSource) {
        return 0;
    }

    public float getExtraDamage(int i, MobType mobType) {
        return 0.0F;
    }

    public final boolean isCompatibleWith(Enchantment enchantment) {
        return this.isCompatible(enchantment) && enchantment.isCompatible(this);
    }

    protected boolean isCompatible(Enchantment enchantment) {
        return this != enchantment;
    }

    public Enchantment setKey(String string) {
        this.key = string;
        return this;
    }

    public String getTranslationKey() {
        return "enchantment." + this.key;
    }

    public Text getName(int i) {
        Text text = new TranslatableText(this.getTranslationKey());
        if (this.isCurse()) {
            text.getStyle().setColor(Formatting.RED);
        }

        if (i != 1 || this.getMaxLevel() != 1) {
            text.append(" ").append(new TranslatableText("enchantment.level." + i));
        }

        return text;
    }

    public boolean canEnchant(ItemStack itemStack) {
        return this.category.canEnchant(itemStack.getItem());
    }

    public void applyDamageWildcard(LivingEntity livingEntity, Entity entity, int i) {
    }

    public void applyProtectionWildcard(LivingEntity livingEntity, Entity entity, int i) {
    }

    public boolean isTreasure() {
        return false;
    }

    public boolean isCurse() {
        return false;
    }

    public static void init() {
        EquipmentSlot[] equipmentSlots = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        REGISTRY.register(0, new Identifier("protection"), new ProtectionEnchantment(Enchantment.Rarity.COMMON, ProtectionEnchantment.Type.ALL, equipmentSlots));
        REGISTRY.register(
            1, new Identifier("fire_protection"), new ProtectionEnchantment(Enchantment.Rarity.UNCOMMON, ProtectionEnchantment.Type.FIRE, equipmentSlots)
        );
        REGISTRY.register(
            2, new Identifier("feather_falling"), new ProtectionEnchantment(Enchantment.Rarity.UNCOMMON, ProtectionEnchantment.Type.FALL, equipmentSlots)
        );
        REGISTRY.register(
            3, new Identifier("blast_protection"), new ProtectionEnchantment(Enchantment.Rarity.RARE, ProtectionEnchantment.Type.EXPLOSION, equipmentSlots)
        );
        REGISTRY.register(
            4,
            new Identifier("projectile_protection"),
            new ProtectionEnchantment(Enchantment.Rarity.UNCOMMON, ProtectionEnchantment.Type.PROJECTILE, equipmentSlots)
        );
        REGISTRY.register(5, new Identifier("respiration"), new RespirationEnchantment(Enchantment.Rarity.RARE, equipmentSlots));
        REGISTRY.register(6, new Identifier("aqua_affinity"), new AquaAffinityEnchantment(Enchantment.Rarity.RARE, equipmentSlots));
        REGISTRY.register(7, new Identifier("thorns"), new ThornsEnchantment(Enchantment.Rarity.VERY_RARE, equipmentSlots));
        REGISTRY.register(8, new Identifier("depth_strider"), new DepthStriderEnchantment(Enchantment.Rarity.RARE, equipmentSlots));
        REGISTRY.register(9, new Identifier("frost_walker"), new FrostWalkerEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.FEET));
        REGISTRY.register(10, new Identifier("binding_curse"), new BindingCurseEnchantment(Enchantment.Rarity.VERY_RARE, equipmentSlots));
        REGISTRY.register(16, new Identifier("sharpness"), new DamageEnchantment(Enchantment.Rarity.COMMON, 0, EquipmentSlot.MAIN_HAND));
        REGISTRY.register(17, new Identifier("smite"), new DamageEnchantment(Enchantment.Rarity.UNCOMMON, 1, EquipmentSlot.MAIN_HAND));
        REGISTRY.register(18, new Identifier("bane_of_arthropods"), new DamageEnchantment(Enchantment.Rarity.UNCOMMON, 2, EquipmentSlot.MAIN_HAND));
        REGISTRY.register(19, new Identifier("knockback"), new KnockbackEnchantment(Enchantment.Rarity.UNCOMMON, EquipmentSlot.MAIN_HAND));
        REGISTRY.register(20, new Identifier("fire_aspect"), new FireAspectEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
        REGISTRY.register(
            21, new Identifier("looting"), new BetterLootEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.WEAPON, EquipmentSlot.MAIN_HAND)
        );
        REGISTRY.register(22, new Identifier("sweeping"), new SweepingEdgeEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
        REGISTRY.register(32, new Identifier("efficiency"), new EfficiencyEnchantment(Enchantment.Rarity.COMMON, EquipmentSlot.MAIN_HAND));
        REGISTRY.register(33, new Identifier("silk_touch"), new SilkTouchEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.MAIN_HAND));
        REGISTRY.register(34, new Identifier("unbreaking"), new UnbreakingEnchantment(Enchantment.Rarity.UNCOMMON, EquipmentSlot.MAIN_HAND));
        REGISTRY.register(
            35, new Identifier("fortune"), new BetterLootEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.DIGGER, EquipmentSlot.MAIN_HAND)
        );
        REGISTRY.register(48, new Identifier("power"), new PowerEnchantment(Enchantment.Rarity.COMMON, EquipmentSlot.MAIN_HAND));
        REGISTRY.register(49, new Identifier("punch"), new PunchEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
        REGISTRY.register(50, new Identifier("flame"), new FlameEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
        REGISTRY.register(51, new Identifier("infinity"), new InfinityEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.MAIN_HAND));
        REGISTRY.register(
            61, new Identifier("luck_of_the_sea"), new BetterLootEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.FISHING_ROD, EquipmentSlot.MAIN_HAND)
        );
        REGISTRY.register(62, new Identifier("lure"), new LureEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.FISHING_ROD, EquipmentSlot.MAIN_HAND));
        REGISTRY.register(65, new Identifier("loyalty"), new LoyaltyEnchantment(Enchantment.Rarity.COMMON, EquipmentSlot.MAIN_HAND));
        REGISTRY.register(66, new Identifier("impaling"), new ImpalingEnchantment(Enchantment.Rarity.UNCOMMON, EquipmentSlot.MAIN_HAND));
        REGISTRY.register(67, new Identifier("riptide"), new RiptideEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
        REGISTRY.register(68, new Identifier("channeling"), new ChannelingEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.MAIN_HAND));
        REGISTRY.register(70, new Identifier("mending"), new MendingEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.values()));
        REGISTRY.register(71, new Identifier("vanishing_curse"), new VanishingCurseEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.values()));
    }

    public enum Rarity {
        COMMON(10),
        UNCOMMON(5),
        RARE(2),
        VERY_RARE(1);

        private final int weight;

        Rarity(int i) {
            this.weight = i;
        }

        public int getWeight() {
            return this.weight;
        }
    }
}

