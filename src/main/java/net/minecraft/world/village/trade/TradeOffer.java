package net.minecraft.world.village.trade;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.math.MathHelper;

public class TradeOffer {
    private final ItemStack primaryPayment;
    private final ItemStack secondaryPayment;
    private final ItemStack result;
    private int uses;
    private final int maxUses;
    private boolean rewardXp = true;
    private int f_9050315;
    private int f_7884953;
    private float f_5464698;
    private int f_6226296 = 1;

    public TradeOffer(NbtCompound nbtCompound) {
        this.primaryPayment = ItemStack.fromNbt(nbtCompound.getCompound("buy"));
        this.secondaryPayment = ItemStack.fromNbt(nbtCompound.getCompound("buyB"));
        this.result = ItemStack.fromNbt(nbtCompound.getCompound("sell"));
        this.uses = nbtCompound.getInt("uses");
        if (nbtCompound.contains("maxUses", 99)) {
            this.maxUses = nbtCompound.getInt("maxUses");
        } else {
            this.maxUses = 4;
        }

        if (nbtCompound.contains("rewardExp", 1)) {
            this.rewardXp = nbtCompound.getBoolean("rewardExp");
        }

        if (nbtCompound.contains("xp", 3)) {
            this.f_6226296 = nbtCompound.getInt("xp");
        }

        if (nbtCompound.contains("priceMultiplier", 5)) {
            this.f_5464698 = nbtCompound.getFloat("priceMultiplier");
        }

        this.f_9050315 = nbtCompound.getInt("specialPrice");
        this.f_7884953 = nbtCompound.getInt("demand");
    }

    public TradeOffer(ItemStack itemStack, ItemStack itemStack2, int i, int j, float f) {
        this(itemStack, ItemStack.EMPTY, itemStack2, i, j, f);
    }

    public TradeOffer(ItemStack itemStack, ItemStack itemStack2, ItemStack itemStack3, int i, int j, float f) {
        this(itemStack, itemStack2, itemStack3, 0, i, j, f);
    }

    public TradeOffer(ItemStack itemStack, ItemStack itemStack2, ItemStack itemStack3, int i, int j, int k, float f) {
        this(itemStack, itemStack2, itemStack3, i, j, k, f, 0);
    }

    public TradeOffer(ItemStack itemStack, ItemStack itemStack2, ItemStack itemStack3, int i, int j, int k, float f, int l) {
        this.primaryPayment = itemStack;
        this.secondaryPayment = itemStack2;
        this.result = itemStack3;
        this.uses = i;
        this.maxUses = j;
        this.f_6226296 = k;
        this.f_5464698 = f;
        this.f_7884953 = l;
    }

    public ItemStack getPrimaryPayment() {
        return this.primaryPayment;
    }

    public ItemStack m_3311100() {
        int i = this.primaryPayment.getSize();
        ItemStack itemStack = this.primaryPayment.copy();
        int j = Math.max(0, MathHelper.floor(i * this.f_7884953 * this.f_5464698));
        itemStack.setSize(MathHelper.clamp(i + j + this.f_9050315, 1, this.primaryPayment.getItem().getMaxStackSize()));
        return itemStack;
    }

    public ItemStack getSecondaryPayment() {
        return this.secondaryPayment;
    }

    public ItemStack getResult() {
        return this.result;
    }

    public void m_0791875() {
        this.f_7884953 = this.f_7884953 + this.uses - (this.maxUses - this.uses);
    }

    public ItemStack m_6715993() {
        return this.result.copy();
    }

    public int getUses() {
        return this.uses;
    }

    public void m_2240940() {
        this.uses = 0;
    }

    public int getMaxUses() {
        return this.maxUses;
    }

    public void use() {
        this.uses++;
    }

    public int m_0401542() {
        return this.f_7884953;
    }

    public void increaseMaxUses(int i) {
        this.f_9050315 += i;
    }

    public void m_6511860() {
        this.f_9050315 = 0;
    }

    public int m_3265025() {
        return this.f_9050315;
    }

    public void m_8182475(int i) {
        this.f_9050315 = i;
    }

    public float m_1473539() {
        return this.f_5464698;
    }

    public int m_6154218() {
        return this.f_6226296;
    }

    public boolean isDisabled() {
        return this.uses >= this.maxUses;
    }

    public void clearUses() {
        this.uses = this.maxUses;
    }

    public boolean rewardXp() {
        return this.rewardXp;
    }

    public NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.put("buy", this.primaryPayment.writeNbt(new NbtCompound()));
        nbtCompound.put("sell", this.result.writeNbt(new NbtCompound()));
        nbtCompound.put("buyB", this.secondaryPayment.writeNbt(new NbtCompound()));
        nbtCompound.putInt("uses", this.uses);
        nbtCompound.putInt("maxUses", this.maxUses);
        nbtCompound.putBoolean("rewardExp", this.rewardXp);
        nbtCompound.putInt("xp", this.f_6226296);
        nbtCompound.putFloat("priceMultiplier", this.f_5464698);
        nbtCompound.putInt("specialPrice", this.f_9050315);
        nbtCompound.putInt("demand", this.f_7884953);
        return nbtCompound;
    }

    public boolean m_9583738(ItemStack itemStack, ItemStack itemStack2) {
        return this.m_7264240(itemStack, this.m_3311100())
            && itemStack.getSize() >= this.m_3311100().getSize()
            && this.m_7264240(itemStack2, this.secondaryPayment)
            && itemStack2.getSize() >= this.secondaryPayment.getSize();
    }

    private boolean m_7264240(ItemStack itemStack, ItemStack itemStack2) {
        if (itemStack2.isEmpty() && itemStack.isEmpty()) {
            return true;
        }

        ItemStack itemStack3 = itemStack.copy();
        if (itemStack3.getItem().isDamageable()) {
            itemStack3.setDamage(itemStack3.getDamage());
        }

        return ItemStack.matchesItem(itemStack3, itemStack2)
            && (!itemStack2.hasNbt() || itemStack3.hasNbt() && NbtUtils.matches(itemStack2.getNbt(), itemStack3.getNbt(), false));
    }

    public boolean m_5704327(ItemStack itemStack, ItemStack itemStack2) {
        if (!this.m_9583738(itemStack, itemStack2)) {
            return false;
        }

        itemStack.decrease(this.m_3311100().getSize());
        if (!this.getSecondaryPayment().isEmpty()) {
            itemStack2.decrease(this.getSecondaryPayment().getSize());
        }

        return true;
    }
}

