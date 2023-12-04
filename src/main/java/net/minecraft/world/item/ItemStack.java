package net.minecraft.world.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.DigDurabilityEnchantment;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import org.slf4j.Logger;

public final class ItemStack {
    public static final Codec<ItemStack> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("id").forGetter(ItemStack::getItemHolder),
                Codec.INT.fieldOf("Count").forGetter(ItemStack::getCount),
                CompoundTag.CODEC.optionalFieldOf("tag").forGetter(itemStack -> Optional.ofNullable(itemStack.getTag()))
            )
            .apply(instance, ItemStack::new)
    );
    private static final Codec<Item> ITEM_NON_AIR_CODEC = ExtraCodecs.validate(
        BuiltInRegistries.ITEM.byNameCodec(), item -> item == Items.AIR ? DataResult.error(() -> "Item must not be minecraft:air") : DataResult.success(item)
    );
    public static final Codec<ItemStack> ADVANCEMENT_ICON_CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("item").forGetter(ItemStack::getItemHolder),
                ExtraCodecs.strictOptionalField(TagParser.AS_CODEC, "nbt").forGetter(itemStack -> Optional.ofNullable(itemStack.getTag()))
            )
            .apply(instance, (holder, optional) -> new ItemStack(holder, 1, optional))
    );
    public static final Codec<ItemStack> ITEM_WITH_COUNT_CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                ITEM_NON_AIR_CODEC.fieldOf("item").forGetter(ItemStack::getItem),
                ExtraCodecs.strictOptionalField(ExtraCodecs.POSITIVE_INT, "count", 1).forGetter(ItemStack::getCount)
            )
            .apply(instance, ItemStack::new)
    );
    public static final Codec<ItemStack> SINGLE_ITEM_CODEC = ITEM_NON_AIR_CODEC.xmap(ItemStack::new, ItemStack::getItem);
    public static final MapCodec<ItemStack> RESULT_CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                BuiltInRegistries.ITEM.byNameCodec().fieldOf("result").forGetter(ItemStack::getItem), Codec.INT.fieldOf("count").forGetter(ItemStack::getCount)
            )
            .apply(instance, ItemStack::new)
    );
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final ItemStack EMPTY = new ItemStack((Void)null);
    public static final DecimalFormat ATTRIBUTE_MODIFIER_FORMAT = Util.make(
        new DecimalFormat("#.##"), decimalFormat -> decimalFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT))
    );
    public static final String TAG_ENCH = "Enchantments";
    public static final String TAG_DISPLAY = "display";
    public static final String TAG_DISPLAY_NAME = "Name";
    public static final String TAG_LORE = "Lore";
    public static final String TAG_DAMAGE = "Damage";
    public static final String TAG_COLOR = "color";
    private static final String TAG_UNBREAKABLE = "Unbreakable";
    private static final String TAG_REPAIR_COST = "RepairCost";
    private static final String TAG_CAN_DESTROY_BLOCK_LIST = "CanDestroy";
    private static final String TAG_CAN_PLACE_ON_BLOCK_LIST = "CanPlaceOn";
    private static final String TAG_HIDE_FLAGS = "HideFlags";
    private static final Component DISABLED_ITEM_TOOLTIP = Component.translatable("item.disabled").withStyle(ChatFormatting.RED);
    private static final int DONT_HIDE_TOOLTIP = 0;
    private static final Style LORE_STYLE = Style.EMPTY.withColor(ChatFormatting.DARK_PURPLE).withItalic(true);
    private int count;
    private int popTime;
    @Deprecated
    @Nullable
    private final Item item;
    @Nullable
    private CompoundTag tag;
    /**
     * The entity the item is attached to, like an Item Frame.
     */
    @Nullable
    private Entity entityRepresentation;
    @Nullable
    private AdventureModeCheck adventureBreakCheck;
    @Nullable
    private AdventureModeCheck adventurePlaceCheck;

    public Optional<TooltipComponent> getTooltipImage() {
        return this.getItem().getTooltipImage(this);
    }

    public ItemStack(ItemLike item) {
        this(item, 1);
    }

    public ItemStack(Holder<Item> tag) {
        this(tag.value(), 1);
    }

    public ItemStack(Holder<Item> item, int count, Optional<CompoundTag> tag) {
        this(item, count);
        tag.ifPresent(this::setTag);
    }

    public ItemStack(Holder<Item> item, int count) {
        this(item.value(), count);
    }

    public ItemStack(ItemLike item, int count) {
        this.item = item.asItem();
        this.count = count;
        if (this.item.canBeDepleted()) {
            this.setDamageValue(this.getDamageValue());
        }
    }

    private ItemStack(@Nullable Void void_) {
        this.item = null;
    }

    private ItemStack(CompoundTag compoundTag) {
        this.item = BuiltInRegistries.ITEM.get(new ResourceLocation(compoundTag.getString("id")));
        this.count = compoundTag.getByte("Count");
        if (compoundTag.contains("tag", 10)) {
            this.tag = compoundTag.getCompound("tag").copy();
            this.getItem().verifyTagAfterLoad(this.tag);
        }

        if (this.getItem().canBeDepleted()) {
            this.setDamageValue(this.getDamageValue());
        }
    }

    public static ItemStack of(CompoundTag compoundTag) {
        try {
            return new ItemStack(compoundTag);
        } catch (RuntimeException runtimeException) {
            LOGGER.debug("Tried to load invalid item: {}", compoundTag, runtimeException);
            return EMPTY;
        }
    }

    public boolean isEmpty() {
        return this == EMPTY || this.item == Items.AIR || this.count <= 0;
    }

    public boolean isItemEnabled(FeatureFlagSet enabledFlags) {
        return this.isEmpty() || this.getItem().isEnabled(enabledFlags);
    }

    /**
     * Splits off a stack of the given amount of this stack and reduces this stack by the amount.
     */
    public ItemStack split(int amount) {
        int i = Math.min(amount, this.getCount());
        ItemStack itemStack = this.copyWithCount(i);
        this.shrink(i);
        return itemStack;
    }

    public ItemStack copyAndClear() {
        if (this.isEmpty()) {
            return EMPTY;
        }

        ItemStack itemStack = this.copy();
        this.setCount(0);
        return itemStack;
    }

    /**
     * Returns the object corresponding to the stack.
     */
    public Item getItem() {
        return this.isEmpty() ? Items.AIR : this.item;
    }

    public Holder<Item> getItemHolder() {
        return this.getItem().builtInRegistryHolder();
    }

    public boolean is(TagKey<Item> tag) {
        return this.getItem().builtInRegistryHolder().is(tag);
    }

    public boolean is(Item item) {
        return this.getItem() == item;
    }

    public boolean is(Predicate<Holder<Item>> item) {
        return item.test(this.getItem().builtInRegistryHolder());
    }

    public boolean is(Holder<Item> item) {
        return this.getItem().builtInRegistryHolder() == item;
    }

    public boolean is(HolderSet<Item> item) {
        return item.contains(this.getItemHolder());
    }

    public Stream<TagKey<Item>> getTags() {
        return this.getItem().builtInRegistryHolder().tags();
    }

    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        BlockPos blockPos = context.getClickedPos();
        BlockInWorld blockInWorld = new BlockInWorld(context.getLevel(), blockPos, false);
        if (player != null
            && !player.getAbilities().mayBuild
            && !this.hasAdventureModePlaceTagForBlock(context.getLevel().registryAccess().registryOrThrow(Registries.BLOCK), blockInWorld)) {
            return InteractionResult.PASS;
        }

        Item item = this.getItem();
        InteractionResult interactionResult = item.useOn(context);
        if (player != null && interactionResult.shouldAwardStats()) {
            player.awardStat(Stats.ITEM_USED.get(item));
        }

        return interactionResult;
    }

    public float getDestroySpeed(BlockState state) {
        return this.getItem().getDestroySpeed(this, state);
    }

    /**
     * Called when the {@code ItemStack} is equipped and right-clicked. Replaces the {@code ItemStack} with the return value.
     */
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        return this.getItem().use(level, player, usedHand);
    }

    /**
     * Called when the item in use count reach 0, e.g. item food eaten. Return the new ItemStack. Args : world, entity
     */
    public ItemStack finishUsingItem(Level level, LivingEntity livingEntity) {
        return this.getItem().finishUsingItem(this, level, livingEntity);
    }

    /**
     * Write the stack fields to a NBT object. Return the new NBT object.
     */
    public CompoundTag save(CompoundTag compoundTag) {
        ResourceLocation resourceLocation = BuiltInRegistries.ITEM.getKey(this.getItem());
        compoundTag.putString("id", resourceLocation == null ? "minecraft:air" : resourceLocation.toString());
        compoundTag.putByte("Count", (byte)this.count);
        if (this.tag != null) {
            compoundTag.put("tag", this.tag.copy());
        }

        return compoundTag;
    }

    /**
     * Returns maximum size of the stack.
     */
    public int getMaxStackSize() {
        return this.getItem().getMaxStackSize();
    }

    /**
     * Returns {@code true} if the {@code ItemStack} can hold 2 or more units of the item.
     */
    public boolean isStackable() {
        return this.getMaxStackSize() > 1 && (!this.isDamageableItem() || !this.isDamaged());
    }

    /**
     * Returns {@code true} if this {@code ItemStack} is damageable.
     */
    public boolean isDamageableItem() {
        if (!this.isEmpty() && this.getItem().getMaxDamage() > 0) {
            CompoundTag compoundTag = this.getTag();
            return compoundTag == null || !compoundTag.getBoolean("Unbreakable");
        } else {
            return false;
        }
    }

    /**
     * Returns {@code true} when a damageable item is damaged.
     */
    public boolean isDamaged() {
        return this.isDamageableItem() && this.getDamageValue() > 0;
    }

    public int getDamageValue() {
        return this.tag == null ? 0 : this.tag.getInt("Damage");
    }

    public void setDamageValue(int damage) {
        this.getOrCreateTag().putInt("Damage", Math.max(0, damage));
    }

    /**
     * Returns the max damage an item in the stack can take.
     */
    public int getMaxDamage() {
        return this.getItem().getMaxDamage();
    }

    /**
     * Attempts to damage the {@code ItemStack} with {@code amount} damage, If the {@code ItemStack} has the Unbreaking enchantment there is a chance for each point of damage to be negated. Returns {@code true} if it takes more damage than {@code getMaxDamage()}. Returns {@code false} otherwise or if the {@code ItemStack} can't be damaged or if all points of damage are negated.
     */
    public boolean hurt(int amount, RandomSource random, @Nullable ServerPlayer user) {
        if (!this.isDamageableItem()) {
            return false;
        }

        if (amount > 0) {
            int i = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.UNBREAKING, this);
            int j = 0;

            for (int k = 0; i > 0 && k < amount; k++) {
                if (DigDurabilityEnchantment.shouldIgnoreDurabilityDrop(this, i, random)) {
                    j++;
                }
            }

            amount -= j;
            if (amount <= 0) {
                return false;
            }
        }

        if (user != null && amount != 0) {
            CriteriaTriggers.ITEM_DURABILITY_CHANGED.trigger(user, this, this.getDamageValue() + amount);
        }

        int l = this.getDamageValue() + amount;
        this.setDamageValue(l);
        return l >= this.getMaxDamage();
    }

    public <T extends LivingEntity> void hurtAndBreak(int amount, T entity, Consumer<T> onBroken) {
        if (!entity.level().isClientSide && (!(entity instanceof Player) || !((Player)entity).getAbilities().instabuild)) {
            if (this.isDamageableItem()) {
                if (this.hurt(amount, entity.getRandom(), entity instanceof ServerPlayer ? (ServerPlayer)entity : null)) {
                    onBroken.accept(entity);
                    Item item = this.getItem();
                    this.shrink(1);
                    if (entity instanceof Player) {
                        ((Player)entity).awardStat(Stats.ITEM_BROKEN.get(item));
                    }

                    this.setDamageValue(0);
                }
            }
        }
    }

    public boolean isBarVisible() {
        return this.getItem().isBarVisible(this);
    }

    public int getBarWidth() {
        return this.getItem().getBarWidth(this);
    }

    public int getBarColor() {
        return this.getItem().getBarColor(this);
    }

    public boolean overrideStackedOnOther(Slot slot, ClickAction action, Player player) {
        return this.getItem().overrideStackedOnOther(this, slot, action, player);
    }

    public boolean overrideOtherStackedOnMe(ItemStack stack, Slot slot, ClickAction action, Player player, SlotAccess access) {
        return this.getItem().overrideOtherStackedOnMe(this, stack, slot, action, player, access);
    }

    /**
     * Calls the delegated method to the Item to damage the incoming Entity, and if necessary, triggers a stats increase.
     */
    public void hurtEnemy(LivingEntity entity, Player player) {
        Item item = this.getItem();
        if (item.hurtEnemy(this, entity, player)) {
            player.awardStat(Stats.ITEM_USED.get(item));
        }
    }

    /**
     * Called when a Block is destroyed using this ItemStack
     */
    public void mineBlock(Level level, BlockState state, BlockPos pos, Player player) {
        Item item = this.getItem();
        if (item.mineBlock(this, level, state, pos, player)) {
            player.awardStat(Stats.ITEM_USED.get(item));
        }
    }

    /**
     * Check whether the given Block can be harvested using this ItemStack.
     */
    public boolean isCorrectToolForDrops(BlockState state) {
        return this.getItem().isCorrectToolForDrops(state);
    }

    public InteractionResult interactLivingEntity(Player player, LivingEntity entity, InteractionHand usedHand) {
        return this.getItem().interactLivingEntity(this, player, entity, usedHand);
    }

    /**
     * Returns a new stack with the same properties.
     */
    public ItemStack copy() {
        if (this.isEmpty()) {
            return EMPTY;
        }

        ItemStack itemStack = new ItemStack(this.getItem(), this.count);
        itemStack.setPopTime(this.getPopTime());
        if (this.tag != null) {
            itemStack.tag = this.tag.copy();
        }

        return itemStack;
    }

    public ItemStack copyWithCount(int count) {
        if (this.isEmpty()) {
            return EMPTY;
        }

        ItemStack itemStack = this.copy();
        itemStack.setCount(count);
        return itemStack;
    }

    /**
     * Compares both {@code ItemStacks}, returns {@code true} if both {@code ItemStacks} are equal.
     */
    public static boolean matches(ItemStack stack, ItemStack other) {
        if (stack == other) {
            return true;
        } else {
            return stack.getCount() != other.getCount() ? false : isSameItemSameTags(stack, other);
        }
    }

    public static boolean isSameItem(ItemStack stack, ItemStack other) {
        return stack.is(other.getItem());
    }

    public static boolean isSameItemSameTags(ItemStack stack, ItemStack other) {
        if (!stack.is(other.getItem())) {
            return false;
        } else {
            return stack.isEmpty() && other.isEmpty() ? true : Objects.equals(stack.tag, other.tag);
        }
    }

    public String getDescriptionId() {
        return this.getItem().getDescriptionId(this);
    }

    @Override
    public String toString() {
        return this.getCount() + " " + this.getItem();
    }

    /**
     * Called each tick as long the {@code ItemStack} in in player's inventory. Used to progress the pickup animation and update maps.
     */
    public void inventoryTick(Level level, Entity entity, int inventorySlot, boolean isCurrentItem) {
        if (this.popTime > 0) {
            this.popTime--;
        }

        if (this.getItem() != null) {
            this.getItem().inventoryTick(this, level, entity, inventorySlot, isCurrentItem);
        }
    }

    public void onCraftedBy(Level level, Player player, int amount) {
        player.awardStat(Stats.ITEM_CRAFTED.get(this.getItem()), amount);
        this.getItem().onCraftedBy(this, level, player);
    }

    public void onCraftedBySystem(Level level) {
        this.getItem().onCraftedPostProcess(this, level);
    }

    public int getUseDuration() {
        return this.getItem().getUseDuration(this);
    }

    public UseAnim getUseAnimation() {
        return this.getItem().getUseAnimation(this);
    }

    /**
     * Called when the player releases the use item button.
     */
    public void releaseUsing(Level level, LivingEntity livingEntity, int timeLeft) {
        this.getItem().releaseUsing(this, level, livingEntity, timeLeft);
    }

    public boolean useOnRelease() {
        return this.getItem().useOnRelease(this);
    }

    /**
     * Returns {@code true} if the ItemStack has an NBTTagCompound. Currently used to store enchantments.
     */
    public boolean hasTag() {
        return !this.isEmpty() && this.tag != null && !this.tag.isEmpty();
    }

    @Nullable
    public CompoundTag getTag() {
        return this.tag;
    }

    public CompoundTag getOrCreateTag() {
        if (this.tag == null) {
            this.setTag(new CompoundTag());
        }

        return this.tag;
    }

    public CompoundTag getOrCreateTagElement(String key) {
        if (this.tag != null && this.tag.contains(key, 10)) {
            return this.tag.getCompound(key);
        }

        CompoundTag compoundTag = new CompoundTag();
        this.addTagElement(key, compoundTag);
        return compoundTag;
    }

    /**
     * Get an NBTTagCompound from this stack's NBT data.
     */
    @Nullable
    public CompoundTag getTagElement(String key) {
        return this.tag != null && this.tag.contains(key, 10) ? this.tag.getCompound(key) : null;
    }

    public void removeTagKey(String key) {
        if (this.tag != null && this.tag.contains(key)) {
            this.tag.remove(key);
            if (this.tag.isEmpty()) {
                this.tag = null;
            }
        }
    }

    public ListTag getEnchantmentTags() {
        return this.tag != null ? this.tag.getList("Enchantments", 10) : new ListTag();
    }

    /**
     * Assigns a NBTTagCompound to the ItemStack, minecraft validates that only non-stackable items can have it.
     */
    public void setTag(@Nullable CompoundTag compoundTag) {
        this.tag = compoundTag;
        if (this.getItem().canBeDepleted()) {
            this.setDamageValue(this.getDamageValue());
        }

        if (compoundTag != null) {
            this.getItem().verifyTagAfterLoad(compoundTag);
        }
    }

    public Component getHoverName() {
        CompoundTag compoundTag = this.getTagElement("display");
        if (compoundTag != null && compoundTag.contains("Name", 8)) {
            try {
                Component component = Component.Serializer.fromJson(compoundTag.getString("Name"));
                if (component != null) {
                    return component;
                }

                compoundTag.remove("Name");
            } catch (Exception exception) {
                compoundTag.remove("Name");
            }
        }

        return this.getItem().getName(this);
    }

    public ItemStack setHoverName(@Nullable Component nameComponent) {
        CompoundTag compoundTag = this.getOrCreateTagElement("display");
        if (nameComponent != null) {
            compoundTag.putString("Name", Component.Serializer.toJson(nameComponent));
        } else {
            compoundTag.remove("Name");
        }

        return this;
    }

    /**
     * Clear any custom name set for this ItemStack
     */
    public void resetHoverName() {
        CompoundTag compoundTag = this.getTagElement("display");
        if (compoundTag != null) {
            compoundTag.remove("Name");
            if (compoundTag.isEmpty()) {
                this.removeTagKey("display");
            }
        }

        if (this.tag != null && this.tag.isEmpty()) {
            this.tag = null;
        }
    }

    /**
     * Returns {@code true} if the itemstack has a display name
     */
    public boolean hasCustomHoverName() {
        CompoundTag compoundTag = this.getTagElement("display");
        return compoundTag != null && compoundTag.contains("Name", 8);
    }

    /**
     * Return a list of strings containing information about the item
     */
    public List<Component> getTooltipLines(@Nullable Player player, TooltipFlag isAdvanced) {
        List<Component> list = Lists.newArrayList();
        MutableComponent mutableComponent = Component.empty().append(this.getHoverName()).withStyle(this.getRarity().color);
        if (this.hasCustomHoverName()) {
            mutableComponent.withStyle(ChatFormatting.ITALIC);
        }

        list.add(mutableComponent);
        if (!isAdvanced.isAdvanced() && !this.hasCustomHoverName() && this.is(Items.FILLED_MAP)) {
            Integer integer = MapItem.getMapId(this);
            if (integer != null) {
                list.add(MapItem.getTooltipForId(this));
            }
        }

        int i = this.getHideFlags();
        if (shouldShowInTooltip(i, ItemStack.TooltipPart.ADDITIONAL)) {
            this.getItem().appendHoverText(this, player == null ? null : player.level(), list, isAdvanced);
        }

        if (this.hasTag()) {
            if (shouldShowInTooltip(i, ItemStack.TooltipPart.UPGRADES) && player != null) {
                ArmorTrim.appendUpgradeHoverText(this, player.level().registryAccess(), list);
            }

            if (shouldShowInTooltip(i, ItemStack.TooltipPart.ENCHANTMENTS)) {
                appendEnchantmentNames(list, this.getEnchantmentTags());
            }

            if (this.tag.contains("display", 10)) {
                CompoundTag compoundTag = this.tag.getCompound("display");
                if (shouldShowInTooltip(i, ItemStack.TooltipPart.DYE) && compoundTag.contains("color", 99)) {
                    if (isAdvanced.isAdvanced()) {
                        list.add(
                            Component.translatable("item.color", String.format(Locale.ROOT, "#%06X", compoundTag.getInt("color")))
                                .withStyle(ChatFormatting.GRAY)
                        );
                    } else {
                        list.add(Component.translatable("item.dyed").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
                    }
                }

                if (compoundTag.getTagType("Lore") == 9) {
                    ListTag listTag = compoundTag.getList("Lore", 8);

                    for (int j = 0; j < listTag.size(); j++) {
                        String string = listTag.getString(j);

                        try {
                            MutableComponent mutableComponent2 = Component.Serializer.fromJson(string);
                            if (mutableComponent2 != null) {
                                list.add(ComponentUtils.mergeStyles(mutableComponent2, LORE_STYLE));
                            }
                        } catch (Exception exception) {
                            compoundTag.remove("Lore");
                        }
                    }
                }
            }
        }

        if (shouldShowInTooltip(i, ItemStack.TooltipPart.MODIFIERS)) {
            for (EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
                Multimap<Attribute, AttributeModifier> multimap = this.getAttributeModifiers(equipmentSlot);
                if (!multimap.isEmpty()) {
                    list.add(CommonComponents.EMPTY);
                    list.add(Component.translatable("item.modifiers." + equipmentSlot.getName()).withStyle(ChatFormatting.GRAY));

                    for (Entry<Attribute, AttributeModifier> entry : multimap.entries()) {
                        AttributeModifier attributeModifier = entry.getValue();
                        double d = attributeModifier.getAmount();
                        boolean bl = false;
                        if (player != null) {
                            if (attributeModifier.getId() == Item.BASE_ATTACK_DAMAGE_UUID) {
                                d += player.getAttributeBaseValue(Attributes.ATTACK_DAMAGE);
                                d += EnchantmentHelper.getDamageBonus(this, MobType.UNDEFINED);
                                bl = true;
                            } else if (attributeModifier.getId() == Item.BASE_ATTACK_SPEED_UUID) {
                                d += player.getAttributeBaseValue(Attributes.ATTACK_SPEED);
                                bl = true;
                            }
                        }

                        double e;
                        if (attributeModifier.getOperation() == AttributeModifier.Operation.MULTIPLY_BASE
                            || attributeModifier.getOperation() == AttributeModifier.Operation.MULTIPLY_TOTAL) {
                            e = d * 100.0;
                        } else if (entry.getKey().equals(Attributes.KNOCKBACK_RESISTANCE)) {
                            e = d * 10.0;
                        } else {
                            e = d;
                        }

                        if (bl) {
                            list.add(
                                CommonComponents.space()
                                    .append(
                                        Component.translatable(
                                            "attribute.modifier.equals." + attributeModifier.getOperation().toValue(),
                                            ATTRIBUTE_MODIFIER_FORMAT.format(e),
                                            Component.translatable(entry.getKey().getDescriptionId())
                                        )
                                    )
                                    .withStyle(ChatFormatting.DARK_GREEN)
                            );
                        } else if (d > 0.0) {
                            list.add(
                                Component.translatable(
                                        "attribute.modifier.plus." + attributeModifier.getOperation().toValue(),
                                        ATTRIBUTE_MODIFIER_FORMAT.format(e),
                                        Component.translatable(entry.getKey().getDescriptionId())
                                    )
                                    .withStyle(ChatFormatting.BLUE)
                            );
                        } else if (d < 0.0) {
                            e *= -1.0;
                            list.add(
                                Component.translatable(
                                        "attribute.modifier.take." + attributeModifier.getOperation().toValue(),
                                        ATTRIBUTE_MODIFIER_FORMAT.format(e),
                                        Component.translatable(entry.getKey().getDescriptionId())
                                    )
                                    .withStyle(ChatFormatting.RED)
                            );
                        }
                    }
                }
            }
        }

        if (this.hasTag()) {
            if (shouldShowInTooltip(i, ItemStack.TooltipPart.UNBREAKABLE) && this.tag.getBoolean("Unbreakable")) {
                list.add(Component.translatable("item.unbreakable").withStyle(ChatFormatting.BLUE));
            }

            if (shouldShowInTooltip(i, ItemStack.TooltipPart.CAN_DESTROY) && this.tag.contains("CanDestroy", 9)) {
                ListTag listTag2 = this.tag.getList("CanDestroy", 8);
                if (!listTag2.isEmpty()) {
                    list.add(CommonComponents.EMPTY);
                    list.add(Component.translatable("item.canBreak").withStyle(ChatFormatting.GRAY));

                    for (int k = 0; k < listTag2.size(); k++) {
                        list.addAll(expandBlockState(listTag2.getString(k)));
                    }
                }
            }

            if (shouldShowInTooltip(i, ItemStack.TooltipPart.CAN_PLACE) && this.tag.contains("CanPlaceOn", 9)) {
                ListTag listTag3 = this.tag.getList("CanPlaceOn", 8);
                if (!listTag3.isEmpty()) {
                    list.add(CommonComponents.EMPTY);
                    list.add(Component.translatable("item.canPlace").withStyle(ChatFormatting.GRAY));

                    for (int l = 0; l < listTag3.size(); l++) {
                        list.addAll(expandBlockState(listTag3.getString(l)));
                    }
                }
            }
        }

        if (isAdvanced.isAdvanced()) {
            if (this.isDamaged()) {
                list.add(Component.translatable("item.durability", this.getMaxDamage() - this.getDamageValue(), this.getMaxDamage()));
            }

            list.add(Component.literal(BuiltInRegistries.ITEM.getKey(this.getItem()).toString()).withStyle(ChatFormatting.DARK_GRAY));
            if (this.hasTag()) {
                list.add(Component.translatable("item.nbt_tags", this.tag.getAllKeys().size()).withStyle(ChatFormatting.DARK_GRAY));
            }
        }

        if (player != null && !this.getItem().isEnabled(player.level().enabledFeatures())) {
            list.add(DISABLED_ITEM_TOOLTIP);
        }

        return list;
    }

    private static boolean shouldShowInTooltip(int hideFlags, ItemStack.TooltipPart part) {
        return (hideFlags & part.getMask()) == 0;
    }

    private int getHideFlags() {
        return this.hasTag() && this.tag.contains("HideFlags", 99) ? this.tag.getInt("HideFlags") : 0;
    }

    public void hideTooltipPart(ItemStack.TooltipPart part) {
        CompoundTag compoundTag = this.getOrCreateTag();
        compoundTag.putInt("HideFlags", compoundTag.getInt("HideFlags") | part.getMask());
    }

    public static void appendEnchantmentNames(List<Component> tooltipComponents, ListTag storedEnchantments) {
        for (int i = 0; i < storedEnchantments.size(); i++) {
            CompoundTag compoundTag = storedEnchantments.getCompound(i);
            BuiltInRegistries.ENCHANTMENT
                .getOptional(EnchantmentHelper.getEnchantmentId(compoundTag))
                .ifPresent(enchantment -> tooltipComponents.add(enchantment.getFullname(EnchantmentHelper.getEnchantmentLevel(compoundTag))));
        }
    }

    private static Collection<Component> expandBlockState(String stateString) {
        try {
            return BlockStateParser.parseForTesting(BuiltInRegistries.BLOCK.asLookup(), stateString, true)
                .map(
                    blockResult -> Lists.newArrayList(blockResult.blockState().getBlock().getName().withStyle(ChatFormatting.DARK_GRAY)),
                    tagResult -> tagResult.tag()
                        .stream()
                        .map(holder -> holder.value().getName().withStyle(ChatFormatting.DARK_GRAY))
                        .collect(Collectors.toList())
                );
        } catch (CommandSyntaxException var2) {
            return Lists.newArrayList(Component.literal("missingno").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    public boolean hasFoil() {
        return this.getItem().isFoil(this);
    }

    public Rarity getRarity() {
        return this.getItem().getRarity(this);
    }

    /**
     * True if it is a tool and has no enchantments to begin with
     */
    public boolean isEnchantable() {
        return !this.getItem().isEnchantable(this) ? false : !this.isEnchanted();
    }

    /**
     * Adds an enchantment with a desired level on the ItemStack.
     */
    public void enchant(Enchantment enchantment, int level) {
        this.getOrCreateTag();
        if (!this.tag.contains("Enchantments", 9)) {
            this.tag.put("Enchantments", new ListTag());
        }

        ListTag listTag = this.tag.getList("Enchantments", 10);
        listTag.add(EnchantmentHelper.storeEnchantment(EnchantmentHelper.getEnchantmentId(enchantment), (byte)level));
    }

    /**
     * True if the item has enchantment data
     */
    public boolean isEnchanted() {
        return this.tag != null && this.tag.contains("Enchantments", 9) ? !this.tag.getList("Enchantments", 10).isEmpty() : false;
    }

    public void addTagElement(String key, Tag tag) {
        this.getOrCreateTag().put(key, tag);
    }

    /**
     * Return whether this stack is on an item frame.
     */
    public boolean isFramed() {
        return this.entityRepresentation instanceof ItemFrame;
    }

    public void setEntityRepresentation(@Nullable Entity entity) {
        this.entityRepresentation = entity;
    }

    /**
     * Return the item frame this stack is on. Returns null if not on an item frame.
     */
    @Nullable
    public ItemFrame getFrame() {
        return this.entityRepresentation instanceof ItemFrame ? (ItemFrame)this.getEntityRepresentation() : null;
    }

    /**
     * For example, it'll return an {@code ItemFrameEntity} if it is in an itemframe.
     */
    @Nullable
    public Entity getEntityRepresentation() {
        return !this.isEmpty() ? this.entityRepresentation : null;
    }

    /**
     * Get this stack's repair cost, or 0 if no repair cost is defined.
     */
    public int getBaseRepairCost() {
        return this.hasTag() && this.tag.contains("RepairCost", 3) ? this.tag.getInt("RepairCost") : 0;
    }

    /**
     * Set this stack's repair cost.
     */
    public void setRepairCost(int cost) {
        if (cost > 0) {
            this.getOrCreateTag().putInt("RepairCost", cost);
        } else {
            this.removeTagKey("RepairCost");
        }
    }

    /**
     * Gets the attribute modifiers for this ItemStack.
     * Will check for an NBT tag list containing modifiers for the stack.
     */
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot) {
        Multimap<Attribute, AttributeModifier> multimap;
        if (this.hasTag() && this.tag.contains("AttributeModifiers", 9)) {
            multimap = HashMultimap.create();
            ListTag listTag = this.tag.getList("AttributeModifiers", 10);

            for (int i = 0; i < listTag.size(); i++) {
                CompoundTag compoundTag = listTag.getCompound(i);
                if (!compoundTag.contains("Slot", 8) || compoundTag.getString("Slot").equals(slot.getName())) {
                    Optional<Attribute> optional = BuiltInRegistries.ATTRIBUTE.getOptional(ResourceLocation.tryParse(compoundTag.getString("AttributeName")));
                    if (!optional.isEmpty()) {
                        AttributeModifier attributeModifier = AttributeModifier.load(compoundTag);
                        if (attributeModifier != null
                            && attributeModifier.getId().getLeastSignificantBits() != 0L
                            && attributeModifier.getId().getMostSignificantBits() != 0L) {
                            multimap.put(optional.get(), attributeModifier);
                        }
                    }
                }
            }
        } else {
            multimap = this.getItem().getDefaultAttributeModifiers(slot);
        }

        return multimap;
    }

    public void addAttributeModifier(Attribute attribute, AttributeModifier modifier, @Nullable EquipmentSlot slot) {
        this.getOrCreateTag();
        if (!this.tag.contains("AttributeModifiers", 9)) {
            this.tag.put("AttributeModifiers", new ListTag());
        }

        ListTag listTag = this.tag.getList("AttributeModifiers", 10);
        CompoundTag compoundTag = modifier.save();
        compoundTag.putString("AttributeName", BuiltInRegistries.ATTRIBUTE.getKey(attribute).toString());
        if (slot != null) {
            compoundTag.putString("Slot", slot.getName());
        }

        listTag.add(compoundTag);
    }

    /**
     * Get a ChatComponent for this Item's display name that shows this Item on hover
     */
    public Component getDisplayName() {
        MutableComponent mutableComponent = Component.empty().append(this.getHoverName());
        if (this.hasCustomHoverName()) {
            mutableComponent.withStyle(ChatFormatting.ITALIC);
        }

        MutableComponent mutableComponent2 = ComponentUtils.wrapInSquareBrackets(mutableComponent);
        if (!this.isEmpty()) {
            mutableComponent2.withStyle(this.getRarity().color)
                .withStyle(style -> style.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ITEM, new HoverEvent.ItemStackInfo(this))));
        }

        return mutableComponent2;
    }

    public boolean hasAdventureModePlaceTagForBlock(Registry<Block> blockRegistry, BlockInWorld block) {
        if (this.adventurePlaceCheck == null) {
            this.adventurePlaceCheck = new AdventureModeCheck("CanPlaceOn");
        }

        return this.adventurePlaceCheck.test(this, blockRegistry, block);
    }

    public boolean hasAdventureModeBreakTagForBlock(Registry<Block> blockRegistry, BlockInWorld block) {
        if (this.adventureBreakCheck == null) {
            this.adventureBreakCheck = new AdventureModeCheck("CanDestroy");
        }

        return this.adventureBreakCheck.test(this, blockRegistry, block);
    }

    public int getPopTime() {
        return this.popTime;
    }

    public void setPopTime(int popTime) {
        this.popTime = popTime;
    }

    public int getCount() {
        return this.isEmpty() ? 0 : this.count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public void grow(int increment) {
        this.setCount(this.getCount() + increment);
    }

    public void shrink(int decrement) {
        this.grow(-decrement);
    }

    /**
     * Called as the stack is being used by an entity.
     */
    public void onUseTick(Level level, LivingEntity livingEntity, int count) {
        this.getItem().onUseTick(level, livingEntity, this, count);
    }

    public void onDestroyed(ItemEntity itemEntity) {
        this.getItem().onDestroyed(itemEntity);
    }

    public boolean isEdible() {
        return this.getItem().isEdible();
    }

    public SoundEvent getDrinkingSound() {
        return this.getItem().getDrinkingSound();
    }

    public SoundEvent getEatingSound() {
        return this.getItem().getEatingSound();
    }

    public enum TooltipPart {
        ENCHANTMENTS,
        MODIFIERS,
        UNBREAKABLE,
        CAN_DESTROY,
        CAN_PLACE,
        ADDITIONAL,
        DYE,
        UPGRADES;

        private final int mask = 1 << this.ordinal();

        public int getMask() {
            return this.mask;
        }
    }
}

