package net.minecraft.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Random;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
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
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.ItemBlockEntityTagFix;
import net.minecraft.util.datafix.fixes.ItemSpawnFix;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public final class ItemStack {
    public static final ItemStack EMPTY = new ItemStack((Item)null);
    public static final DecimalFormat MODIFIER_FORMAT = new DecimalFormat("#.##");
    private int size;
    private int popAnimationTime;
    private final Item item;
    private NbtCompound nbt;
    private boolean cachedIsEmpty;
    private int metadata;
    private ItemFrameEntity itemFrame;
    private Block cachedMineBlockOverride;
    private boolean cachedMineBlockOverrideResult;
    private Block cachedPlaceOnBlockOverride;
    private boolean cachedPlaceOnBlockOverrideResult;

    public ItemStack(Block block) {
        this(block, 1);
    }

    public ItemStack(Block block, int i) {
        this(block, i, 0);
    }

    public ItemStack(Block block, int i, int j) {
        this(Item.byBlock(block), i, j);
    }

    public ItemStack(Item item) {
        this(item, 1);
    }

    public ItemStack(Item item, int i) {
        this(item, i, 0);
    }

    public ItemStack(Item item, int i, int j) {
        this.item = item;
        this.metadata = j;
        this.size = i;
        if (this.metadata < 0) {
            this.metadata = 0;
        }

        this.cacheIsEmpty();
    }

    private void cacheIsEmpty() {
        this.cachedIsEmpty = this.isEmpty();
    }

    public ItemStack(NbtCompound nbtCompound) {
        this.item = Item.byKey(nbtCompound.getString("id"));
        this.size = nbtCompound.getByte("Count");
        this.metadata = Math.max(0, nbtCompound.getShort("Damage"));
        if (nbtCompound.contains("tag", 10)) {
            this.nbt = nbtCompound.getCompound("tag");
            if (this.item != null) {
                this.item.validateNbt(nbtCompound);
            }
        }

        this.cacheIsEmpty();
    }

    public boolean isEmpty() {
        if (this == EMPTY) {
            return true;
        } else if (this.item == null || this.item == Item.byBlock(Blocks.AIR)) {
            return true;
        } else {
            return this.size <= 0 ? true : this.metadata < -32768 || this.metadata > 65535;
        }
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.ITEM_INSTANCE, new ItemBlockEntityTagFix());
        dataFixerUpper.register(References.ITEM_INSTANCE, new ItemSpawnFix());
    }

    public ItemStack split(int i) {
        int j = Math.min(i, this.size);
        ItemStack itemStack = this.copy();
        itemStack.setSize(j);
        this.decrease(j);
        return itemStack;
    }

    public Item getItem() {
        return this.cachedIsEmpty ? Item.byBlock(Blocks.AIR) : this.item;
    }

    public InteractionResult useOn(
        PlayerEntity playerEntity, World world, BlockPos blockPos, InteractionHand interactionHand, Direction direction, float f, float g, float h
    ) {
        InteractionResult interactionResult = this.getItem().useOn(playerEntity, world, blockPos, interactionHand, direction, f, g, h);
        if (interactionResult == InteractionResult.SUCCESS) {
            playerEntity.incrementStat(Stats.itemUsed(this.item));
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
        Identifier identifier = Item.REGISTRY.getKey(this.item);
        nbtCompound.putString("id", identifier == null ? "minecraft:air" : identifier.toString());
        nbtCompound.putByte("Count", (byte)this.size);
        nbtCompound.putShort("Damage", (short)this.metadata);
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
        if (this.cachedIsEmpty) {
            return false;
        } else {
            return this.item.getMaxDamage() <= 0 ? false : !this.hasNbt() || !this.getNbt().getBoolean("Unbreakable");
        }
    }

    public boolean hasCustomData() {
        return this.getItem().hasCustomData();
    }

    public boolean isDamaged() {
        return this.isDamageable() && this.metadata > 0;
    }

    public int getDamage() {
        return this.metadata;
    }

    public int getMetadata() {
        return this.metadata;
    }

    public void setDamage(int i) {
        this.metadata = i;
        if (this.metadata < 0) {
            this.metadata = 0;
        }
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
            CriterionTriggers.ITEM_DURABILITY_CHANGED.run(serverPlayerEntity, this, this.metadata + i);
        }

        this.metadata += i;
        return this.metadata > this.getMaxDamage();
    }

    public void takeDamageAndBreak(int i, LivingEntity livingEntity) {
        if (!(livingEntity instanceof PlayerEntity) || !((PlayerEntity)livingEntity).abilities.creativeMode) {
            if (this.isDamageable()) {
                if (this.takeDamage(i, livingEntity.getRandom(), livingEntity instanceof ServerPlayerEntity ? (ServerPlayerEntity)livingEntity : null)) {
                    livingEntity.onBrokenItem(this);
                    this.decrease(1);
                    if (livingEntity instanceof PlayerEntity) {
                        PlayerEntity playerEntity = (PlayerEntity)livingEntity;
                        playerEntity.incrementStat(Stats.itemBroken(this.item));
                    }

                    this.metadata = 0;
                }
            }
        }
    }

    public void attack(LivingEntity livingEntity, PlayerEntity playerEntity) {
        boolean bl = this.item.attack(this, livingEntity, playerEntity);
        if (bl) {
            playerEntity.incrementStat(Stats.itemUsed(this.item));
        }
    }

    public void mineBlock(World world, BlockState blockState, BlockPos blockPos, PlayerEntity playerEntity) {
        boolean bl = this.getItem().mineBlock(this, world, blockState, blockPos, playerEntity);
        if (bl) {
            playerEntity.incrementStat(Stats.itemUsed(this.item));
        }
    }

    public boolean canMineBlock(BlockState blockState) {
        return this.getItem().canMineBlock(blockState);
    }

    public boolean interact(PlayerEntity playerEntity, LivingEntity livingEntity, InteractionHand interactionHand) {
        return this.getItem().interact(this, playerEntity, livingEntity, interactionHand);
    }

    public ItemStack copy() {
        ItemStack itemStack = new ItemStack(this.item, this.size, this.metadata);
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
        } else if (this.metadata != itemStack.metadata) {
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
        return !itemStack.isEmpty() && this.item == itemStack.item && this.metadata == itemStack.metadata;
    }

    public boolean matchesItemIgnoreDamage(ItemStack itemStack) {
        return !this.isDamageable() ? this.matchesItem(itemStack) : !itemStack.isEmpty() && this.item == itemStack.item;
    }

    public String getTranslationKey() {
        return this.getItem().getTranslationKey(this);
    }

    @Override
    public String toString() {
        return this.size + "x" + this.getItem().getTranslationKey() + "@" + this.metadata;
    }

    public void tick(World world, Entity entity, int i, boolean bl) {
        if (this.popAnimationTime > 0) {
            this.popAnimationTime--;
        }

        if (this.item != null) {
            this.item.tick(this, world, entity, i, bl);
        }
    }

    public void onResult(World world, PlayerEntity playerEntity, int i) {
        playerEntity.incrementStat(Stats.itemCrafted(this.item), i);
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

    public boolean hasNbt() {
        return !this.cachedIsEmpty && this.nbt != null;
    }

    @Nullable
    public NbtCompound getNbt() {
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
        if (this.nbt != null && this.nbt.contains(string, 10)) {
            this.nbt.remove(string);
        }
    }

    public NbtList getEnchantments() {
        return this.nbt != null ? this.nbt.getList("ench", 10) : new NbtList();
    }

    public void setNbt(@Nullable NbtCompound nbtCompound) {
        this.nbt = nbtCompound;
    }

    public String getHoverName() {
        NbtCompound nbtCompound = this.getNbt("display");
        if (nbtCompound != null) {
            if (nbtCompound.contains("Name", 8)) {
                return nbtCompound.getString("Name");
            }

            if (nbtCompound.contains("LocName", 8)) {
                return I18n.translate(nbtCompound.getString("LocName"));
            }
        }

        return this.getItem().getName(this);
    }

    public ItemStack setLocalizedName(String string) {
        this.getOrCreateNbt("display").putString("LocName", string);
        return this;
    }

    public ItemStack setHoverName(String string) {
        this.getOrCreateNbt("display").putString("Name", string);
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
    public List<String> getTooltip(@Nullable PlayerEntity playerEntity, TooltipFlag tooltipFlag) {
        List<String> list = Lists.newArrayList();
        String string = this.getHoverName();
        if (this.hasCustomHoverName()) {
            string = Formatting.ITALIC + string;
        }

        string = string + Formatting.RESET;
        if (tooltipFlag.isAdvanced()) {
            String string2 = "";
            if (!string.isEmpty()) {
                string = string + " (";
                string2 = ")";
            }

            int i = Item.getId(this.item);
            if (this.hasCustomData()) {
                string = string + String.format("#%04d/%d%s", i, this.metadata, string2);
            } else {
                string = string + String.format("#%04d%s", i, string2);
            }
        } else if (!this.hasCustomHoverName() && this.item == Items.FILLED_MAP) {
            string = string + " #" + this.metadata;
        }

        list.add(string);
        int j = 0;
        if (this.hasNbt() && this.nbt.contains("HideFlags", 99)) {
            j = this.nbt.getInt("HideFlags");
        }

        if ((j & 32) == 0) {
            this.getItem().addHoverText(this, playerEntity == null ? null : playerEntity.world, list, tooltipFlag);
        }

        if (this.hasNbt()) {
            if ((j & 1) == 0) {
                NbtList nbtList = this.getEnchantments();

                for (int k = 0; k < nbtList.size(); k++) {
                    NbtCompound nbtCompound = nbtList.getCompound(k);
                    int l = nbtCompound.getShort("id");
                    int m = nbtCompound.getShort("lvl");
                    Enchantment enchantment = Enchantment.byId(l);
                    if (enchantment != null) {
                        list.add(enchantment.getName(m));
                    }
                }
            }

            if (this.nbt.contains("display", 10)) {
                NbtCompound nbtCompound2 = this.nbt.getCompound("display");
                if (nbtCompound2.contains("color", 3)) {
                    if (tooltipFlag.isAdvanced()) {
                        list.add(I18n.translate("item.color", String.format("#%06X", nbtCompound2.getInt("color"))));
                    } else {
                        list.add(Formatting.ITALIC + I18n.translate("item.dyed"));
                    }
                }

                if (nbtCompound2.getType("Lore") == 9) {
                    NbtList nbtList2 = nbtCompound2.getList("Lore", 8);
                    if (!nbtList2.isEmpty()) {
                        for (int n = 0; n < nbtList2.size(); n++) {
                            list.add(Formatting.DARK_PURPLE + "" + Formatting.ITALIC + nbtList2.getString(n));
                        }
                    }
                }
            }
        }

        for (EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
            Multimap<String, AttributeModifier> multimap = this.getAttributeModifiers(equipmentSlot);
            if (!multimap.isEmpty() && (j & 2) == 0) {
                list.add("");
                list.add(I18n.translate("item.modifiers." + equipmentSlot.getKey()));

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
                    if (attributeModifier.getOperation() != 1 && attributeModifier.getOperation() != 2) {
                        f = d;
                    } else {
                        f = d * 100.0;
                    }

                    if (bl) {
                        list.add(
                            " "
                                + I18n.translate(
                                    "attribute.modifier.equals." + attributeModifier.getOperation(),
                                    MODIFIER_FORMAT.format(f),
                                    I18n.translate("attribute.name." + entry.getKey())
                                )
                        );
                    } else if (d > 0.0) {
                        list.add(
                            Formatting.BLUE
                                + " "
                                + I18n.translate(
                                    "attribute.modifier.plus." + attributeModifier.getOperation(),
                                    MODIFIER_FORMAT.format(f),
                                    I18n.translate("attribute.name." + entry.getKey())
                                )
                        );
                    } else if (d < 0.0) {
                        f *= -1.0;
                        list.add(
                            Formatting.RED
                                + " "
                                + I18n.translate(
                                    "attribute.modifier.take." + attributeModifier.getOperation(),
                                    MODIFIER_FORMAT.format(f),
                                    I18n.translate("attribute.name." + entry.getKey())
                                )
                        );
                    }
                }
            }
        }

        if (this.hasNbt() && this.getNbt().getBoolean("Unbreakable") && (j & 4) == 0) {
            list.add(Formatting.BLUE + I18n.translate("item.unbreakable"));
        }

        if (this.hasNbt() && this.nbt.contains("CanDestroy", 9) && (j & 8) == 0) {
            NbtList nbtList3 = this.nbt.getList("CanDestroy", 8);
            if (!nbtList3.isEmpty()) {
                list.add("");
                list.add(Formatting.GRAY + I18n.translate("item.canBreak"));

                for (int o = 0; o < nbtList3.size(); o++) {
                    Block block = Block.byKey(nbtList3.getString(o));
                    if (block != null) {
                        list.add(Formatting.DARK_GRAY + block.getName());
                    } else {
                        list.add(Formatting.DARK_GRAY + "missingno");
                    }
                }
            }
        }

        if (this.hasNbt() && this.nbt.contains("CanPlaceOn", 9) && (j & 16) == 0) {
            NbtList nbtList4 = this.nbt.getList("CanPlaceOn", 8);
            if (!nbtList4.isEmpty()) {
                list.add("");
                list.add(Formatting.GRAY + I18n.translate("item.canPlace"));

                for (int p = 0; p < nbtList4.size(); p++) {
                    Block block2 = Block.byKey(nbtList4.getString(p));
                    if (block2 != null) {
                        list.add(Formatting.DARK_GRAY + block2.getName());
                    } else {
                        list.add(Formatting.DARK_GRAY + "missingno");
                    }
                }
            }
        }

        if (tooltipFlag.isAdvanced()) {
            if (this.isDamaged()) {
                list.add(I18n.translate("item.durability", this.getMaxDamage() - this.getDamage(), this.getMaxDamage()));
            }

            list.add(Formatting.DARK_GRAY + Item.REGISTRY.getKey(this.item).toString());
            if (this.hasNbt()) {
                list.add(Formatting.DARK_GRAY + I18n.translate("item.nbt_tags", this.getNbt().getKeys().size()));
            }
        }

        return list;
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
        if (this.nbt == null) {
            this.setNbt(new NbtCompound());
        }

        if (!this.nbt.contains("ench", 9)) {
            this.nbt.put("ench", new NbtList());
        }

        NbtList nbtList = this.nbt.getList("ench", 10);
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putShort("id", (short)Enchantment.getId(enchantment));
        nbtCompound.putShort("lvl", (byte)i);
        nbtList.addElement(nbtCompound);
    }

    public boolean hasEnchantments() {
        return this.nbt != null && this.nbt.contains("ench", 9) ? !this.nbt.getList("ench", 10).isEmpty() : false;
    }

    public void addToNbt(String string, NbtElement nbtElement) {
        if (this.nbt == null) {
            this.setNbt(new NbtCompound());
        }

        this.nbt.put(string, nbtElement);
    }

    public boolean canUseOnBlockInAdventureMode() {
        return this.getItem().canUseOnBlockInAdventureMode();
    }

    public boolean isInItemFrame() {
        return this.itemFrame != null;
    }

    public void setItemFrame(ItemFrameEntity itemFrameEntity) {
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
        if (!this.hasNbt()) {
            this.nbt = new NbtCompound();
        }

        this.nbt.putInt("RepairCost", i);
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
        if (this.nbt == null) {
            this.nbt = new NbtCompound();
        }

        if (!this.nbt.contains("AttributeModifiers", 9)) {
            this.nbt.put("AttributeModifiers", new NbtList());
        }

        NbtList nbtList = this.nbt.getList("AttributeModifiers", 10);
        NbtCompound nbtCompound = EntityAttributes.toNbt(attributeModifier);
        nbtCompound.putString("AttributeName", string);
        if (equipmentSlot != null) {
            nbtCompound.putString("Slot", equipmentSlot.getKey());
        }

        nbtList.addElement(nbtCompound);
    }

    public Text getDisplayName() {
        LiteralText literalText = new LiteralText(this.getHoverName());
        if (this.hasCustomHoverName()) {
            literalText.getStyle().setItalic(true);
        }

        Text text = TextUtils.wrapInSquareBrackets(literalText);
        if (!this.cachedIsEmpty) {
            NbtCompound nbtCompound = this.writeNbt(new NbtCompound());
            text.getStyle().setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ITEM, new LiteralText(nbtCompound.toString())));
            text.getStyle().setColor(this.getRarity().formatting);
        }

        return text;
    }

    public boolean hasMineBlockOverride(Block block) {
        if (block == this.cachedMineBlockOverride) {
            return this.cachedMineBlockOverrideResult;
        }

        this.cachedMineBlockOverride = block;
        if (this.hasNbt() && this.nbt.contains("CanDestroy", 9)) {
            NbtList nbtList = this.nbt.getList("CanDestroy", 8);

            for (int i = 0; i < nbtList.size(); i++) {
                Block block2 = Block.byKey(nbtList.getString(i));
                if (block2 == block) {
                    this.cachedMineBlockOverrideResult = true;
                    return true;
                }
            }
        }

        this.cachedMineBlockOverrideResult = false;
        return false;
    }

    public boolean hasPlaceOnBlockOverride(Block block) {
        if (block == this.cachedPlaceOnBlockOverride) {
            return this.cachedPlaceOnBlockOverrideResult;
        }

        this.cachedPlaceOnBlockOverride = block;
        if (this.hasNbt() && this.nbt.contains("CanPlaceOn", 9)) {
            NbtList nbtList = this.nbt.getList("CanPlaceOn", 8);

            for (int i = 0; i < nbtList.size(); i++) {
                Block block2 = Block.byKey(nbtList.getString(i));
                if (block2 == block) {
                    this.cachedPlaceOnBlockOverrideResult = true;
                    return true;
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
}

