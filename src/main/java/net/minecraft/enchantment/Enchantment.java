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
import net.minecraft.util.Utils;
import net.minecraft.util.registry.IdRegistry;

public abstract class Enchantment {
    public static final IdRegistry<Identifier, Enchantment> REGISTRY = new IdRegistry<>();
    private final EquipmentSlot[] slots;
    private final Enchantment.Rarity rarity;
    @Nullable
    public EnchantmentCategory category;
    @Nullable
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

    protected String makeTranslationKey() {
        if (this.key == null) {
            this.key = Utils.makeTranslationKey("enchantment", REGISTRY.getKey(this));
        }

        return this.key;
    }

    public String getTranslationKey() {
        return this.makeTranslationKey();
    }

    public Text getName(int i) {
        Text text = new TranslatableText(this.getTranslationKey());
        if (this.isCurse()) {
            text.setFormatting(Formatting.RED);
        } else {
            text.setFormatting(Formatting.GRAY);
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
        register("protection", new ProtectionEnchantment(Enchantment.Rarity.COMMON, ProtectionEnchantment.Type.ALL, equipmentSlots));
        register("fire_protection", new ProtectionEnchantment(Enchantment.Rarity.UNCOMMON, ProtectionEnchantment.Type.FIRE, equipmentSlots));
        register("feather_falling", new ProtectionEnchantment(Enchantment.Rarity.UNCOMMON, ProtectionEnchantment.Type.FALL, equipmentSlots));
        register("blast_protection", new ProtectionEnchantment(Enchantment.Rarity.RARE, ProtectionEnchantment.Type.EXPLOSION, equipmentSlots));
        register("projectile_protection", new ProtectionEnchantment(Enchantment.Rarity.UNCOMMON, ProtectionEnchantment.Type.PROJECTILE, equipmentSlots));
        register("respiration", new RespirationEnchantment(Enchantment.Rarity.RARE, equipmentSlots));
        register("aqua_affinity", new AquaAffinityEnchantment(Enchantment.Rarity.RARE, equipmentSlots));
        register("thorns", new ThornsEnchantment(Enchantment.Rarity.VERY_RARE, equipmentSlots));
        register("depth_strider", new DepthStriderEnchantment(Enchantment.Rarity.RARE, equipmentSlots));
        register("frost_walker", new FrostWalkerEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.FEET));
        register("binding_curse", new BindingCurseEnchantment(Enchantment.Rarity.VERY_RARE, equipmentSlots));
        register("sharpness", new DamageEnchantment(Enchantment.Rarity.COMMON, 0, EquipmentSlot.MAIN_HAND));
        register("smite", new DamageEnchantment(Enchantment.Rarity.UNCOMMON, 1, EquipmentSlot.MAIN_HAND));
        register("bane_of_arthropods", new DamageEnchantment(Enchantment.Rarity.UNCOMMON, 2, EquipmentSlot.MAIN_HAND));
        register("knockback", new KnockbackEnchantment(Enchantment.Rarity.UNCOMMON, EquipmentSlot.MAIN_HAND));
        register("fire_aspect", new FireAspectEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
        register("looting", new BetterLootEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.WEAPON, EquipmentSlot.MAIN_HAND));
        register("sweeping", new SweepingEdgeEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
        register("efficiency", new EfficiencyEnchantment(Enchantment.Rarity.COMMON, EquipmentSlot.MAIN_HAND));
        register("silk_touch", new SilkTouchEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.MAIN_HAND));
        register("unbreaking", new UnbreakingEnchantment(Enchantment.Rarity.UNCOMMON, EquipmentSlot.MAIN_HAND));
        register("fortune", new BetterLootEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.DIGGER, EquipmentSlot.MAIN_HAND));
        register("power", new PowerEnchantment(Enchantment.Rarity.COMMON, EquipmentSlot.MAIN_HAND));
        register("punch", new PunchEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
        register("flame", new FlameEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
        register("infinity", new InfinityEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.MAIN_HAND));
        register("luck_of_the_sea", new BetterLootEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.FISHING_ROD, EquipmentSlot.MAIN_HAND));
        register("lure", new LureEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.FISHING_ROD, EquipmentSlot.MAIN_HAND));
        register("loyalty", new LoyaltyEnchantment(Enchantment.Rarity.UNCOMMON, EquipmentSlot.MAIN_HAND));
        register("impaling", new ImpalingEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
        register("riptide", new RiptideEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAIN_HAND));
        register("channeling", new ChannelingEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.MAIN_HAND));
        register("mending", new MendingEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.values()));
        register("vanishing_curse", new VanishingCurseEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.values()));
    }

    private static void register(String string, Enchantment enchantment) {
        REGISTRY.put(new Identifier(string), enchantment);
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

