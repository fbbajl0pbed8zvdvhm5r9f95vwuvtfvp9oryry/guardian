package net.minecraft.enchantment;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MobType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Utils;
import net.minecraft.util.registry.Registry;

public abstract class Enchantment {
    private final EquipmentSlot[] slots;
    private final Enchantment.Rarity rarity;
    @Nullable
    public EnchantmentCategory category;
    @Nullable
    protected String key;

    @Nullable
    @Environment(EnvType.CLIENT)
    public static Enchantment byId(int i) {
        return Registry.ENCHANTMENT.get(i);
    }

    protected Enchantment(Enchantment.Rarity rarity, EnchantmentCategory enchantmentCategory, EquipmentSlot[] equipmentSlots) {
        this.rarity = rarity;
        this.category = enchantmentCategory;
        this.slots = equipmentSlots;
    }

    public Map<EquipmentSlot, ItemStack> getEquipment(LivingEntity livingEntity) {
        Map<EquipmentSlot, ItemStack> map = Maps.newEnumMap(EquipmentSlot.class);

        for (EquipmentSlot equipmentSlot : this.slots) {
            ItemStack itemStack = livingEntity.getEquipment(equipmentSlot);
            if (!itemStack.isEmpty()) {
                map.put(equipmentSlot, itemStack);
            }
        }

        return map;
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

    public int m_92551733(int i) {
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
            this.key = Utils.makeTranslationKey("enchantment", Registry.ENCHANTMENT.getKey(this));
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

