package net.minecraft.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.UnbreakingEnchantment;
import net.minecraft.entity.Entity;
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
import net.minecraft.stat.Stats;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.HoverEvent__Action;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public final class ItemStack {
    public static final DecimalFormat MODIFIER_FORMAT = new DecimalFormat("#.###");
    public int size;
    public int popAnimationTime;
    private Item item;
    private NbtCompound nbt;
    private int metadata;
    private ItemFrameEntity itemFrame;
    private Block cachedMineBlockOverride = null;
    private boolean cachedMineBlockOverrideResult = false;
    private Block cachedPlaceOnBlockOverride = null;
    private boolean cachedPlaceOnBlockOverrideResult = false;

    public ItemStack(Block var1) {
        this(var1, 1);
    }

    public ItemStack(Block var1, int var2) {
        this(var1, var2, 0);
    }

    public ItemStack(Block var1, int var2, int var3) {
        this(Item.byBlock(var1), var2, var3);
    }

    public ItemStack(Item var1) {
        this(var1, 1);
    }

    public ItemStack(Item var1, int var2) {
        this(var1, var2, 0);
    }

    public ItemStack(Item var1, int var2, int var3) {
        this.item = var1;
        this.size = var2;
        this.metadata = var3;
        if (this.metadata < 0) {
            this.metadata = 0;
        }
    }

    public static ItemStack fromNbt(NbtCompound var0) {
        ItemStack var1 = new ItemStack();
        var1.readNbt(var0);
        return var1.getItem() != null ? var1 : null;
    }

    private ItemStack() {
    }

    public ItemStack split(int var1) {
        ItemStack var2 = new ItemStack(this.item, var1, this.metadata);
        if (this.nbt != null) {
            var2.nbt = (NbtCompound)this.nbt.copy();
        }

        this.size -= var1;
        return var2;
    }

    public Item getItem() {
        return this.item;
    }

    public boolean useOn(PlayerEntity var1, World var2, BlockPos var3, Direction var4, float var5, float var6, float var7) {
        boolean var8 = this.getItem().useOn(this, var1, var2, var3, var4, var5, var6, var7);
        if (var8) {
            var1.incrementStat(Stats.ITEMS_USED[Item.getId(this.item)]);
        }

        return var8;
    }

    public float getMiningSpeed(Block var1) {
        return this.getItem().getMiningSpeed(this, var1);
    }

    public ItemStack startUsing(World var1, PlayerEntity var2) {
        return this.getItem().startUsing(this, var1, var2);
    }

    public ItemStack finishUsing(World var1, PlayerEntity var2) {
        return this.getItem().finishUsing(this, var1, var2);
    }

    public NbtCompound writeNbt(NbtCompound var1) {
        Identifier var2 = (Identifier)Item.REGISTRY.getKey(this.item);
        var1.putString("id", var2 == null ? "minecraft:air" : var2.toString());
        var1.putByte("Count", (byte)this.size);
        var1.putShort("Damage", (short)this.metadata);
        if (this.nbt != null) {
            var1.put("tag", this.nbt);
        }

        return var1;
    }

    public void readNbt(NbtCompound var1) {
        if (var1.contains("id", 8)) {
            this.item = Item.byKey(var1.getString("id"));
        } else {
            this.item = Item.byId(var1.getShort("id"));
        }

        this.size = var1.getByte("Count");
        this.metadata = var1.getShort("Damage");
        if (this.metadata < 0) {
            this.metadata = 0;
        }

        if (var1.contains("tag", 10)) {
            this.nbt = var1.getCompound("tag");
            if (this.item != null) {
                this.item.validateNbt(this.nbt);
            }
        }
    }

    public int getMaxSize() {
        return this.getItem().getMaxStackSize();
    }

    public boolean isStackable() {
        return this.getMaxSize() > 1 && (!this.isDamageable() || !this.isDamaged());
    }

    public boolean isDamageable() {
        if (this.item == null) {
            return false;
        } else {
            return this.item.getMaxDamage() <= 0 ? false : !this.hasNbt() || !this.getNbt().getBoolean("Unbreakable");
        }
    }

    public boolean hasCustomData() {
        return this.item.hasCustomData();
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

    public void setDamage(int var1) {
        this.metadata = var1;
        if (this.metadata < 0) {
            this.metadata = 0;
        }
    }

    public int getMaxDamage() {
        return this.item.getMaxDamage();
    }

    public boolean takeDamage(int var1, Random var2) {
        if (!this.isDamageable()) {
            return false;
        }

        if (var1 > 0) {
            int var3 = EnchantmentHelper.getLevel(Enchantment.UNBREAKING.id, this);
            int var4 = 0;

            for (int var5 = 0; var3 > 0 && var5 < var1; var5++) {
                if (UnbreakingEnchantment.shouldReduceDamage(this, var3, var2)) {
                    var4++;
                }
            }

            var1 -= var4;
            if (var1 <= 0) {
                return false;
            }
        }

        this.metadata += var1;
        return this.metadata > this.getMaxDamage();
    }

    public void takeDamageAndBreak(int var1, LivingEntity var2) {
        if (!(var2 instanceof PlayerEntity) || !((PlayerEntity)var2).abilities.creativeMode) {
            if (this.isDamageable()) {
                if (this.takeDamage(var1, var2.getRandom())) {
                    var2.onBrokenItem(this);
                    this.size--;
                    if (var2 instanceof PlayerEntity) {
                        PlayerEntity var3 = (PlayerEntity)var2;
                        var3.incrementStat(Stats.ITEMS_BROKEN[Item.getId(this.item)]);
                        if (this.size == 0 && this.getItem() instanceof BowItem) {
                            var3.clearItemInHand();
                        }
                    }

                    if (this.size < 0) {
                        this.size = 0;
                    }

                    this.metadata = 0;
                }
            }
        }
    }

    public void attack(LivingEntity var1, PlayerEntity var2) {
        boolean var3 = this.item.attack(this, var1, var2);
        if (var3) {
            var2.incrementStat(Stats.ITEMS_USED[Item.getId(this.item)]);
        }
    }

    public void mineBlock(World var1, Block var2, BlockPos var3, PlayerEntity var4) {
        boolean var5 = this.item.mineBlock(this, var1, var2, var3, var4);
        if (var5) {
            var4.incrementStat(Stats.ITEMS_USED[Item.getId(this.item)]);
        }
    }

    public boolean canMineBlock(Block var1) {
        return this.item.canMineBlock(var1);
    }

    public boolean interact(PlayerEntity var1, LivingEntity var2) {
        return this.item.interact(this, var1, var2);
    }

    public ItemStack copy() {
        ItemStack var1 = new ItemStack(this.item, this.size, this.metadata);
        if (this.nbt != null) {
            var1.nbt = (NbtCompound)this.nbt.copy();
        }

        return var1;
    }

    public static boolean matchesNbt(ItemStack var0, ItemStack var1) {
        if (var0 == null && var1 == null) {
            return true;
        } else if (var0 == null || var1 == null) {
            return false;
        } else {
            return var0.nbt == null && var1.nbt != null ? false : var0.nbt == null || var0.nbt.equals(var1.nbt);
        }
    }

    public static boolean matches(ItemStack var0, ItemStack var1) {
        if (var0 == null && var1 == null) {
            return true;
        } else {
            return var0 != null && var1 != null ? var0.matches(var1) : false;
        }
    }

    private boolean matches(ItemStack var1) {
        if (this.size != var1.size) {
            return false;
        } else if (this.item != var1.item) {
            return false;
        } else if (this.metadata != var1.metadata) {
            return false;
        } else {
            return this.nbt == null && var1.nbt != null ? false : this.nbt == null || this.nbt.equals(var1.nbt);
        }
    }

    public static boolean matchesItem(ItemStack var0, ItemStack var1) {
        if (var0 == null && var1 == null) {
            return true;
        } else {
            return var0 != null && var1 != null ? var0.matchesItem(var1) : false;
        }
    }

    public boolean matchesItem(ItemStack var1) {
        return var1 != null && this.item == var1.item && this.metadata == var1.metadata;
    }

    public String getTranslationKey() {
        return this.item.getTranslationKey(this);
    }

    public static ItemStack copyOf(ItemStack var0) {
        return var0 == null ? null : var0.copy();
    }

    @Override
    public String toString() {
        return this.size + "x" + this.item.getTranslationKey() + "@" + this.metadata;
    }

    public void tick(World var1, Entity var2, int var3, boolean var4) {
        if (this.popAnimationTime > 0) {
            this.popAnimationTime--;
        }

        this.item.tick(this, var1, var2, var3, var4);
    }

    public void onResult(World var1, PlayerEntity var2, int var3) {
        var2.incrementStat(Stats.ITEMS_CRAFTED[Item.getId(this.item)], var3);
        this.item.onResult(this, var1, var2);
    }

    @Environment(EnvType.CLIENT)
    public boolean isEqualForHoldAnimation(ItemStack var1) {
        return this.matches(var1);
    }

    public int getUseDuration() {
        return this.getItem().getUseDuration(this);
    }

    public UseAction getUseAction() {
        return this.getItem().getUseAction(this);
    }

    public void stopUsing(World var1, PlayerEntity var2, int var3) {
        this.getItem().stopUsing(this, var1, var2, var3);
    }

    public boolean hasNbt() {
        return this.nbt != null;
    }

    public NbtCompound getNbt() {
        return this.nbt;
    }

    public NbtCompound getNbt(String var1, boolean var2) {
        if (this.nbt != null && this.nbt.contains(var1, 10)) {
            return this.nbt.getCompound(var1);
        } else if (var2) {
            NbtCompound var3 = new NbtCompound();
            this.addToNbt(var1, var3);
            return var3;
        } else {
            return null;
        }
    }

    public NbtList getEnchantments() {
        return this.nbt == null ? null : this.nbt.getList("ench", 10);
    }

    public void setNbt(NbtCompound var1) {
        this.nbt = var1;
    }

    public String getHoverName() {
        String var1 = this.getItem().getName(this);
        if (this.nbt != null && this.nbt.contains("display", 10)) {
            NbtCompound var2 = this.nbt.getCompound("display");
            if (var2.contains("Name", 8)) {
                var1 = var2.getString("Name");
            }
        }

        return var1;
    }

    public ItemStack setHoverName(String var1) {
        if (this.nbt == null) {
            this.nbt = new NbtCompound();
        }

        if (!this.nbt.contains("display", 10)) {
            this.nbt.put("display", new NbtCompound());
        }

        this.nbt.getCompound("display").putString("Name", var1);
        return this;
    }

    public void resetHoverName() {
        if (this.nbt != null) {
            if (this.nbt.contains("display", 10)) {
                NbtCompound var1 = this.nbt.getCompound("display");
                var1.remove("Name");
                if (var1.isEmpty()) {
                    this.nbt.remove("display");
                    if (this.nbt.isEmpty()) {
                        this.setNbt(null);
                    }
                }
            }
        }
    }

    public boolean hasCustomHoverName() {
        if (this.nbt == null) {
            return false;
        } else {
            return !this.nbt.contains("display", 10) ? false : this.nbt.getCompound("display").contains("Name", 8);
        }
    }

    @Environment(EnvType.CLIENT)
    public List getTooltip(PlayerEntity var1, boolean var2) {
        ArrayList var3 = Lists.newArrayList();
        String var4 = this.getHoverName();
        if (this.hasCustomHoverName()) {
            var4 = Formatting.ITALIC + var4;
        }

        var4 = var4 + Formatting.RESET;
        if (var2) {
            String var5 = "";
            if (var4.length() > 0) {
                var4 = var4 + " (";
                var5 = ")";
            }

            int var6 = Item.getId(this.item);
            if (this.hasCustomData()) {
                var4 = var4 + String.format("#%04d/%d%s", var6, this.metadata, var5);
            } else {
                var4 = var4 + String.format("#%04d%s", var6, var5);
            }
        } else if (!this.hasCustomHoverName() && this.item == Items.FILLED_MAP) {
            var4 = var4 + " #" + this.metadata;
        }

        var3.add(var4);
        int var15 = 0;
        if (this.hasNbt() && this.nbt.contains("HideFlags", 99)) {
            var15 = this.nbt.getInt("HideFlags");
        }

        if ((var15 & 32) == 0) {
            this.item.addHoverText(this, var1, var3, var2);
        }

        if (this.hasNbt()) {
            if ((var15 & 1) == 0) {
                NbtList var16 = this.getEnchantments();
                if (var16 != null) {
                    for (int var7 = 0; var7 < var16.size(); var7++) {
                        short var8 = var16.getCompound(var7).getShort("id");
                        short var9 = var16.getCompound(var7).getShort("lvl");
                        if (Enchantment.byId(var8) != null) {
                            var3.add(Enchantment.byId(var8).getName(var9));
                        }
                    }
                }
            }

            if (this.nbt.contains("display", 10)) {
                NbtCompound var17 = this.nbt.getCompound("display");
                if (var17.contains("color", 3)) {
                    if (var2) {
                        var3.add("Color: #" + Integer.toHexString(var17.getInt("color")).toUpperCase());
                    } else {
                        var3.add(Formatting.ITALIC + I18n.translate("item.dyed"));
                    }
                }

                if (var17.getType("Lore") == 9) {
                    NbtList var19 = var17.getList("Lore", 8);
                    if (var19.size() > 0) {
                        for (int var23 = 0; var23 < var19.size(); var23++) {
                            var3.add(Formatting.DARK_PURPLE + "" + Formatting.ITALIC + var19.getString(var23));
                        }
                    }
                }
            }
        }

        Multimap var18 = this.getAttributeModifiers();
        if (!var18.isEmpty() && (var15 & 2) == 0) {
            var3.add("");

            for (Entry var24 : var18.entries()) {
                AttributeModifier var27 = (AttributeModifier)var24.getValue();
                double var10 = var27.get();
                if (var27.getId() == Item.ATTACK_DAMAGE_MODIFIER_UUID) {
                    var10 += EnchantmentHelper.modifyDamage(this, MobType.UNDEFINED);
                }

                double var12;
                if (var27.getOperation() != 1 && var27.getOperation() != 2) {
                    var12 = var10;
                } else {
                    var12 = var10 * 100.0;
                }

                if (var10 > 0.0) {
                    var3.add(
                        Formatting.BLUE
                            + I18n.translate(
                                "attribute.modifier.plus." + var27.getOperation(),
                                MODIFIER_FORMAT.format(var12),
                                I18n.translate("attribute.name." + (String)var24.getKey())
                            )
                    );
                } else if (var10 < 0.0) {
                    var12 *= -1.0;
                    var3.add(
                        Formatting.RED
                            + I18n.translate(
                                "attribute.modifier.take." + var27.getOperation(),
                                MODIFIER_FORMAT.format(var12),
                                I18n.translate("attribute.name." + (String)var24.getKey())
                            )
                    );
                }
            }
        }

        if (this.hasNbt() && this.getNbt().getBoolean("Unbreakable") && (var15 & 4) == 0) {
            var3.add(Formatting.BLUE + I18n.translate("item.unbreakable"));
        }

        if (this.hasNbt() && this.nbt.contains("CanDestroy", 9) && (var15 & 8) == 0) {
            NbtList var21 = this.nbt.getList("CanDestroy", 8);
            if (var21.size() > 0) {
                var3.add("");
                var3.add(Formatting.GRAY + I18n.translate("item.canBreak"));

                for (int var25 = 0; var25 < var21.size(); var25++) {
                    Block var28 = Block.byKey(var21.getString(var25));
                    if (var28 != null) {
                        var3.add(Formatting.DARK_GRAY + var28.getName());
                    } else {
                        var3.add(Formatting.DARK_GRAY + "missingno");
                    }
                }
            }
        }

        if (this.hasNbt() && this.nbt.contains("CanPlaceOn", 9) && (var15 & 16) == 0) {
            NbtList var22 = this.nbt.getList("CanPlaceOn", 8);
            if (var22.size() > 0) {
                var3.add("");
                var3.add(Formatting.GRAY + I18n.translate("item.canPlace"));

                for (int var26 = 0; var26 < var22.size(); var26++) {
                    Block var29 = Block.byKey(var22.getString(var26));
                    if (var29 != null) {
                        var3.add(Formatting.DARK_GRAY + var29.getName());
                    } else {
                        var3.add(Formatting.DARK_GRAY + "missingno");
                    }
                }
            }
        }

        if (var2) {
            if (this.isDamaged()) {
                var3.add("Durability: " + (this.getMaxDamage() - this.getDamage()) + " / " + this.getMaxDamage());
            }

            var3.add(Formatting.DARK_GRAY + ((Identifier)Item.REGISTRY.getKey(this.item)).toString());
            if (this.hasNbt()) {
                var3.add(Formatting.DARK_GRAY + "NBT: " + this.getNbt().getKeys().size() + " tag(s)");
            }
        }

        return var3;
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

    public void addEnchantment(Enchantment var1, int var2) {
        if (this.nbt == null) {
            this.setNbt(new NbtCompound());
        }

        if (!this.nbt.contains("ench", 9)) {
            this.nbt.put("ench", new NbtList());
        }

        NbtList var3 = this.nbt.getList("ench", 10);
        NbtCompound var4 = new NbtCompound();
        var4.putShort("id", (short)var1.id);
        var4.putShort("lvl", (byte)var2);
        var3.addElement(var4);
    }

    public boolean hasEnchantments() {
        return this.nbt != null && this.nbt.contains("ench", 9);
    }

    public void addToNbt(String var1, NbtElement var2) {
        if (this.nbt == null) {
            this.setNbt(new NbtCompound());
        }

        this.nbt.put(var1, var2);
    }

    public boolean canUseOnBlockInAdventureMode() {
        return this.getItem().canUseOnBlockInAdventureMode();
    }

    public boolean isInItemFrame() {
        return this.itemFrame != null;
    }

    public void setItemFrame(ItemFrameEntity var1) {
        this.itemFrame = var1;
    }

    public ItemFrameEntity getItemFrame() {
        return this.itemFrame;
    }

    public int getRepairCost() {
        return this.hasNbt() && this.nbt.contains("RepairCost", 3) ? this.nbt.getInt("RepairCost") : 0;
    }

    public void setRepairCost(int var1) {
        if (!this.hasNbt()) {
            this.nbt = new NbtCompound();
        }

        this.nbt.putInt("RepairCost", var1);
    }

    public Multimap getAttributeModifiers() {
        Multimap var1;
        if (this.hasNbt() && this.nbt.contains("AttributeModifiers", 9)) {
            var1 = HashMultimap.create();
            NbtList var2 = this.nbt.getList("AttributeModifiers", 10);

            for (int var3 = 0; var3 < var2.size(); var3++) {
                NbtCompound var4 = var2.getCompound(var3);
                AttributeModifier var5 = EntityAttributes.fromNbt(var4);
                if (var5 != null && var5.getId().getLeastSignificantBits() != 0L && var5.getId().getMostSignificantBits() != 0L) {
                    var1.put(var4.getString("AttributeName"), var5);
                }
            }
        } else {
            var1 = this.getItem().getDefaultAttributeModifiers();
        }

        return var1;
    }

    public void setItem(Item var1) {
        this.item = var1;
    }

    public Text getDisplayName() {
        LiteralText var1 = new LiteralText(this.getHoverName());
        if (this.hasCustomHoverName()) {
            var1.getStyle().setItalic(true);
        }

        Text var2 = new LiteralText("[").append(var1).append("]");
        if (this.item != null) {
            NbtCompound var3 = new NbtCompound();
            this.writeNbt(var3);
            var2.getStyle().setHoverEvent(new HoverEvent(HoverEvent__Action.SHOW_ITEM, new LiteralText(var3.toString())));
            var2.getStyle().setColor(this.getRarity().formatting);
        }

        return var2;
    }

    public boolean hasMineBlockOverride(Block var1) {
        if (var1 == this.cachedMineBlockOverride) {
            return this.cachedMineBlockOverrideResult;
        }

        this.cachedMineBlockOverride = var1;
        if (this.hasNbt() && this.nbt.contains("CanDestroy", 9)) {
            NbtList var2 = this.nbt.getList("CanDestroy", 8);

            for (int var3 = 0; var3 < var2.size(); var3++) {
                Block var4 = Block.byKey(var2.getString(var3));
                if (var4 == var1) {
                    this.cachedMineBlockOverrideResult = true;
                    return true;
                }
            }
        }

        this.cachedMineBlockOverrideResult = false;
        return false;
    }

    public boolean hasPlaceOnBlockOverride(Block var1) {
        if (var1 == this.cachedPlaceOnBlockOverride) {
            return this.cachedPlaceOnBlockOverrideResult;
        }

        this.cachedPlaceOnBlockOverride = var1;
        if (this.hasNbt() && this.nbt.contains("CanPlaceOn", 9)) {
            NbtList var2 = this.nbt.getList("CanPlaceOn", 8);

            for (int var3 = 0; var3 < var2.size(); var3++) {
                Block var4 = Block.byKey(var2.getString(var3));
                if (var4 == var1) {
                    this.cachedPlaceOnBlockOverrideResult = true;
                    return true;
                }
            }
        }

        this.cachedPlaceOnBlockOverrideResult = false;
        return false;
    }
}

