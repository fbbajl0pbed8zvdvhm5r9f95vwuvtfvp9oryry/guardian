package net.minecraft.world.item.enchantment;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class Enchantment implements FeatureElement {
    private final Enchantment.EnchantmentDefinition definition;
    /**
     * The descriptionId for the enchantment. Commonly used to create localization keys.
     */
    @Nullable
    protected String descriptionId;
    private final Holder.Reference<Enchantment> builtInRegistryHolder = BuiltInRegistries.ENCHANTMENT.createIntrusiveHolder(this);

    public static Enchantment.Cost constantCost(int cost) {
        return new Enchantment.Cost(cost, 0);
    }

    public static Enchantment.Cost dynamicCost(int base, int perLevel) {
        return new Enchantment.Cost(base, perLevel);
    }

    public static Enchantment.EnchantmentDefinition definition(
        TagKey<Item> supportedItems,
        TagKey<Item> primaryItems,
        int weight,
        int maxLevel,
        Enchantment.Cost minCost,
        Enchantment.Cost maxCost,
        int anvilCost,
        EquipmentSlot... slots
    ) {
        return new Enchantment.EnchantmentDefinition(
            supportedItems, Optional.of(primaryItems), weight, maxLevel, minCost, maxCost, anvilCost, FeatureFlags.DEFAULT_FLAGS, slots
        );
    }

    public static Enchantment.EnchantmentDefinition definition(
        TagKey<Item> supportedItems, int weight, int maxLevel, Enchantment.Cost minCost, Enchantment.Cost maxCost, int anvilCost, EquipmentSlot... slots
    ) {
        return new Enchantment.EnchantmentDefinition(
            supportedItems, Optional.empty(), weight, maxLevel, minCost, maxCost, anvilCost, FeatureFlags.DEFAULT_FLAGS, slots
        );
    }

    public static Enchantment.EnchantmentDefinition definition(
        TagKey<Item> supportedItems,
        int weight,
        int maxLevel,
        Enchantment.Cost minCost,
        Enchantment.Cost maxCost,
        int anvilCost,
        FeatureFlagSet requiredFeatures,
        EquipmentSlot... slots
    ) {
        return new Enchantment.EnchantmentDefinition(supportedItems, Optional.empty(), weight, maxLevel, minCost, maxCost, anvilCost, requiredFeatures, slots);
    }

    /**
     * Gets an {@code Enchantment} from the registry using its internal numeric Id.
     * 
     * @param id The internal numeric id of the enchantment.
     */
    @Nullable
    public static Enchantment byId(int id) {
        return BuiltInRegistries.ENCHANTMENT.byId(id);
    }

    public Enchantment(Enchantment.EnchantmentDefinition definition) {
        this.definition = definition;
    }

    /**
     * Creates a new map containing all items equipped by an entity in {@linkplain #slots slots that the enchantment cares about}. These items are not tested for having the enchantment.
     * 
     * @param entity The entity to collect equipment for.
     */
    public Map<EquipmentSlot, ItemStack> getSlotItems(LivingEntity entity) {
        Map<EquipmentSlot, ItemStack> map = Maps.newEnumMap(EquipmentSlot.class);

        for (EquipmentSlot equipmentSlot : this.definition.slots()) {
            ItemStack itemStack = entity.getItemBySlot(equipmentSlot);
            if (!itemStack.isEmpty()) {
                map.put(equipmentSlot, itemStack);
            }
        }

        return map;
    }

    public final TagKey<Item> getSupportedItems() {
        return this.definition.supportedItems();
    }

    public final boolean isPrimaryItem(ItemStack stack) {
        return this.definition.primaryItems.isEmpty() || stack.is(this.definition.primaryItems.get());
    }

    public final int getWeight() {
        return this.definition.weight();
    }

    public final int getAnvilCost() {
        return this.definition.anvilCost();
    }

    /**
     * Gets the minimum level of the enchantment under normal circumstances such as the enchanting table. This limit is not strictly enforced and may be ignored through custom item NBT or other customizations.
     */
    public final int getMinLevel() {
        return 1;
    }

    /**
     * Gets the maximum level of the enchantment under normal circumstances such as the enchanting table. This limit is not strictly enforced and may be ignored through custom item NBT or other customizations.
     */
    public final int getMaxLevel() {
        return this.definition.maxLevel();
    }

    /**
     * Returns the minimal value of enchantability needed on the enchantment level passed.
     */
    public final int getMinCost(int level) {
        return this.definition.minCost().calculate(level);
    }

    public final int getMaxCost(int level) {
        return this.definition.maxCost().calculate(level);
    }

    /**
     * Calculates the amount of additional damage protection to provide when a user is damaged.
     * 
     * @param level The level of the enchantment being used.
     * @param source The source of the damage.
     */
    public int getDamageProtection(int level, DamageSource source) {
        return 0;
    }

    public float getDamageBonus(int level, @Nullable EntityType<?> creatureType) {
        return 0.0F;
    }

    /**
     * Checks if the enchantment is compatible with another enchantment.
     * @return Whether both enchantments agree that they are compatible with each other.
     * 
     * @param other The other enchantment to test compatibility with.
     */
    public final boolean isCompatibleWith(Enchantment other) {
        return this.checkCompatibility(other) && other.checkCompatibility(this);
    }

    /**
     * Checks if the enchantment can be applied with another enchantment. Being incompatible will prevent the two enchantments from being applied to the same item.
     * @return Whether the two enchantments are compatible.
     * 
     * @param other The other enchantment to test compatibility with.
     */
    protected boolean checkCompatibility(Enchantment other) {
        return this != other;
    }

    /**
     * Lazily initializes a {@code descriptionId} for an enchantment using the enchantment's registry name.
     */
    protected String getOrCreateDescriptionId() {
        if (this.descriptionId == null) {
            this.descriptionId = Util.makeDescriptionId("enchantment", BuiltInRegistries.ENCHANTMENT.getKey(this));
        }

        return this.descriptionId;
    }

    /**
     * Gets the description Id of the enchantment. This is commonly used to create localization keys.
     */
    public String getDescriptionId() {
        return this.getOrCreateDescriptionId();
    }

    /**
     * Gets the name of the enchantment with the level appended to the end. The game will attempt to convert the letter to roman numerals.
     * @return The name of the enchantment with the level appended to the end.
     * 
     * @param level The level of the enchantment.
     */
    public Component getFullname(int level) {
        MutableComponent mutableComponent = Component.translatable(this.getDescriptionId());
        if (this.isCurse()) {
            mutableComponent.withStyle(ChatFormatting.RED);
        } else {
            mutableComponent.withStyle(ChatFormatting.GRAY);
        }

        if (level != 1 || this.getMaxLevel() != 1) {
            mutableComponent.append(CommonComponents.SPACE).append(Component.translatable("enchantment.level." + level));
        }

        return mutableComponent;
    }

    /**
     * Checks if the enchantment can be applied to a given ItemStack.
     * 
     * @param stack The ItemStack to test.
     */
    public boolean canEnchant(ItemStack stack) {
        return stack.getItem().builtInRegistryHolder().is(this.definition.supportedItems());
    }

    /**
     * A hook that is called every time an entity with this enchantment attacks another entity.
     * 
     * @param attacker The user of the enchantment.
     * @param target The entity being attacked.
     * @param level The level of the enchantment.
     */
    public void doPostAttack(LivingEntity attacker, Entity target, int level) {
    }

    /**
     * A hook that is called every time an entity with this enchantment is attacked by another entity.
     * 
     * @param target The target with the enchantment.
     * @param attacker The entity that attacked the target.
     * @param level The level of the enchantment.
     */
    public void doPostHurt(LivingEntity target, Entity attacker, int level) {
    }

    public void doPostItemStackHurt(LivingEntity attacker, Entity target, int level) {
    }

    /**
     * Checks if the enchantment should be considered a treasure enchantment. These enchantments can not be obtained using the enchantment table. The mending enchantment is an example of a treasure enchantment.
     * @return Whether the enchantment is a treasure enchantment.
     */
    public boolean isTreasureOnly() {
        return false;
    }

    /**
     * Checks if the enchantment is considered a curse. These enchantments are treated as debuffs and can not be removed from items under normal circumstances.
     * @return Whether the enchantment is a curse.
     */
    public boolean isCurse() {
        return false;
    }

    /**
     * Checks if the enchantment can be traded by NPCs like villagers.
     * @return Whether this enchantment can be traded.
     */
    public boolean isTradeable() {
        return true;
    }

    /**
     * Checks if the enchantment can be discovered by game mechanics which pull random enchantments from the enchantment registry.
     * @return Whether the enchantment can be discovered.
     */
    public boolean isDiscoverable() {
        return true;
    }

    @Deprecated
    public Holder.Reference<Enchantment> builtInRegistryHolder() {
        return this.builtInRegistryHolder;
    }

    @Override
    public FeatureFlagSet requiredFeatures() {
        return this.definition.requiredFeatures();
    }

    public record Cost(int base, int perLevel) {
        public int calculate(int level) {
            return this.base + this.perLevel * (level - 1);
        }
    }

    public record EnchantmentDefinition(
        TagKey<Item> supportedItems,
        Optional<TagKey<Item>> primaryItems,
        int weight,
        int maxLevel,
        Enchantment.Cost minCost,
        Enchantment.Cost maxCost,
        int anvilCost,
        FeatureFlagSet requiredFeatures,
        EquipmentSlot[] slots
    ) {
    }
}

