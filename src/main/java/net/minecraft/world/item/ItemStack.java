package net.minecraft.world.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import com.google.gson.JsonParseException;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.Tag;
import net.minecraft.tags.TagContainer;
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
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class ItemStack {
    public static final Codec<ItemStack> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                Registry.ITEM.fieldOf("id").forGetter(itemStack -> itemStack.item),
                Codec.INT.fieldOf("Count").forGetter(itemStack -> itemStack.count),
                CompoundTag.CODEC.optionalFieldOf("tag").forGetter(itemStack -> Optional.ofNullable(itemStack.tag))
            )
            .apply(instance, ItemStack::new)
    );
    private static final Logger LOGGER = LogManager.getLogger();
    public static final ItemStack EMPTY = new ItemStack((Item)null);
    public static final DecimalFormat ATTRIBUTE_MODIFIER_FORMAT = Util.make(
        new DecimalFormat("#.##"), decimalFormat -> decimalFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT))
    );
    public static final String TAG_ENCH = "Enchantments";
    public static final String TAG_ENCH_ID = "id";
    public static final String TAG_ENCH_LEVEL = "lvl";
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
    private static final int DONT_HIDE_TOOLTIP = 0;
    private static final Style LORE_STYLE = Style.EMPTY.withColor(ChatFormatting.DARK_PURPLE).withItalic(true);
    private int count;
    private int popTime;
    @Deprecated
    private final Item item;
    private CompoundTag tag;
    private boolean emptyCacheFlag;
    /**
     * The entity the item is attached to, like an Item Frame.
     */
    private Entity entityRepresentation;
    private BlockInWorld cachedBreakBlock;
    private boolean cachedBreakBlockResult;
    private BlockInWorld cachedPlaceBlock;
    private boolean cachedPlaceBlockResult;

    public Optional<TooltipComponent> getTooltipImage() {
        return this.getItem().getTooltipImage(this);
    }

    public ItemStack(ItemLike itemLike) {
        this(itemLike, 1);
    }

    private ItemStack(ItemLike itemLike, int i, Optional<CompoundTag> optional) {
        this(itemLike, i);
        optional.ifPresent(this::setTag);
    }

    public ItemStack(ItemLike itemLike, int i) {
        this.item = itemLike == null ? null : itemLike.asItem();
        this.count = i;
        if (this.item != null && this.item.canBeDepleted()) {
            this.setDamageValue(this.getDamageValue());
        }

        this.updateEmptyCacheFlag();
    }

    private void updateEmptyCacheFlag() {
        this.emptyCacheFlag = false;
        this.emptyCacheFlag = this.isEmpty();
    }

    private ItemStack(CompoundTag compoundTag) {
        this.item = Registry.ITEM.get(new ResourceLocation(compoundTag.getString("id")));
        this.count = compoundTag.getByte("Count");
        if (compoundTag.contains("tag", 10)) {
            this.tag = compoundTag.getCompound("tag");
            this.getItem().verifyTagAfterLoad(this.tag);
        }

        if (this.getItem().canBeDepleted()) {
            this.setDamageValue(this.getDamageValue());
        }

        this.updateEmptyCacheFlag();
    }

    public static ItemStack of(CompoundTag compound) {
        try {
            return new ItemStack(compound);
        } catch (RuntimeException runtimeException) {
            LOGGER.debug("Tried to load invalid item: {}", compound, runtimeException);
            return EMPTY;
        }
    }

    public boolean isEmpty() {
        if (this == EMPTY) {
            return true;
        } else {
            return this.getItem() == null || this.is(Items.AIR) ? true : this.count <= 0;
        }
    }

    /**
     * Splits off a stack of the given amount of this stack and reduces this stack by the amount.
     */
    public ItemStack split(int amount) {
        int i = Math.min(amount, this.count);
        ItemStack itemStack = this.copy();
        itemStack.setCount(i);
        this.shrink(i);
        return itemStack;
    }

    /**
     * Returns the object corresponding to the stack.
     */
    public Item getItem() {
        return this.emptyCacheFlag ? Items.AIR : this.item;
    }

    public boolean is(Tag<Item> tag) {
        return tag.contains(this.getItem());
    }

    public boolean is(Item item) {
        return this.getItem() == item;
    }

    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        BlockPos blockPos = context.getClickedPos();
        BlockInWorld blockInWorld = new BlockInWorld(context.getLevel(), blockPos, false);
        if (player != null && !player.getAbilities().mayBuild && !this.hasAdventureModePlaceTagForBlock(context.getLevel().getTagManager(), blockInWorld)) {
            return InteractionResult.PASS;
        }

        Item item = this.getItem();
        InteractionResult interactionResult = item.useOn(context);
        if (player != null && interactionResult.shouldAwardStats()) {
            player.awardStat(Stats.ITEM_USED.get(item));
        }

        return interactionResult;
    }

    public float getDestroySpeed(BlockState block) {
        return this.getItem().getDestroySpeed(this, block);
    }

    /**
     * Called whenr the item stack is equipped and right clicked. Replaces the item stack with the return value.
     */
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return this.getItem().use(level, player, hand);
    }

    /**
     * Called when the item in use count reach 0, e.g. item food eaten. Return the new ItemStack. Args : world, entity
     */
    public ItemStack finishUsingItem(Level level, LivingEntity entityLiving) {
        return this.getItem().finishUsingItem(this, level, entityLiving);
    }

    /**
     * Write the stack fields to a NBT object. Return the new NBT object.
     */
    public CompoundTag save(CompoundTag nbt) {
        ResourceLocation resourceLocation = Registry.ITEM.getKey(this.getItem());
        nbt.putString("id", resourceLocation == null ? "minecraft:air" : resourceLocation.toString());
        nbt.putByte("Count", (byte)this.count);
        if (this.tag != null) {
            nbt.put("tag", this.tag.copy());
        }

        return nbt;
    }

    /**
     * Returns maximum size of the stack.
     */
    public int getMaxStackSize() {
        return this.getItem().getMaxStackSize();
    }

    /**
     * Returns true if the ItemStack can hold 2 or more units of the item.
     */
    public boolean isStackable() {
        return this.getMaxStackSize() > 1 && (!this.isDamageableItem() || !this.isDamaged());
    }

    /**
     * true if this itemStack is damageable
     */
    public boolean isDamageableItem() {
        if (!this.emptyCacheFlag && this.getItem().getMaxDamage() > 0) {
            CompoundTag compoundTag = this.getTag();
            return compoundTag == null || !compoundTag.getBoolean("Unbreakable");
        } else {
            return false;
        }
    }

    /**
     * returns true when a damageable item is damaged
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
     * Attempts to damage the ItemStack with par1 amount of damage, If the ItemStack has the Unbreaking enchantment there is a chance for each point of damage to be negated. Returns true if it takes more damage than getMaxDamage(). Returns false otherwise or if the ItemStack can't be damaged or if all points of damage are negated.
     */
    public boolean hurt(int amount, Random rand, @Nullable ServerPlayer damager) {
        if (!this.isDamageableItem()) {
            return false;
        }

        if (amount > 0) {
            int i = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.UNBREAKING, this);
            int j = 0;

            for (int k = 0; i > 0 && k < amount; k++) {
                if (DigDurabilityEnchantment.shouldIgnoreDurabilityDrop(this, i, rand)) {
                    j++;
                }
            }

            amount -= j;
            if (amount <= 0) {
                return false;
            }
        }

        if (damager != null && amount != 0) {
            CriteriaTriggers.ITEM_DURABILITY_CHANGED.trigger(damager, this, this.getDamageValue() + amount);
        }

        int l = this.getDamageValue() + amount;
        this.setDamageValue(l);
        return l >= this.getMaxDamage();
    }

    public <T extends LivingEntity> void hurtAndBreak(int amount, T entity, Consumer<T> onBroken) {
        if (!entity.level.isClientSide && (!(entity instanceof Player) || !((Player)entity).getAbilities().instabuild)) {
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
        return this.item.isBarVisible(this);
    }

    public int getBarWidth() {
        return this.item.getBarWidth(this);
    }

    public int getBarColor() {
        return this.item.getBarColor(this);
    }

    public boolean overrideStackedOnOther(Slot slot, ClickAction clickAction, Player player) {
        return this.getItem().overrideStackedOnOther(this, slot, clickAction, player);
    }

    public boolean overrideOtherStackedOnMe(ItemStack itemStack, Slot slot, ClickAction clickAction, Player player, SlotAccess slotAccess) {
        return this.getItem().overrideOtherStackedOnMe(this, itemStack, slot, clickAction, player, slotAccess);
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
    public void mineBlock(Level level, BlockState block, BlockPos pos, Player player) {
        Item item = this.getItem();
        if (item.mineBlock(this, level, block, pos, player)) {
            player.awardStat(Stats.ITEM_USED.get(item));
        }
    }

    /**
     * Check whether the given Block can be harvested using this ItemStack.
     */
    public boolean isCorrectToolForDrops(BlockState block) {
        return this.getItem().isCorrectToolForDrops(block);
    }

    public InteractionResult interactLivingEntity(Player player, LivingEntity entity, InteractionHand hand) {
        return this.getItem().interactLivingEntity(this, player, entity, hand);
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

    public static boolean tagMatches(ItemStack stackA, ItemStack stackB) {
        if (stackA.isEmpty() && stackB.isEmpty()) {
            return true;
        } else if (stackA.isEmpty() || stackB.isEmpty()) {
            return false;
        } else {
            return stackA.tag == null && stackB.tag != null ? false : stackA.tag == null || stackA.tag.equals(stackB.tag);
        }
    }

    /**
     * compares ItemStack argument1 with ItemStack argument2 returns true if both ItemStacks are equal
     */
    public static boolean matches(ItemStack stackA, ItemStack stackB) {
        if (stackA.isEmpty() && stackB.isEmpty()) {
            return true;
        } else {
            return !stackA.isEmpty() && !stackB.isEmpty() ? stackA.matches(stackB) : false;
        }
    }

    /**
     * compares ItemStack argument to the instance ItemStack returns true if both ItemStacks are equal
     */
    private boolean matches(ItemStack other) {
        if (this.count != other.count) {
            return false;
        } else if (!this.is(other.getItem())) {
            return false;
        } else {
            return this.tag == null && other.tag != null ? false : this.tag == null || this.tag.equals(other.tag);
        }
    }

    /**
     * Compares Item and damage value of the two stacks
     */
    public static boolean isSame(ItemStack stackA, ItemStack stackB) {
        if (stackA == stackB) {
            return true;
        } else {
            return !stackA.isEmpty() && !stackB.isEmpty() ? stackA.sameItem(stackB) : false;
        }
    }

    public static boolean isSameIgnoreDurability(ItemStack stackA, ItemStack stackB) {
        if (stackA == stackB) {
            return true;
        } else {
            return !stackA.isEmpty() && !stackB.isEmpty() ? stackA.sameItemStackIgnoreDurability(stackB) : false;
        }
    }

    /**
     * compares ItemStack argument to the instance ItemStack returns true if the Items contained in both ItemStacks are equal
     */
    public boolean sameItem(ItemStack other) {
        return !other.isEmpty() && this.is(other.getItem());
    }

    public boolean sameItemStackIgnoreDurability(ItemStack stack) {
        return !this.isDamageableItem() ? this.sameItem(stack) : !stack.isEmpty() && this.is(stack.getItem());
    }

    public static boolean isSameItemSameTags(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack.is(itemStack2.getItem()) && tagMatches(itemStack, itemStack2);
    }

    public String getDescriptionId() {
        return this.getItem().getDescriptionId(this);
    }

    @Override
    public String toString() {
        return this.count + " " + this.getItem();
    }

    /**
     * Called each tick as long the ItemStack in on player inventory. Used to progress the pickup animation and update maps.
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

    public int getUseDuration() {
        return this.getItem().getUseDuration(this);
    }

    public UseAnim getUseAnimation() {
        return this.getItem().getUseAnimation(this);
    }

    /**
     * Called when the player releases the use item button.
     */
    public void releaseUsing(Level level, LivingEntity entityLiving, int timeLeft) {
        this.getItem().releaseUsing(this, level, entityLiving, timeLeft);
    }

    public boolean useOnRelease() {
        return this.getItem().useOnRelease(this);
    }

    /**
     * Returns true if the ItemStack has an NBTTagCompound. Currently used to store enchantments.
     */
    public boolean hasTag() {
        return !this.emptyCacheFlag && this.tag != null && !this.tag.isEmpty();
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

    public void removeTagKey(String string) {
        if (this.tag != null && this.tag.contains(string)) {
            this.tag.remove(string);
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
    public void setTag(@Nullable CompoundTag nbt) {
        this.tag = nbt;
        if (this.getItem().canBeDepleted()) {
            this.setDamageValue(this.getDamageValue());
        }

        if (nbt != null) {
            this.getItem().verifyTagAfterLoad(nbt);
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
            } catch (JsonParseException jsonParseException) {
                compoundTag.remove("Name");
            }
        }

        return this.getItem().getName(this);
    }

    public ItemStack setHoverName(@Nullable Component name) {
        CompoundTag compoundTag = this.getOrCreateTagElement("display");
        if (name != null) {
            compoundTag.putString("Name", Component.Serializer.toJson(name));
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
     * Returns true if the itemstack has a display name
     */
    public boolean hasCustomHoverName() {
        CompoundTag compoundTag = this.getTagElement("display");
        return compoundTag != null && compoundTag.contains("Name", 8);
    }

    /**
     * Return a list of strings containing information about the item
     */
    public List<Component> getTooltipLines(@Nullable Player player, TooltipFlag advanced) {
        List<Component> list = Lists.newArrayList();
        MutableComponent mutableComponent = new TextComponent("").append(this.getHoverName()).withStyle(this.getRarity().color);
        if (this.hasCustomHoverName()) {
            mutableComponent.withStyle(ChatFormatting.ITALIC);
        }

        list.add(mutableComponent);
        if (!advanced.isAdvanced() && !this.hasCustomHoverName() && this.is(Items.FILLED_MAP)) {
            Integer integer = MapItem.getMapId(this);
            if (integer != null) {
                list.add(new TextComponent("#" + integer).withStyle(ChatFormatting.GRAY));
            }
        }

        int i = this.getHideFlags();
        if (shouldShowInTooltip(i, ItemStack.TooltipPart.ADDITIONAL)) {
            this.getItem().appendHoverText(this, player == null ? null : player.level, list, advanced);
        }

        if (this.hasTag()) {
            if (shouldShowInTooltip(i, ItemStack.TooltipPart.ENCHANTMENTS)) {
                appendEnchantmentNames(list, this.getEnchantmentTags());
            }

            if (this.tag.contains("display", 10)) {
                CompoundTag compoundTag = this.tag.getCompound("display");
                if (shouldShowInTooltip(i, ItemStack.TooltipPart.DYE) && compoundTag.contains("color", 99)) {
                    if (advanced.isAdvanced()) {
                        list.add(new TranslatableComponent("item.color", String.format("#%06X", compoundTag.getInt("color"))).withStyle(ChatFormatting.GRAY));
                    } else {
                        list.add(new TranslatableComponent("item.dyed").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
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
                        } catch (JsonParseException jsonParseException) {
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
                    list.add(TextComponent.EMPTY);
                    list.add(new TranslatableComponent("item.modifiers." + equipmentSlot.getName()).withStyle(ChatFormatting.GRAY));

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
                                new TextComponent(" ")
                                    .append(
                                        new TranslatableComponent(
                                            "attribute.modifier.equals." + attributeModifier.getOperation().toValue(),
                                            ATTRIBUTE_MODIFIER_FORMAT.format(e),
                                            new TranslatableComponent(entry.getKey().getDescriptionId())
                                        )
                                    )
                                    .withStyle(ChatFormatting.DARK_GREEN)
                            );
                        } else if (d > 0.0) {
                            list.add(
                                new TranslatableComponent(
                                        "attribute.modifier.plus." + attributeModifier.getOperation().toValue(),
                                        ATTRIBUTE_MODIFIER_FORMAT.format(e),
                                        new TranslatableComponent(entry.getKey().getDescriptionId())
                                    )
                                    .withStyle(ChatFormatting.BLUE)
                            );
                        } else if (d < 0.0) {
                            e *= -1.0;
                            list.add(
                                new TranslatableComponent(
                                        "attribute.modifier.take." + attributeModifier.getOperation().toValue(),
                                        ATTRIBUTE_MODIFIER_FORMAT.format(e),
                                        new TranslatableComponent(entry.getKey().getDescriptionId())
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
                list.add(new TranslatableComponent("item.unbreakable").withStyle(ChatFormatting.BLUE));
            }

            if (shouldShowInTooltip(i, ItemStack.TooltipPart.CAN_DESTROY) && this.tag.contains("CanDestroy", 9)) {
                ListTag listTag2 = this.tag.getList("CanDestroy", 8);
                if (!listTag2.isEmpty()) {
                    list.add(TextComponent.EMPTY);
                    list.add(new TranslatableComponent("item.canBreak").withStyle(ChatFormatting.GRAY));

                    for (int k = 0; k < listTag2.size(); k++) {
                        list.addAll(expandBlockState(listTag2.getString(k)));
                    }
                }
            }

            if (shouldShowInTooltip(i, ItemStack.TooltipPart.CAN_PLACE) && this.tag.contains("CanPlaceOn", 9)) {
                ListTag listTag3 = this.tag.getList("CanPlaceOn", 8);
                if (!listTag3.isEmpty()) {
                    list.add(TextComponent.EMPTY);
                    list.add(new TranslatableComponent("item.canPlace").withStyle(ChatFormatting.GRAY));

                    for (int l = 0; l < listTag3.size(); l++) {
                        list.addAll(expandBlockState(listTag3.getString(l)));
                    }
                }
            }
        }

        if (advanced.isAdvanced()) {
            if (this.isDamaged()) {
                list.add(new TranslatableComponent("item.durability", this.getMaxDamage() - this.getDamageValue(), this.getMaxDamage()));
            }

            list.add(new TextComponent(Registry.ITEM.getKey(this.getItem()).toString()).withStyle(ChatFormatting.DARK_GRAY));
            if (this.hasTag()) {
                list.add(new TranslatableComponent("item.nbt_tags", this.tag.getAllKeys().size()).withStyle(ChatFormatting.DARK_GRAY));
            }
        }

        return list;
    }

    private static boolean shouldShowInTooltip(int i, ItemStack.TooltipPart tooltipPart) {
        return (i & tooltipPart.getMask()) == 0;
    }

    private int getHideFlags() {
        return this.hasTag() && this.tag.contains("HideFlags", 99) ? this.tag.getInt("HideFlags") : 0;
    }

    public void hideTooltipPart(ItemStack.TooltipPart tooltipPart) {
        CompoundTag compoundTag = this.getOrCreateTag();
        compoundTag.putInt("HideFlags", compoundTag.getInt("HideFlags") | tooltipPart.getMask());
    }

    public static void appendEnchantmentNames(List<Component> list, ListTag listTag) {
        for (int i = 0; i < listTag.size(); i++) {
            CompoundTag compoundTag = listTag.getCompound(i);
            Registry.ENCHANTMENT
                .getOptional(ResourceLocation.tryParse(compoundTag.getString("id")))
                .ifPresent(enchantment -> list.add(enchantment.getFullname(compoundTag.getInt("lvl"))));
        }
    }

    private static Collection<Component> expandBlockState(String stateString) {
        try {
            BlockStateParser blockStateParser = new BlockStateParser(new StringReader(stateString), true).parse(true);
            BlockState blockState = blockStateParser.getState();
            ResourceLocation resourceLocation = blockStateParser.getTag();
            boolean bl = blockState != null;
            boolean bl2 = resourceLocation != null;
            if (bl || bl2) {
                if (bl) {
                    return Lists.newArrayList(blockState.getBlock().getName().withStyle(ChatFormatting.DARK_GRAY));
                }

                Tag<Block> tag = BlockTags.getAllTags().getTag(resourceLocation);
                if (tag != null) {
                    Collection<Block> collection = tag.getValues();
                    if (!collection.isEmpty()) {
                        return collection.stream()
                            .map(Block::getName)
                            .map(mutableComponent -> mutableComponent.withStyle(ChatFormatting.DARK_GRAY))
                            .collect(Collectors.toList());
                    }
                }
            }
        } catch (CommandSyntaxException var8) {
        }

        return Lists.newArrayList(new TextComponent("missingno").withStyle(ChatFormatting.DARK_GRAY));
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
    public void enchant(Enchantment ench, int level) {
        this.getOrCreateTag();
        if (!this.tag.contains("Enchantments", 9)) {
            this.tag.put("Enchantments", new ListTag());
        }

        ListTag listTag = this.tag.getList("Enchantments", 10);
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("id", String.valueOf(Registry.ENCHANTMENT.getKey(ench)));
        compoundTag.putShort("lvl", (byte)level);
        listTag.add(compoundTag);
    }

    /**
     * True if the item has enchantment data
     */
    public boolean isEnchanted() {
        return this.tag != null && this.tag.contains("Enchantments", 9) ? !this.tag.getList("Enchantments", 10).isEmpty() : false;
    }

    public void addTagElement(String key, net.minecraft.nbt.Tag value) {
        this.getOrCreateTag().put(key, value);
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
     * For example it'll return a ItemFrameEntity if it is in an itemframe
     */
    @Nullable
    public Entity getEntityRepresentation() {
        return !this.emptyCacheFlag ? this.entityRepresentation : null;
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
        this.getOrCreateTag().putInt("RepairCost", cost);
    }

    /**
     * Gets the attribute modifiers for this ItemStack.
     * Will check for an NBT tag list containing modifiers for the stack.
     */
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot equipmentSlot) {
        Multimap<Attribute, AttributeModifier> multimap;
        if (this.hasTag() && this.tag.contains("AttributeModifiers", 9)) {
            multimap = HashMultimap.create();
            ListTag listTag = this.tag.getList("AttributeModifiers", 10);

            for (int i = 0; i < listTag.size(); i++) {
                CompoundTag compoundTag = listTag.getCompound(i);
                if (!compoundTag.contains("Slot", 8) || compoundTag.getString("Slot").equals(equipmentSlot.getName())) {
                    Optional<Attribute> optional = Registry.ATTRIBUTE.getOptional(ResourceLocation.tryParse(compoundTag.getString("AttributeName")));
                    if (optional.isPresent()) {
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
            multimap = this.getItem().getDefaultAttributeModifiers(equipmentSlot);
        }

        return multimap;
    }

    public void addAttributeModifier(Attribute attributeName, AttributeModifier modifier, @Nullable EquipmentSlot equipmentSlot) {
        this.getOrCreateTag();
        if (!this.tag.contains("AttributeModifiers", 9)) {
            this.tag.put("AttributeModifiers", new ListTag());
        }

        ListTag listTag = this.tag.getList("AttributeModifiers", 10);
        CompoundTag compoundTag = modifier.save();
        compoundTag.putString("AttributeName", Registry.ATTRIBUTE.getKey(attributeName).toString());
        if (equipmentSlot != null) {
            compoundTag.putString("Slot", equipmentSlot.getName());
        }

        listTag.add(compoundTag);
    }

    /**
     * Get a ChatComponent for this Item's display name that shows this Item on hover
     */
    public Component getDisplayName() {
        MutableComponent mutableComponent = new TextComponent("").append(this.getHoverName());
        if (this.hasCustomHoverName()) {
            mutableComponent.withStyle(ChatFormatting.ITALIC);
        }

        MutableComponent mutableComponent2 = ComponentUtils.wrapInSquareBrackets(mutableComponent);
        if (!this.emptyCacheFlag) {
            mutableComponent2.withStyle(this.getRarity().color)
                .withStyle(style -> style.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ITEM, new HoverEvent.ItemStackInfo(this))));
        }

        return mutableComponent2;
    }

    private static boolean areSameBlocks(BlockInWorld blockInWorld, @Nullable BlockInWorld blockInWorld2) {
        if (blockInWorld2 == null || blockInWorld.getState() != blockInWorld2.getState()) {
            return false;
        } else if (blockInWorld.getEntity() == null && blockInWorld2.getEntity() == null) {
            return true;
        } else {
            return blockInWorld.getEntity() != null && blockInWorld2.getEntity() != null
                ? Objects.equals(blockInWorld.getEntity().save(new CompoundTag()), blockInWorld2.getEntity().save(new CompoundTag()))
                : false;
        }
    }

    public boolean hasAdventureModeBreakTagForBlock(TagContainer tagContainer, BlockInWorld blockInWorld) {
        if (areSameBlocks(blockInWorld, this.cachedBreakBlock)) {
            return this.cachedBreakBlockResult;
        }

        this.cachedBreakBlock = blockInWorld;
        if (this.hasTag() && this.tag.contains("CanDestroy", 9)) {
            ListTag listTag = this.tag.getList("CanDestroy", 8);

            for (int i = 0; i < listTag.size(); i++) {
                String string = listTag.getString(i);

                try {
                    Predicate<BlockInWorld> predicate = BlockPredicateArgument.blockPredicate().parse(new StringReader(string)).create(tagContainer);
                    if (predicate.test(blockInWorld)) {
                        this.cachedBreakBlockResult = true;
                        return true;
                    }
                } catch (CommandSyntaxException var7) {
                }
            }
        }

        this.cachedBreakBlockResult = false;
        return false;
    }

    public boolean hasAdventureModePlaceTagForBlock(TagContainer tagContainer, BlockInWorld blockInWorld) {
        if (areSameBlocks(blockInWorld, this.cachedPlaceBlock)) {
            return this.cachedPlaceBlockResult;
        }

        this.cachedPlaceBlock = blockInWorld;
        if (this.hasTag() && this.tag.contains("CanPlaceOn", 9)) {
            ListTag listTag = this.tag.getList("CanPlaceOn", 8);

            for (int i = 0; i < listTag.size(); i++) {
                String string = listTag.getString(i);

                try {
                    Predicate<BlockInWorld> predicate = BlockPredicateArgument.blockPredicate().parse(new StringReader(string)).create(tagContainer);
                    if (predicate.test(blockInWorld)) {
                        this.cachedPlaceBlockResult = true;
                        return true;
                    }
                } catch (CommandSyntaxException var7) {
                }
            }
        }

        this.cachedPlaceBlockResult = false;
        return false;
    }

    public int getPopTime() {
        return this.popTime;
    }

    public void setPopTime(int animations) {
        this.popTime = animations;
    }

    public int getCount() {
        return this.emptyCacheFlag ? 0 : this.count;
    }

    public void setCount(int count) {
        this.count = count;
        this.updateEmptyCacheFlag();
    }

    public void grow(int count) {
        this.setCount(this.count + count);
    }

    public void shrink(int count) {
        this.grow(-count);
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

    @Nullable
    public SoundEvent getEquipSound() {
        return this.getItem().getEquipSound();
    }

    public enum TooltipPart {
        ENCHANTMENTS,
        MODIFIERS,
        UNBREAKABLE,
        CAN_DESTROY,
        CAN_PLACE,
        ADDITIONAL,
        DYE;

        private final int mask = 1 << this.ordinal();

        public int getMask() {
            return this.mask;
        }
    }
}

