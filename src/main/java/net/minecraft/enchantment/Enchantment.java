package net.minecraft.enchantment;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
    @Environment(EnvType.CLIENT)
    public static Enchantment byId(int i) {
        return REGISTRY.get(i);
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
        REGISTRY.put(new Identifier("protection"), new ProtectionEnchantment(Enchantment.Rarity.COMMON, ProtectionEnchantment.Type.ALL, equipmentSlots));
        REGISTRY.put(new Identifier("fire_protection"), new ProtectionEnchantment(Enchantment.Rarity.UNCOMMON, ProtectionEnchantment.Type.FIRE, equipmentSlots));
        REGISTRY.put(new Identifier("feather_falling"), new ProtectionEnchantment(Enchantment.Rarity.UNCOMMON, ProtectionEnchantment.Type.FALL, equipmentSlots));
        REGISTRY.put(
            new Identifier("blast_protection"), new ProtectionEnchantment(Enchantment.Rarity.RARE, ProtectionEnchantment.Type.EXPLOSION, equipmentSlots)
        );
        REGISTRY.put(
            new Identifier("projectile_protection"),
            new ProtectionEnchantment(Enchantment.Rarity.UNCOMMON, ProtectionEnchantment.Type.PROJECTILE, equipmentSlots)
        );
        REGISTRY.put(new Identifier("respiration"), new RespirationEnchantment(Enchantment.Rarity.RARE, equipmentSlots));
        REGISTRY.put(new Identifier("aqua_affinity"), new AquaAffinityEnchantment(Enchantment.Rarity.RARE, equipmentSlots));
        REGISTRY.put(new Identifier("thorns"), new ThornsEnchantment(Enchantment.Rarity.VERY_RARE, equipmentSlots));
        REGISTRY.put(new Identifier("depth_strider"), new DepthStriderEnchantment(Enchantment.Rarity.RARE, equipmentSlots));
        REGISTRY.put(new Identifier("frost_walker"), new FrostWalkerEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.FEET));
        REGISTRY.put(new Identifier("binding_curse"), new BindingCurseEnchantment(Enchantment.Rarity.VERY_RARE, equipmentSlots));
        REGISTRY.put(new Identifier("sharpness"), new DamageEnchantment(Enchantment.Rarity.COMMON, 0, EquipmentSlot.MAIN_HAND));
        REGISTRY.put(new Identifier("smite"), new DamageEnchantment(Enchantment.Rarity.UNCOMMON, 1, EquipmentSlot.MAIN_HAND));
        REGISTRY.put(new Identifier("bane_of_arthropods"), new DamageEnchantment(Enchantment.Rarity.UNCOMMON, 2, EquipmentSlot.MAIN_HAND));
        REGISTRY.put(new Identifier("knockback"), new KnockbackEnchantment(Enchantment.Rarity.UNCOMMON, EquipmentSlot.MAIN_HAND));
        REGISTRY.put(new Identifier("fire_aspect"), new FireAspectEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
        REGISTRY.put(new Identifier("looting"), new BetterLootEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.WEAPON, EquipmentSlot.MAIN_HAND));
        REGISTRY.put(new Identifier("sweeping"), new SweepingEdgeEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
        REGISTRY.put(new Identifier("efficiency"), new EfficiencyEnchantment(Enchantment.Rarity.COMMON, EquipmentSlot.MAIN_HAND));
        REGISTRY.put(new Identifier("silk_touch"), new SilkTouchEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.MAIN_HAND));
        REGISTRY.put(new Identifier("unbreaking"), new UnbreakingEnchantment(Enchantment.Rarity.UNCOMMON, EquipmentSlot.MAIN_HAND));
        REGISTRY.put(new Identifier("fortune"), new BetterLootEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.DIGGER, EquipmentSlot.MAIN_HAND));
        REGISTRY.put(new Identifier("power"), new PowerEnchantment(Enchantment.Rarity.COMMON, EquipmentSlot.MAIN_HAND));
        REGISTRY.put(new Identifier("punch"), new PunchEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
        REGISTRY.put(new Identifier("flame"), new FlameEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
        REGISTRY.put(new Identifier("infinity"), new InfinityEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.MAIN_HAND));
        REGISTRY.put(
            new Identifier("luck_of_the_sea"), new BetterLootEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.FISHING_ROD, EquipmentSlot.MAIN_HAND)
        );
        REGISTRY.put(new Identifier("lure"), new LureEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.FISHING_ROD, EquipmentSlot.MAIN_HAND));
        REGISTRY.put(new Identifier("loyalty"), new LoyaltyEnchantment(Enchantment.Rarity.COMMON, EquipmentSlot.MAIN_HAND));
        REGISTRY.put(new Identifier("impaling"), new ImpalingEnchantment(Enchantment.Rarity.UNCOMMON, EquipmentSlot.MAIN_HAND));
        REGISTRY.put(new Identifier("riptide"), new RiptideEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
        REGISTRY.put(new Identifier("channeling"), new ChannelingEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.MAIN_HAND));
        REGISTRY.put(new Identifier("mending"), new MendingEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.values()));
        REGISTRY.put(new Identifier("vanishing_curse"), new VanishingCurseEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.values()));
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

