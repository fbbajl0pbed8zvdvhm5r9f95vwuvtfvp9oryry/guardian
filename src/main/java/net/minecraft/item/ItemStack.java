package net.minecraft.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import com.google.gson.JsonParseException;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Random;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.state.BlockState;
import net.minecraft.command.argument.BlockPredicateArgument;
import net.minecraft.command.argument.BlockStateParser;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.enchantment.UnbreakingEnchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MobType;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.Tag;
import net.minecraft.tag.TagManager;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class ItemStack {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final ItemStack EMPTY = new ItemStack((Item)null);
    public static final DecimalFormat MODIFIER_FORMAT = getAttributeDecimalFormat();
    private int size;
    private int popAnimationTime;
    @Deprecated
    private final Item item;
    private NbtCompound nbt;
    private boolean cachedIsEmpty;
    private ItemFrameEntity itemFrame;
    private BlockPointer cachedMineBlockOverride;
    private boolean cachedMineBlockOverrideResult;
    private BlockPointer cachedPlaceOnBlockOverride;
    private boolean cachedPlaceOnBlockOverrideResult;

    private static DecimalFormat getAttributeDecimalFormat() {
        DecimalFormat decimalFormat = new DecimalFormat("#.##");
        decimalFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT));
        return decimalFormat;
    }

    public ItemStack(ItemLike itemLike) {
        this(itemLike, 1);
    }

    public ItemStack(ItemLike itemLike, int i) {
        this.item = itemLike == null ? null : itemLike.asItem();
        this.size = i;
        this.cacheIsEmpty();
    }

    private void cacheIsEmpty() {
        this.cachedIsEmpty = false;
        this.cachedIsEmpty = this.isEmpty();
    }

    private ItemStack(NbtCompound nbtCompound) {
        this.item = Registry.ITEM.getOrDefault(new Identifier(nbtCompound.getString("id")));
        this.size = nbtCompound.getByte("Count");
        if (nbtCompound.contains("tag", 10)) {
            this.nbt = nbtCompound.getCompound("tag");
            this.getItem().validateNbt(nbtCompound);
        }

        if (this.getItem().isDamageable()) {
            this.setDamage(this.getDamage());
        }

        this.cacheIsEmpty();
    }

    public static ItemStack fromNbt(NbtCompound nbtCompound) {
        try {
            return new ItemStack(nbtCompound);
        } catch (RuntimeException runtimeException) {
            LOGGER.debug("Tried to load invalid item: {}", nbtCompound, runtimeException);
            return EMPTY;
        }
    }

    public boolean isEmpty() {
        if (this == EMPTY) {
            return true;
        } else {
            return this.getItem() == null || this.getItem() == Items.AIR ? true : this.size <= 0;
        }
    }

    public ItemStack split(int i) {
        int j = Math.min(i, this.size);
        ItemStack itemStack = this.copy();
        itemStack.setSize(j);
        this.decrease(j);
        return itemStack;
    }

    public Item getItem() {
        return this.cachedIsEmpty ? Items.AIR : this.item;
    }

    public InteractionResult useOn(ItemUseContext itemUseContext) {
        PlayerEntity playerEntity = itemUseContext.getPlayer();
        BlockPos blockPos = itemUseContext.getPos();
        BlockPointer blockPointer = new BlockPointer(itemUseContext.getWorld(), blockPos, false);
        if (playerEntity != null
            && !playerEntity.abilities.canModifyWorld
            && !this.hasPlaceOnBlockOverride(itemUseContext.getWorld().getTagManager(), blockPointer)) {
            return InteractionResult.PASS;
        }

        Item item = this.getItem();
        InteractionResult interactionResult = item.useOn(itemUseContext);
        if (playerEntity != null && interactionResult == InteractionResult.SUCCESS) {
            playerEntity.incrementStat(Stats.USED.get(item));
        }

        return interactionResult;
    }

    public float getMiningSpeed(BlockState blockState) {
        return this.getItem().getMiningSpeed(this, blockState);
    }

    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        return this.getItem().startUsing(world, playerEntity, interactionHand);
    }

    public ItemStack finishUsing(World world, LivingEntity livingEntity) {
        return this.getItem().finishUsing(this, world, livingEntity);
    }

    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        Identifier identifier = Registry.ITEM.getKey(this.getItem());
        nbtCompound.putString("id", identifier == null ? "minecraft:air" : identifier.toString());
        nbtCompound.putByte("Count", (byte)this.size);
        if (this.nbt != null) {
            nbtCompound.put("tag", this.nbt);
        }

        return nbtCompound;
    }

    public int getMaxSize() {
        return this.getItem().getMaxStackSize();
    }

    public boolean isStackable() {
        return this.getMaxSize() > 1 && (!this.isDamageable() || !this.isDamaged());
    }

    public boolean isDamageable() {
        if (!this.cachedIsEmpty && this.getItem().getMaxDamage() > 0) {
            NbtCompound nbtCompound = this.getNbt();
            return nbtCompound == null || !nbtCompound.getBoolean("Unbreakable");
        } else {
            return false;
        }
    }

    public boolean isDamaged() {
        return this.isDamageable() && this.getDamage() > 0;
    }

    public int getDamage() {
        return this.nbt == null ? 0 : this.nbt.getInt("Damage");
    }

    public void setDamage(int i) {
        this.getOrCreateNbt().putInt("Damage", Math.max(0, i));
    }

    public int getMaxDamage() {
        return this.getItem().getMaxDamage();
    }

    public boolean takeDamage(int i, Random random, @Nullable ServerPlayerEntity serverPlayerEntity) {
        if (!this.isDamageable()) {
            return false;
        }

        if (i > 0) {
            int j = EnchantmentHelper.getLevel(Enchantments.UNBREAKING, this);
            int k = 0;

            for (int l = 0; j > 0 && l < i; l++) {
                if (UnbreakingEnchantment.shouldReduceDamage(this, j, random)) {
                    k++;
                }
            }

            i -= k;
            if (i <= 0) {
                return false;
            }
        }

        if (serverPlayerEntity != null && i != 0) {
            CriterionTriggers.ITEM_DURABILITY_CHANGED.run(serverPlayerEntity, this, this.getDamage() + i);
        }

        int m = this.getDamage() + i;
        this.setDamage(m);
        return m >= this.getMaxDamage();
    }

    public <T extends LivingEntity> void takeDamageAndBreak(int i, T livingEntity, Consumer<T> consumer) {
        if (!livingEntity.world.isClient && (!(livingEntity instanceof PlayerEntity) || !((PlayerEntity)livingEntity).abilities.creativeMode)) {
            if (this.isDamageable()) {
                if (this.takeDamage(i, livingEntity.getRandom(), livingEntity instanceof ServerPlayerEntity ? (ServerPlayerEntity)livingEntity : null)) {
                    consumer.accept(livingEntity);
                    Item item = this.getItem();
                    this.decrease(1);
                    if (livingEntity instanceof PlayerEntity) {
                        ((PlayerEntity)livingEntity).incrementStat(Stats.BROKEN.get(item));
                    }

                    this.setDamage(0);
                }
            }
        }
    }

    public void attack(LivingEntity livingEntity, PlayerEntity playerEntity) {
        Item item = this.getItem();
        if (item.attack(this, livingEntity, playerEntity)) {
            playerEntity.incrementStat(Stats.USED.get(item));
        }
    }

    public void mineBlock(World world, BlockState blockState, BlockPos blockPos, PlayerEntity playerEntity) {
        Item item = this.getItem();
        if (item.mineBlock(this, world, blockState, blockPos, playerEntity)) {
            playerEntity.incrementStat(Stats.USED.get(item));
        }
    }

    public boolean canMineBlock(BlockState blockState) {
        return this.getItem().canMineBlock(blockState);
    }

    public boolean interact(PlayerEntity playerEntity, LivingEntity livingEntity, InteractionHand interactionHand) {
        return this.getItem().interact(this, playerEntity, livingEntity, interactionHand);
    }

    public ItemStack copy() {
        ItemStack itemStack = new ItemStack(this.getItem(), this.size);
        itemStack.setPopAnimationTime(this.getPopAnimationTime());
        if (this.nbt != null) {
            itemStack.nbt = this.nbt.copy();
        }

        return itemStack;
    }

    public static boolean matchesNbt(ItemStack itemStack, ItemStack itemStack2) {
        if (itemStack.isEmpty() && itemStack2.isEmpty()) {
            return true;
        } else if (itemStack.isEmpty() || itemStack2.isEmpty()) {
            return false;
        } else {
            return itemStack.nbt == null && itemStack2.nbt != null ? false : itemStack.nbt == null || itemStack.nbt.equals(itemStack2.nbt);
        }
    }

    public static boolean matches(ItemStack itemStack, ItemStack itemStack2) {
        if (itemStack.isEmpty() && itemStack2.isEmpty()) {
            return true;
        } else {
            return !itemStack.isEmpty() && !itemStack2.isEmpty() ? itemStack.matches(itemStack2) : false;
        }
    }

    private boolean matches(ItemStack itemStack) {
        if (this.size != itemStack.size) {
            return false;
        } else if (this.getItem() != itemStack.getItem()) {
            return false;
        } else {
            return this.nbt == null && itemStack.nbt != null ? false : this.nbt == null || this.nbt.equals(itemStack.nbt);
        }
    }

    public static boolean matchesItem(ItemStack itemStack, ItemStack itemStack2) {
        if (itemStack == itemStack2) {
            return true;
        } else {
            return !itemStack.isEmpty() && !itemStack2.isEmpty() ? itemStack.matchesItem(itemStack2) : false;
        }
    }

    public static boolean matchesItemIgnoreDamage(ItemStack itemStack, ItemStack itemStack2) {
        if (itemStack == itemStack2) {
            return true;
        } else {
            return !itemStack.isEmpty() && !itemStack2.isEmpty() ? itemStack.matchesItemIgnoreDamage(itemStack2) : false;
        }
    }

    public boolean matchesItem(ItemStack itemStack) {
        return !itemStack.isEmpty() && this.getItem() == itemStack.getItem();
    }

    public boolean matchesItemIgnoreDamage(ItemStack itemStack) {
        return !this.isDamageable() ? this.matchesItem(itemStack) : !itemStack.isEmpty() && this.getItem() == itemStack.getItem();
    }

    public String getTranslationKey() {
        return this.getItem().getTranslationKey(this);
    }

    @Override
    public String toString() {
        return this.size + "x" + this.getItem().getTranslationKey();
    }

    public void tick(World world, Entity entity, int i, boolean bl) {
        if (this.popAnimationTime > 0) {
            this.popAnimationTime--;
        }

        if (this.getItem() != null) {
            this.getItem().tick(this, world, entity, i, bl);
        }
    }

    public void onResult(World world, PlayerEntity playerEntity, int i) {
        playerEntity.incrementStat(Stats.CRAFTED.get(this.getItem()), i);
        this.getItem().onResult(this, world, playerEntity);
    }

    public int getUseDuration() {
        return this.getItem().getUseDuration(this);
    }

    public UseAction getUseAction() {
        return this.getItem().getUseAction(this);
    }

    public void stopUsing(World world, LivingEntity livingEntity, int i) {
        this.getItem().stopUsing(this, world, livingEntity, i);
    }

    public boolean m_43369743() {
        return this.getItem().m_24720640(this);
    }

    public boolean hasNbt() {
        return !this.cachedIsEmpty && this.nbt != null && !this.nbt.isEmpty();
    }

    @Nullable
    public NbtCompound getNbt() {
        return this.nbt;
    }

    public NbtCompound getOrCreateNbt() {
        if (this.nbt == null) {
            this.setNbt(new NbtCompound());
        }

        return this.nbt;
    }

    public NbtCompound getOrCreateNbt(String string) {
        if (this.nbt != null && this.nbt.contains(string, 10)) {
            return this.nbt.getCompound(string);
        }

        NbtCompound nbtCompound = new NbtCompound();
        this.addToNbt(string, nbtCompound);
        return nbtCompound;
    }

    @Nullable
    public NbtCompound getNbt(String string) {
        return this.nbt != null && this.nbt.contains(string, 10) ? this.nbt.getCompound(string) : null;
    }

    public void removeNbt(String string) {
        if (this.nbt != null && this.nbt.contains(string)) {
            this.nbt.remove(string);
            if (this.nbt.isEmpty()) {
                this.nbt = null;
            }
        }
    }

    public NbtList getEnchantments() {
        return this.nbt != null ? this.nbt.getList("Enchantments", 10) : new NbtList();
    }

    public void setNbt(@Nullable NbtCompound nbtCompound) {
        this.nbt = nbtCompound;
    }

    public Text getHoverName() {
        NbtCompound nbtCompound = this.getNbt("display");
        if (nbtCompound != null && nbtCompound.contains("Name", 8)) {
            try {
                Text text = Text.Serializer.fromJson(nbtCompound.getString("Name"));
                if (text != null) {
                    return text;
                }

                nbtCompound.remove("Name");
            } catch (JsonParseException jsonParseException) {
                nbtCompound.remove("Name");
            }
        }

        return this.getItem().getName(this);
    }

    public ItemStack setHoverName(@Nullable Text text) {
        NbtCompound nbtCompound = this.getOrCreateNbt("display");
        if (text != null) {
            nbtCompound.putString("Name", Text.Serializer.toJson(text));
        } else {
            nbtCompound.remove("Name");
        }

        return this;
    }

    public void resetHoverName() {
        NbtCompound nbtCompound = this.getNbt("display");
        if (nbtCompound != null) {
            nbtCompound.remove("Name");
            if (nbtCompound.isEmpty()) {
                this.removeNbt("display");
            }
        }

        if (this.nbt != null && this.nbt.isEmpty()) {
            this.nbt = null;
        }
    }

    public boolean hasCustomHoverName() {
        NbtCompound nbtCompound = this.getNbt("display");
        return nbtCompound != null && nbtCompound.contains("Name", 8);
    }

    @Environment(EnvType.CLIENT)
    public List<Text> getTooltip(@Nullable PlayerEntity playerEntity, TooltipFlag tooltipFlag) {
        List<Text> list = Lists.newArrayList();
        Text text = new LiteralText("").append(this.getHoverName()).setFormatting(this.getRarity().formatting);
        if (this.hasCustomHoverName()) {
            text.setFormatting(Formatting.ITALIC);
        }

        list.add(text);
        if (!tooltipFlag.isAdvanced() && !this.hasCustomHoverName() && this.getItem() == Items.FILLED_MAP) {
            list.add(new LiteralText("#" + FilledMapItem.getMapId(this)).setFormatting(Formatting.GRAY));
        }

        int i = 0;
        if (this.hasNbt() && this.nbt.contains("HideFlags", 99)) {
            i = this.nbt.getInt("HideFlags");
        }

        if ((i & 32) == 0) {
            this.getItem().addHoverText(this, playerEntity == null ? null : playerEntity.world, list, tooltipFlag);
        }

        if (this.hasNbt()) {
            if ((i & 1) == 0) {
                m_98533522(list, this.getEnchantments());
            }

            if (this.nbt.contains("display", 10)) {
                NbtCompound nbtCompound = this.nbt.getCompound("display");
                if (nbtCompound.contains("color", 3)) {
                    if (tooltipFlag.isAdvanced()) {
                        list.add(new TranslatableText("item.color", String.format("#%06X", nbtCompound.getInt("color"))).setFormatting(Formatting.GRAY));
                    } else {
                        list.add(new TranslatableText("item.dyed").setFormatting(Formatting.GRAY, Formatting.ITALIC));
                    }
                }

                if (nbtCompound.getType("Lore") == 9) {
                    NbtList nbtList = nbtCompound.getList("Lore", 8);

                    for (int j = 0; j < nbtList.size(); j++) {
                        String string = nbtList.getString(j);

                        try {
                            Text text2 = Text.Serializer.fromJson(string);
                            if (text2 != null) {
                                list.add(TextUtils.mergeStyles(text2, new Style().setColor(Formatting.DARK_PURPLE).setItalic(true)));
                            }
                        } catch (JsonParseException jsonParseException) {
                            nbtCompound.remove("Lore");
                        }
                    }
                }
            }
        }

        for (EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
            Multimap<String, AttributeModifier> multimap = this.getAttributeModifiers(equipmentSlot);
            if (!multimap.isEmpty() && (i & 2) == 0) {
                list.add(new LiteralText(""));
                list.add(new TranslatableText("item.modifiers." + equipmentSlot.getKey()).setFormatting(Formatting.GRAY));

                for (Entry<String, AttributeModifier> entry : multimap.entries()) {
                    AttributeModifier attributeModifier = entry.getValue();
                    double d = attributeModifier.get();
                    boolean bl = false;
                    if (playerEntity != null) {
                        if (attributeModifier.getId() == Item.ATTACK_DAMAGE_MODIFIER_UUID) {
                            d += playerEntity.getAttribute(EntityAttributes.ATTACK_DAMAGE).getBase();
                            d += EnchantmentHelper.modifyDamage(this, MobType.UNDEFINED);
                            bl = true;
                        } else if (attributeModifier.getId() == Item.ATTACK_SPEED_MODIFIER_UUID) {
                            d += playerEntity.getAttribute(EntityAttributes.ATTACK_SPEED).getBase();
                            bl = true;
                        }
                    }

                    double f;
                    if (attributeModifier.getOperation() != AttributeModifier.C_61314145.MULTIPLY_BASE
                        && attributeModifier.getOperation() != AttributeModifier.C_61314145.MULTIPLY_TOTAL) {
                        f = d;
                    } else {
                        f = d * 100.0;
                    }

                    if (bl) {
                        list.add(
                            new LiteralText(" ")
                                .append(
                                    new TranslatableText(
                                        "attribute.modifier.equals." + attributeModifier.getOperation().m_90750444(),
                                        MODIFIER_FORMAT.format(f),
                                        new TranslatableText("attribute.name." + entry.getKey())
                                    )
                                )
                                .setFormatting(Formatting.DARK_GREEN)
                        );
                    } else if (d > 0.0) {
                        list.add(
                            new TranslatableText(
                                    "attribute.modifier.plus." + attributeModifier.getOperation().m_90750444(),
                                    MODIFIER_FORMAT.format(f),
                                    new TranslatableText("attribute.name." + entry.getKey())
                                )
                                .setFormatting(Formatting.BLUE)
                        );
                    } else if (d < 0.0) {
                        f *= -1.0;
                        list.add(
                            new TranslatableText(
                                    "attribute.modifier.take." + attributeModifier.getOperation().m_90750444(),
                                    MODIFIER_FORMAT.format(f),
                                    new TranslatableText("attribute.name." + entry.getKey())
                                )
                                .setFormatting(Formatting.RED)
                        );
                    }
                }
            }
        }

        if (this.hasNbt() && this.getNbt().getBoolean("Unbreakable") && (i & 4) == 0) {
            list.add(new TranslatableText("item.unbreakable").setFormatting(Formatting.BLUE));
        }

        if (this.hasNbt() && this.nbt.contains("CanDestroy", 9) && (i & 8) == 0) {
            NbtList nbtList2 = this.nbt.getList("CanDestroy", 8);
            if (!nbtList2.isEmpty()) {
                list.add(new LiteralText(""));
                list.add(new TranslatableText("item.canBreak").setFormatting(Formatting.GRAY));

                for (int k = 0; k < nbtList2.size(); k++) {
                    list.addAll(expandBlockState(nbtList2.getString(k)));
                }
            }
        }

        if (this.hasNbt() && this.nbt.contains("CanPlaceOn", 9) && (i & 16) == 0) {
            NbtList nbtList3 = this.nbt.getList("CanPlaceOn", 8);
            if (!nbtList3.isEmpty()) {
                list.add(new LiteralText(""));
                list.add(new TranslatableText("item.canPlace").setFormatting(Formatting.GRAY));

                for (int l = 0; l < nbtList3.size(); l++) {
                    list.addAll(expandBlockState(nbtList3.getString(l)));
                }
            }
        }

        if (tooltipFlag.isAdvanced()) {
            if (this.isDamaged()) {
                list.add(new TranslatableText("item.durability", this.getMaxDamage() - this.getDamage(), this.getMaxDamage()));
            }

            list.add(new LiteralText(Registry.ITEM.getKey(this.getItem()).toString()).setFormatting(Formatting.DARK_GRAY));
            if (this.hasNbt()) {
                list.add(new TranslatableText("item.nbt_tags", this.getNbt().getKeys().size()).setFormatting(Formatting.DARK_GRAY));
            }
        }

        return list;
    }

    @Environment(EnvType.CLIENT)
    public static void m_98533522(List<Text> list, NbtList nbtList) {
        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound = nbtList.getCompound(i);
            Registry.ENCHANTMENT
                .m_45772998(Identifier.parse(nbtCompound.getString("id")))
                .ifPresent(enchantment -> list.add(enchantment.getName(nbtCompound.getInt("lvl"))));
        }
    }

    @Environment(EnvType.CLIENT)
    private static Collection<Text> expandBlockState(String string) {
        try {
            BlockStateParser blockStateParser = new BlockStateParser(new StringReader(string), true).parse(true);
            BlockState blockState = blockStateParser.getState();
            Identifier identifier = blockStateParser.getTag();
            boolean bl = blockState != null;
            boolean bl2 = identifier != null;
            if (bl || bl2) {
                if (bl) {
                    return Lists.newArrayList(blockState.getBlock().getName().setFormatting(Formatting.DARK_GRAY));
                }

                Tag<Block> tag = BlockTags.getAll().get(identifier);
                if (tag != null) {
                    Collection<Block> collection = tag.values();
                    if (!collection.isEmpty()) {
                        return collection.stream().map(Block::getName).map(text -> text.setFormatting(Formatting.DARK_GRAY)).collect(Collectors.toList());
                    }
                }
            }
        } catch (CommandSyntaxException var8) {
        }

        return Lists.newArrayList(new LiteralText("missingno").setFormatting(Formatting.DARK_GRAY));
    }

    @Environment(EnvType.CLIENT)
    public boolean hasEnchantmentGlint() {
        return this.getItem().hasEnchantmentGlint(this);
    }

    public Rarity getRarity() {
        return this.getItem().getRarity(this);
    }

    public boolean isEnchantable() {
        return !this.getItem().isEnchantable(this) ? false : !this.hasEnchantments();
    }

    public void addEnchantment(Enchantment enchantment, int i) {
        this.getOrCreateNbt();
        if (!this.nbt.contains("Enchantments", 9)) {
            this.nbt.put("Enchantments", new NbtList());
        }

        NbtList nbtList = this.nbt.getList("Enchantments", 10);
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putString("id", String.valueOf(Registry.ENCHANTMENT.getKey(enchantment)));
        nbtCompound.putShort("lvl", (byte)i);
        nbtList.add(nbtCompound);
    }

    public boolean hasEnchantments() {
        return this.nbt != null && this.nbt.contains("Enchantments", 9) ? !this.nbt.getList("Enchantments", 10).isEmpty() : false;
    }

    public void addToNbt(String string, NbtElement nbtElement) {
        this.getOrCreateNbt().put(string, nbtElement);
    }

    public boolean isInItemFrame() {
        return this.itemFrame != null;
    }

    public void setItemFrame(@Nullable ItemFrameEntity itemFrameEntity) {
        this.itemFrame = itemFrameEntity;
    }

    @Nullable
    public ItemFrameEntity getItemFrame() {
        return this.cachedIsEmpty ? null : this.itemFrame;
    }

    public int getRepairCost() {
        return this.hasNbt() && this.nbt.contains("RepairCost", 3) ? this.nbt.getInt("RepairCost") : 0;
    }

    public void setRepairCost(int i) {
        this.getOrCreateNbt().putInt("RepairCost", i);
    }

    public Multimap<String, AttributeModifier> getAttributeModifiers(EquipmentSlot equipmentSlot) {
        Multimap<String, AttributeModifier> multimap;
        if (this.hasNbt() && this.nbt.contains("AttributeModifiers", 9)) {
            multimap = HashMultimap.create();
            NbtList nbtList = this.nbt.getList("AttributeModifiers", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                NbtCompound nbtCompound = nbtList.getCompound(i);
                AttributeModifier attributeModifier = EntityAttributes.fromNbt(nbtCompound);
                if (attributeModifier != null
                    && (!nbtCompound.contains("Slot", 8) || nbtCompound.getString("Slot").equals(equipmentSlot.getKey()))
                    && attributeModifier.getId().getLeastSignificantBits() != 0L
                    && attributeModifier.getId().getMostSignificantBits() != 0L) {
                    multimap.put(nbtCompound.getString("AttributeName"), attributeModifier);
                }
            }
        } else {
            multimap = this.getItem().getDefaultAttributeModifiers(equipmentSlot);
        }

        return multimap;
    }

    public void addAttributeModifier(String string, AttributeModifier attributeModifier, @Nullable EquipmentSlot equipmentSlot) {
        this.getOrCreateNbt();
        if (!this.nbt.contains("AttributeModifiers", 9)) {
            this.nbt.put("AttributeModifiers", new NbtList());
        }

        NbtList nbtList = this.nbt.getList("AttributeModifiers", 10);
        NbtCompound nbtCompound = EntityAttributes.toNbt(attributeModifier);
        nbtCompound.putString("AttributeName", string);
        if (equipmentSlot != null) {
            nbtCompound.putString("Slot", equipmentSlot.getKey());
        }

        nbtList.add(nbtCompound);
    }

    public Text getDisplayName() {
        Text text = new LiteralText("").append(this.getHoverName());
        if (this.hasCustomHoverName()) {
            text.setFormatting(Formatting.ITALIC);
        }

        Text text2 = TextUtils.wrapInSquareBrackets(text);
        if (!this.cachedIsEmpty) {
            NbtCompound nbtCompound = this.writeNbt(new NbtCompound());
            text2.setFormatting(this.getRarity().formatting)
                .withStyle(style -> style.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ITEM, new LiteralText(nbtCompound.toString()))));
        }

        return text2;
    }

    private static boolean areBlocksEqual(BlockPointer blockPointer, @Nullable BlockPointer blockPointer2) {
        if (blockPointer2 == null || blockPointer.getState() != blockPointer2.getState()) {
            return false;
        } else if (blockPointer.getBlockEntity() == null && blockPointer2.getBlockEntity() == null) {
            return true;
        } else {
            return blockPointer.getBlockEntity() != null && blockPointer2.getBlockEntity() != null
                ? Objects.equals(blockPointer.getBlockEntity().writeNbt(new NbtCompound()), blockPointer2.getBlockEntity().writeNbt(new NbtCompound()))
                : false;
        }
    }

    public boolean hasMineBlockOverride(TagManager tagManager, BlockPointer blockPointer) {
        if (areBlocksEqual(blockPointer, this.cachedMineBlockOverride)) {
            return this.cachedMineBlockOverrideResult;
        }

        this.cachedMineBlockOverride = blockPointer;
        if (this.hasNbt() && this.nbt.contains("CanDestroy", 9)) {
            NbtList nbtList = this.nbt.getList("CanDestroy", 8);

            for (int i = 0; i < nbtList.size(); i++) {
                String string = nbtList.getString(i);

                try {
                    Predicate<BlockPointer> predicate = BlockPredicateArgument.blockPredicate().parse(new StringReader(string)).create(tagManager);
                    if (predicate.test(blockPointer)) {
                        this.cachedMineBlockOverrideResult = true;
                        return true;
                    }
                } catch (CommandSyntaxException var7) {
                }
            }
        }

        this.cachedMineBlockOverrideResult = false;
        return false;
    }

    public boolean hasPlaceOnBlockOverride(TagManager tagManager, BlockPointer blockPointer) {
        if (areBlocksEqual(blockPointer, this.cachedPlaceOnBlockOverride)) {
            return this.cachedPlaceOnBlockOverrideResult;
        }

        this.cachedPlaceOnBlockOverride = blockPointer;
        if (this.hasNbt() && this.nbt.contains("CanPlaceOn", 9)) {
            NbtList nbtList = this.nbt.getList("CanPlaceOn", 8);

            for (int i = 0; i < nbtList.size(); i++) {
                String string = nbtList.getString(i);

                try {
                    Predicate<BlockPointer> predicate = BlockPredicateArgument.blockPredicate().parse(new StringReader(string)).create(tagManager);
                    if (predicate.test(blockPointer)) {
                        this.cachedPlaceOnBlockOverrideResult = true;
                        return true;
                    }
                } catch (CommandSyntaxException var7) {
                }
            }
        }

        this.cachedPlaceOnBlockOverrideResult = false;
        return false;
    }

    public int getPopAnimationTime() {
        return this.popAnimationTime;
    }

    public void setPopAnimationTime(int i) {
        this.popAnimationTime = i;
    }

    public int getSize() {
        return this.cachedIsEmpty ? 0 : this.size;
    }

    public void setSize(int i) {
        this.size = i;
        this.cacheIsEmpty();
    }

    public void increase(int i) {
        this.setSize(this.size + i);
    }

    public void decrease(int i) {
        this.increase(-i);
    }

    public void m_32551016(World world, LivingEntity livingEntity, int i) {
        this.getItem().m_47139440(world, livingEntity, this, i);
    }

    public boolean m_25277804() {
        return this.getItem().m_12968870();
    }
}

