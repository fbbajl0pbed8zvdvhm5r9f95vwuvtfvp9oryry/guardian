package net.minecraft.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Texture;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.UnbreakingEnchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.stat.Stats;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.HoverEventAction;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Formatting;
import net.minecraft.util.Rarity;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

public final class ItemStack {
    public static final DecimalFormat MODIFIER_FORMAT = new DecimalFormat("#.###");
    public int count;
    public int pickupTick;
    private Item item;
    public NbtCompound nbt;
    private int damage;
    private ItemFrameEntity itemFrame;

    public ItemStack(Block var1) {
        this(var1, 1);
    }

    public ItemStack(Block var1, int var2) {
        this(var1, var2, 0);
    }

    public ItemStack(Block var1, int var2, int var3) {
        this(Item.fromBlock(var1), var2, var3);
    }

    public ItemStack(Item var1) {
        this(var1, 1);
    }

    public ItemStack(Item var1, int var2) {
        this(var1, var2, 0);
    }

    public ItemStack(Item var1, int var2, int var3) {
        this.item = var1;
        this.count = var2;
        this.damage = var3;
        if (this.damage < 0) {
            this.damage = 0;
        }
    }

    public static ItemStack fromNbt(NbtCompound var0) {
        ItemStack var1 = new ItemStack();
        var1.writeNbt(var0);
        return var1.getItem() != null ? var1 : null;
    }

    private ItemStack() {
    }

    public ItemStack split(int var1) {
        ItemStack var2 = new ItemStack(this.item, var1, this.damage);
        if (this.nbt != null) {
            var2.nbt = (NbtCompound)this.nbt.copy();
        }

        this.count -= var1;
        return var2;
    }

    public Item getItem() {
        return this.item;
    }

    @Environment(EnvType.CLIENT)
    public Texture method_5465() {
        return this.getItem().method_3378(this);
    }

    @Environment(EnvType.CLIENT)
    public int method_3429() {
        return this.getItem().method_5463();
    }

    public boolean method_3413(PlayerEntity var1, World var2, int var3, int var4, int var5, int var6, float var7, float var8, float var9) {
        boolean var10 = this.getItem().method_3355(this, var1, var2, var3, var4, var5, var6, var7, var8, var9);
        if (var10) {
            var1.incrementStat(Stats.USED[Item.getRawId(this.item)], 1);
        }

        return var10;
    }

    public float getMiningSpeedMultiplier(Block var1) {
        return this.getItem().getMiningSpeedMultiplier(this, var1);
    }

    public ItemStack onStartUse(World var1, PlayerEntity var2) {
        return this.getItem().onStartUse(this, var1, var2);
    }

    public ItemStack onFinishUse(World var1, PlayerEntity var2) {
        return this.getItem().onFinishUse(this, var1, var2);
    }

    public NbtCompound toNbt(NbtCompound var1) {
        var1.putShort("id", (short)Item.getRawId(this.item));
        var1.putByte("Count", (byte)this.count);
        var1.putShort("Damage", (short)this.damage);
        if (this.nbt != null) {
            var1.put("tag", this.nbt);
        }

        return var1;
    }

    public void writeNbt(NbtCompound var1) {
        this.item = Item.byRawId(var1.getShort("id"));
        this.count = var1.getByte("Count");
        this.damage = var1.getShort("Damage");
        if (this.damage < 0) {
            this.damage = 0;
        }

        if (var1.contains("tag", 10)) {
            this.nbt = var1.getCompound("tag");
        }
    }

    public int getMaxCount() {
        return this.getItem().getMaxCount();
    }

    public boolean isStackable() {
        return this.getMaxCount() > 1 && (!this.isDamageable() || !this.isDamaged());
    }

    public boolean isDamageable() {
        return this.item.getMaxDamage() <= 0 ? false : !this.hasNbt() || !this.getNbt().getBoolean("Unbreakable");
    }

    public boolean isUnbreakable() {
        return this.item.isUnbreakable();
    }

    public boolean isDamaged() {
        return this.isDamageable() && this.damage > 0;
    }

    public int getDamage() {
        return this.damage;
    }

    public int getData() {
        return this.damage;
    }

    public void setDamage(int var1) {
        this.damage = var1;
        if (this.damage < 0) {
            this.damage = 0;
        }
    }

    public int getMaxDamage() {
        return this.item.getMaxDamage();
    }

    public boolean damage(int var1, Random var2) {
        if (!this.isDamageable()) {
            return false;
        }

        if (var1 > 0) {
            int var3 = EnchantmentHelper.getLevel(Enchantment.UNBREAKING.id, this);
            int var4 = 0;

            for (int var5 = 0; var3 > 0 && var5 < var1; var5++) {
                if (UnbreakingEnchantment.shouldPreventDamage(this, var3, var2)) {
                    var4++;
                }
            }

            var1 -= var4;
            if (var1 <= 0) {
                return false;
            }
        }

        this.damage += var1;
        return this.damage > this.getMaxDamage();
    }

    public void damage(int var1, LivingEntity var2) {
        if (!(var2 instanceof PlayerEntity) || !((PlayerEntity)var2).abilities.creativeMode) {
            if (this.isDamageable()) {
                if (this.damage(var1, var2.getRandom())) {
                    var2.method_6111(this);
                    this.count--;
                    if (var2 instanceof PlayerEntity) {
                        PlayerEntity var3 = (PlayerEntity)var2;
                        var3.incrementStat(Stats.BROKEN[Item.getRawId(this.item)], 1);
                        if (this.count == 0 && this.getItem() instanceof BowItem) {
                            var3.removeSelectedSlotItem();
                        }
                    }

                    if (this.count < 0) {
                        this.count = 0;
                    }

                    this.damage = 0;
                }
            }
        }
    }

    public void onEntityHit(LivingEntity var1, PlayerEntity var2) {
        boolean var3 = this.item.onEntityHit(this, var1, var2);
        if (var3) {
            var2.incrementStat(Stats.USED[Item.getRawId(this.item)], 1);
        }
    }

    public void method_3417(World var1, Block var2, int var3, int var4, int var5, PlayerEntity var6) {
        boolean var7 = this.item.method_3356(this, var1, var2, var3, var4, var5, var6);
        if (var7) {
            var6.incrementStat(Stats.USED[Item.getRawId(this.item)], 1);
        }
    }

    public boolean isEffectiveOn(Block var1) {
        return this.item.isEffectiveOn(var1);
    }

    public boolean canUseOnEntity(PlayerEntity var1, LivingEntity var2) {
        return this.item.canUseOnEntity(this, var1, var2);
    }

    public ItemStack copy() {
        ItemStack var1 = new ItemStack(this.item, this.count, this.damage);
        if (this.nbt != null) {
            var1.nbt = (NbtCompound)this.nbt.copy();
        }

        return var1;
    }

    public static boolean equalsIgnoreDamage(ItemStack var0, ItemStack var1) {
        if (var0 == null && var1 == null) {
            return true;
        } else if (var0 == null || var1 == null) {
            return false;
        } else {
            return var0.nbt == null && var1.nbt != null ? false : var0.nbt == null || var0.nbt.equals(var1.nbt);
        }
    }

    public static boolean equalsAll(ItemStack var0, ItemStack var1) {
        if (var0 == null && var1 == null) {
            return true;
        } else {
            return var0 != null && var1 != null ? var0.equalsAll(var1) : false;
        }
    }

    private boolean equalsAll(ItemStack var1) {
        if (this.count != var1.count) {
            return false;
        } else if (this.item != var1.item) {
            return false;
        } else if (this.damage != var1.damage) {
            return false;
        } else {
            return this.nbt == null && var1.nbt != null ? false : this.nbt == null || this.nbt.equals(var1.nbt);
        }
    }

    public boolean equalsIgnoreNbt(ItemStack var1) {
        return this.item == var1.item && this.damage == var1.damage;
    }

    public String getTranslationKey() {
        return this.item.getTranslationKey(this);
    }

    public static ItemStack copyOf(ItemStack var0) {
        return var0 == null ? null : var0.copy();
    }

    @Override
    public String toString() {
        return this.count + "x" + this.item.getTranslationKey() + "@" + this.damage;
    }

    public void inventoryTick(World var1, Entity var2, int var3, boolean var4) {
        if (this.pickupTick > 0) {
            this.pickupTick--;
        }

        this.item.inventoryTick(this, var1, var2, var3, var4);
    }

    public void onCraft(World var1, PlayerEntity var2, int var3) {
        var2.incrementStat(Stats.CRAFTING_STATS[Item.getRawId(this.item)], var3);
        this.item.onCraft(this, var1, var2);
    }

    public int getMaxUseTime() {
        return this.getItem().getMaxUseTime(this);
    }

    public UseAction getUseAction() {
        return this.getItem().getUseAction(this);
    }

    public void onUseStopped(World var1, PlayerEntity var2, int var3) {
        this.getItem().onUseStopped(this, var1, var2, var3);
    }

    public boolean hasNbt() {
        return this.nbt != null;
    }

    public NbtCompound getNbt() {
        return this.nbt;
    }

    public NbtList getEnchantments() {
        return this.nbt == null ? null : this.nbt.getList("ench", 10);
    }

    public void setNbt(NbtCompound var1) {
        this.nbt = var1;
    }

    public String getCustomName() {
        String var1 = this.getItem().getDisplayName(this);
        if (this.nbt != null && this.nbt.contains("display", 10)) {
            NbtCompound var2 = this.nbt.getCompound("display");
            if (var2.contains("Name", 8)) {
                var1 = var2.getString("Name");
            }
        }

        return var1;
    }

    public ItemStack setCustomName(String var1) {
        if (this.nbt == null) {
            this.nbt = new NbtCompound();
        }

        if (!this.nbt.contains("display", 10)) {
            this.nbt.put("display", new NbtCompound());
        }

        this.nbt.getCompound("display").putString("Name", var1);
        return this;
    }

    public void removeCustomName() {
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

    public boolean hasCustomName() {
        if (this.nbt == null) {
            return false;
        } else {
            return !this.nbt.contains("display", 10) ? false : this.nbt.getCompound("display").contains("Name", 8);
        }
    }

    @Environment(EnvType.CLIENT)
    public List getTooltip(PlayerEntity var1, boolean var2) {
        ArrayList var3 = new ArrayList();
        Serializable var4 = this.getCustomName();
        if (this.hasCustomName()) {
            var4 = Formatting.ITALIC + var4 + Formatting.RESET;
        }

        if (var2) {
            String var5 = "";
            if (var4.length() > 0) {
                var4 = var4 + " (";
                var5 = ")";
            }

            int var6 = Item.getRawId(this.item);
            if (this.isUnbreakable()) {
                var4 = var4 + String.format("#%04d/%d%s", var6, this.damage, var5);
            } else {
                var4 = var4 + String.format("#%04d%s", var6, var5);
            }
        } else if (!this.hasCustomName() && this.item == Items.FILLED_MAP) {
            var4 = var4 + " #" + this.damage;
        }

        var3.add(var4);
        this.item.appendTooltip(this, var1, var3, var2);
        if (this.hasNbt()) {
            NbtList var13 = this.getEnchantments();
            if (var13 != null) {
                for (int var15 = 0; var15 < var13.size(); var15++) {
                    short var7 = var13.getCompound(var15).getShort("id");
                    short var8 = var13.getCompound(var15).getShort("lvl");
                    if (Enchantment.ALL_ENCHANTMENTS[var7] != null) {
                        var3.add(Enchantment.ALL_ENCHANTMENTS[var7].getTranslatedName(var8));
                    }
                }
            }

            if (this.nbt.contains("display", 10)) {
                NbtCompound var16 = this.nbt.getCompound("display");
                if (var16.contains("color", 3)) {
                    if (var2) {
                        var3.add("Color: #" + Integer.toHexString(var16.getInt("color")).toUpperCase());
                    } else {
                        var3.add(Formatting.ITALIC + CommonI18n.translate("item.dyed"));
                    }
                }

                if (var16.getType("Lore") == 9) {
                    NbtList var18 = var16.getList("Lore", 8);
                    if (var18.size() > 0) {
                        for (int var20 = 0; var20 < var18.size(); var20++) {
                            var3.add(Formatting.DARK_PURPLE + "" + Formatting.ITALIC + var18.getString(var20));
                        }
                    }
                }
            }
        }

        Multimap var14 = this.getAttributes();
        if (!var14.isEmpty()) {
            var3.add("");

            for (Entry var19 : var14.entries()) {
                AttributeModifier var21 = (AttributeModifier)var19.getValue();
                double var9 = var21.getAmount();
                if (var21.getId() == Item.ATTACK_DAMAGE_MODIFIER_UUID) {
                    var9 += EnchantmentHelper.getAttackDamage(this, EntityGroup.DEFAULT);
                }

                double var11;
                if (var21.getOperation() != 1 && var21.getOperation() != 2) {
                    var11 = var9;
                } else {
                    var11 = var9 * 100.0;
                }

                if (var9 > 0.0) {
                    var3.add(
                        Formatting.BLUE
                            + CommonI18n.translate(
                                "attribute.modifier.plus." + var21.getOperation(),
                                MODIFIER_FORMAT.format(var11),
                                CommonI18n.translate("attribute.name." + (String)var19.getKey())
                            )
                    );
                } else if (var9 < 0.0) {
                    var11 *= -1.0;
                    var3.add(
                        Formatting.RED
                            + CommonI18n.translate(
                                "attribute.modifier.take." + var21.getOperation(),
                                MODIFIER_FORMAT.format(var11),
                                CommonI18n.translate("attribute.name." + (String)var19.getKey())
                            )
                    );
                }
            }
        }

        if (this.hasNbt() && this.getNbt().getBoolean("Unbreakable")) {
            var3.add(Formatting.BLUE + CommonI18n.translate("item.unbreakable"));
        }

        if (var2 && this.isDamaged()) {
            var3.add("Durability: " + (this.getMaxDamage() - this.getDamage()) + " / " + this.getMaxDamage());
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
        var3.add(var4);
    }

    public boolean hasEnchantments() {
        return this.nbt != null && this.nbt.contains("ench", 9);
    }

    public void putSubNbt(String var1, NbtElement var2) {
        if (this.nbt == null) {
            this.setNbt(new NbtCompound());
        }

        this.nbt.put(var1, var2);
    }

    public boolean hasSubTypes() {
        return this.getItem().hasSubTypes();
    }

    public boolean isInItemFrame() {
        return this.itemFrame != null;
    }

    public void setInItemFrame(ItemFrameEntity var1) {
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

    public Multimap getAttributes() {
        Multimap var1;
        if (this.hasNbt() && this.nbt.contains("AttributeModifiers", 9)) {
            var1 = HashMultimap.create();
            NbtList var2 = this.nbt.getList("AttributeModifiers", 10);

            for (int var3 = 0; var3 < var2.size(); var3++) {
                NbtCompound var4 = var2.getCompound(var3);
                AttributeModifier var5 = EntityAttributes.fromNbt(var4);
                if (var5.getId().getLeastSignificantBits() != 0L && var5.getId().getMostSignificantBits() != 0L) {
                    var1.put(var4.getString("AttributeName"), var5);
                }
            }
        } else {
            var1 = this.getItem().getAttributeModifierMap();
        }

        return var1;
    }

    public void setItem(Item var1) {
        this.item = var1;
    }

    public Text toHoverableText() {
        Text var1 = new LiteralText("[").append(this.getCustomName()).append("]");
        if (this.item != null) {
            NbtCompound var2 = new NbtCompound();
            this.toNbt(var2);
            var1.getStyle().setHoverEvent(new HoverEvent(HoverEventAction.SHOW_ITEM, new LiteralText(var2.toString())));
            var1.getStyle().setFormatting(this.getRarity().formatting);
        }

        return var1;
    }
}

