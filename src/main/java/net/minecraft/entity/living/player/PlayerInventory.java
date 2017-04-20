package net.minecraft.entity.living.player;

import java.util.Arrays;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.packet.s2c.play.InventoryMenuSlotContentS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.crash.CrashReportDetail;
import net.minecraft.world.World;

public class PlayerInventory implements Inventory {
    public final DefaultedList<ItemStack> items = DefaultedList.of(36, ItemStack.EMPTY);
    public final DefaultedList<ItemStack> armor = DefaultedList.of(4, ItemStack.EMPTY);
    public final DefaultedList<ItemStack> offhand = DefaultedList.of(1, ItemStack.EMPTY);
    private final List<DefaultedList<ItemStack>> compartments = Arrays.asList(this.items, this.armor, this.offhand);
    public int selectedSlot;
    public PlayerEntity player;
    private ItemStack cursorItem = ItemStack.EMPTY;
    public boolean dirty;

    public PlayerInventory(PlayerEntity playerEntity) {
        this.player = playerEntity;
    }

    public ItemStack getSelectedItem() {
        return isValidSlot(this.selectedSlot) ? this.items.get(this.selectedSlot) : ItemStack.EMPTY;
    }

    public static int getHotbarSize() {
        return 9;
    }

    private boolean canCombineItems(ItemStack itemStack, ItemStack itemStack2) {
        return !itemStack.isEmpty()
            && this.areItemsTheSame(itemStack, itemStack2)
            && itemStack.isStackable()
            && itemStack.getSize() < itemStack.getMaxSize()
            && itemStack.getSize() < this.getMaxStackSize();
    }

    private boolean areItemsTheSame(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack.getItem() == itemStack2.getItem()
            && (!itemStack.hasCustomData() || itemStack.getMetadata() == itemStack2.getMetadata())
            && ItemStack.matchesNbt(itemStack, itemStack2);
    }

    public int getEmptySlot() {
        for (int i = 0; i < this.items.size(); i++) {
            if (this.items.get(i).isEmpty()) {
                return i;
            }
        }

        return -1;
    }

    @Environment(EnvType.CLIENT)
    public void selectSlot(ItemStack itemStack) {
        int i = this.getSlot(itemStack);
        if (isValidSlot(i)) {
            this.selectedSlot = i;
        } else {
            if (i == -1) {
                this.selectedSlot = this.getSwappableHotbarSlot();
                if (!this.items.get(this.selectedSlot).isEmpty()) {
                    int j = this.getEmptySlot();
                    if (j != -1) {
                        this.items.set(j, this.items.get(this.selectedSlot));
                    }
                }

                this.items.set(this.selectedSlot, itemStack);
            } else {
                this.swapSlotWithHotbar(i);
            }
        }
    }

    public void swapSlotWithHotbar(int i) {
        this.selectedSlot = this.getSwappableHotbarSlot();
        ItemStack itemStack = this.items.get(this.selectedSlot);
        this.items.set(this.selectedSlot, this.items.get(i));
        this.items.set(i, itemStack);
    }

    public static boolean isValidSlot(int i) {
        return i >= 0 && i < 9;
    }

    @Environment(EnvType.CLIENT)
    public int getSlot(ItemStack itemStack) {
        for (int i = 0; i < this.items.size(); i++) {
            if (!this.items.get(i).isEmpty() && this.areItemsTheSame(itemStack, this.items.get(i))) {
                return i;
            }
        }

        return -1;
    }

    public int getSwappableHotbarSlot() {
        for (int i = 0; i < 9; i++) {
            int j = (this.selectedSlot + i) % 9;
            if (this.items.get(j).isEmpty()) {
                return j;
            }
        }

        for (int k = 0; k < 9; k++) {
            int l = (this.selectedSlot + k) % 9;
            if (!this.items.get(l).hasEnchantments()) {
                return l;
            }
        }

        return this.selectedSlot;
    }

    public int removeAll(@Nullable Item item, int i, int j, @Nullable NbtCompound nbtCompound) {
        int k = 0;

        for (int l = 0; l < this.getSize(); l++) {
            ItemStack itemStack = this.getItem(l);
            if (!itemStack.isEmpty()
                && (item == null || itemStack.getItem() == item)
                && (i <= -1 || itemStack.getMetadata() == i)
                && (nbtCompound == null || NbtUtils.matches(nbtCompound, itemStack.getNbt(), true))) {
                int m = j <= 0 ? itemStack.getSize() : Math.min(j - k, itemStack.getSize());
                k += m;
                if (j != 0) {
                    itemStack.decrease(m);
                    if (itemStack.isEmpty()) {
                        this.setItem(l, ItemStack.EMPTY);
                    }

                    if (j > 0 && k >= j) {
                        return k;
                    }
                }
            }
        }

        if (!this.cursorItem.isEmpty()) {
            if (item != null && this.cursorItem.getItem() != item) {
                return k;
            }

            if (i > -1 && this.cursorItem.getMetadata() != i) {
                return k;
            }

            if (nbtCompound != null && !NbtUtils.matches(nbtCompound, this.cursorItem.getNbt(), true)) {
                return k;
            }

            int n = j <= 0 ? this.cursorItem.getSize() : Math.min(j - k, this.cursorItem.getSize());
            k += n;
            if (j != 0) {
                this.cursorItem.decrease(n);
                if (this.cursorItem.isEmpty()) {
                    this.cursorItem = ItemStack.EMPTY;
                }

                if (j > 0 && k >= j) {
                    return k;
                }
            }
        }

        return k;
    }

    @Environment(EnvType.CLIENT)
    public void scrollInHotbar(int i) {
        if (i > 0) {
            i = 1;
        }

        if (i < 0) {
            i = -1;
        }

        this.selectedSlot -= i;

        while (this.selectedSlot < 0) {
            this.selectedSlot += 9;
        }

        while (this.selectedSlot >= 9) {
            this.selectedSlot -= 9;
        }
    }

    private int addItemStack(ItemStack itemStack) {
        int i = this.getSlotWithSpace(itemStack);
        if (i == -1) {
            i = this.getEmptySlot();
        }

        return i == -1 ? itemStack.getSize() : this.addItemStack(i, itemStack);
    }

    private int addItemStack(int i, ItemStack itemStack) {
        Item item = itemStack.getItem();
        int j = itemStack.getSize();
        ItemStack itemStack2 = this.getItem(i);
        if (itemStack2.isEmpty()) {
            itemStack2 = new ItemStack(item, 0, itemStack.getMetadata());
            if (itemStack.hasNbt()) {
                itemStack2.setNbt(itemStack.getNbt().copy());
            }

            this.setItem(i, itemStack2);
        }

        int k = j;
        if (k > itemStack2.getMaxSize() - itemStack2.getSize()) {
            k = itemStack2.getMaxSize() - itemStack2.getSize();
        }

        if (k > this.getMaxStackSize() - itemStack2.getSize()) {
            k = this.getMaxStackSize() - itemStack2.getSize();
        }

        if (k == 0) {
            return j;
        }

        j -= k;
        itemStack2.increase(k);
        itemStack2.setPopAnimationTime(5);
        return j;
    }

    public int getSlotWithSpace(ItemStack itemStack) {
        if (this.canCombineItems(this.getItem(this.selectedSlot), itemStack)) {
            return this.selectedSlot;
        }

        if (this.canCombineItems(this.getItem(40), itemStack)) {
            return 40;
        }

        for (int i = 0; i < this.items.size(); i++) {
            if (this.canCombineItems(this.items.get(i), itemStack)) {
                return i;
            }
        }

        return -1;
    }

    public void tick() {
        for (DefaultedList<ItemStack> defaultedList : this.compartments) {
            for (int i = 0; i < defaultedList.size(); i++) {
                if (!defaultedList.get(i).isEmpty()) {
                    defaultedList.get(i).tick(this.player.world, this.player, i, this.selectedSlot == i);
                }
            }
        }
    }

    public boolean addItem(ItemStack itemStack) {
        return this.addItem(-1, itemStack);
    }

    public boolean addItem(int i, final ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return false;
        }

        try {
            if (itemStack.isDamaged()) {
                if (i == -1) {
                    i = this.getEmptySlot();
                }

                if (i >= 0) {
                    this.items.set(i, itemStack.copy());
                    this.items.get(i).setPopAnimationTime(5);
                    itemStack.setSize(0);
                    return true;
                } else if (this.player.abilities.creativeMode) {
                    itemStack.setSize(0);
                    return true;
                } else {
                    return false;
                }
            } else {
                int j;
                do {
                    j = itemStack.getSize();
                    if (i == -1) {
                        itemStack.setSize(this.addItemStack(itemStack));
                    } else {
                        itemStack.setSize(this.addItemStack(i, itemStack));
                    }
                } while (!itemStack.isEmpty() && itemStack.getSize() < j);

                if (itemStack.getSize() == j && this.player.abilities.creativeMode) {
                    itemStack.setSize(0);
                    return true;
                } else {
                    return itemStack.getSize() < j;
                }
            }
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Adding item to inventory");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Item being added");
            crashReportCategory.add("Item ID", Item.getId(itemStack.getItem()));
            crashReportCategory.add("Item data", itemStack.getMetadata());
            crashReportCategory.add("Item name", new CrashReportDetail<String>() {
                public String call() throws Exception {
                    return itemStack.getHoverName();
                }
            });
            throw new CrashException(crashReport);
        }
    }

    public void offerItem(World world, ItemStack itemStack) {
        if (!world.isClient) {
            int i = this.m_31720864(itemStack);
            if (this.getItem(i).getSize() + itemStack.getSize() > itemStack.getMaxSize()) {
                ItemStack itemStack2 = itemStack.copy();
                itemStack2.setSize(this.getItem(i).getSize() + itemStack.getSize() - itemStack.getMaxSize());
                ItemStack itemStack3 = itemStack.copy();
                itemStack3.setSize(itemStack.getSize() - itemStack2.getSize());
                this.m_86169906(i, itemStack3);
                int j = this.m_31720864(itemStack);
                this.m_86169906(j, itemStack2);
            } else {
                this.m_86169906(i, itemStack);
            }
        }
    }

    private int m_31720864(ItemStack itemStack) {
        int i = this.getSlotWithSpace(itemStack);
        if (i == -1) {
            i = this.getEmptySlot();
        }

        return i;
    }

    private void m_86169906(int i, ItemStack itemStack) {
        if (i != -1 && this.addItem(i, itemStack)) {
            ((ServerPlayerEntity)this.player).networkHandler.sendPacket(new InventoryMenuSlotContentS2CPacket(-2, i, this.getItem(i)));
        } else {
            this.player.dropItem(itemStack, false);
        }
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        List<ItemStack> list = null;

        for (DefaultedList<ItemStack> defaultedList : this.compartments) {
            if (i < defaultedList.size()) {
                list = defaultedList;
                break;
            }

            i -= defaultedList.size();
        }

        return list != null && !list.get(i).isEmpty() ? InventoryHelper.split(list, i, j) : ItemStack.EMPTY;
    }

    public void removeItem(ItemStack itemStack) {
        for (DefaultedList<ItemStack> defaultedList : this.compartments) {
            for (int i = 0; i < defaultedList.size(); i++) {
                if (defaultedList.get(i) == itemStack) {
                    defaultedList.set(i, ItemStack.EMPTY);
                    break;
                }
            }
        }
    }

    @Override
    public ItemStack removeItemQuietly(int i) {
        DefaultedList<ItemStack> defaultedList = null;

        for (DefaultedList<ItemStack> defaultedList2 : this.compartments) {
            if (i < defaultedList2.size()) {
                defaultedList = defaultedList2;
                break;
            }

            i -= defaultedList2.size();
        }

        if (defaultedList != null && !defaultedList.get(i).isEmpty()) {
            ItemStack itemStack = defaultedList.get(i);
            defaultedList.set(i, ItemStack.EMPTY);
            return itemStack;
        } else {
            return ItemStack.EMPTY;
        }
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        DefaultedList<ItemStack> defaultedList = null;

        for (DefaultedList<ItemStack> defaultedList2 : this.compartments) {
            if (i < defaultedList2.size()) {
                defaultedList = defaultedList2;
                break;
            }

            i -= defaultedList2.size();
        }

        if (defaultedList != null) {
            defaultedList.set(i, itemStack);
        }
    }

    public float getMiningSpeed(BlockState blockState) {
        float f = 1.0F;
        if (!this.items.get(this.selectedSlot).isEmpty()) {
            f *= this.items.get(this.selectedSlot).getMiningSpeed(blockState);
        }

        return f;
    }

    public NbtList writeNbt(NbtList nbtList) {
        for (int i = 0; i < this.items.size(); i++) {
            if (!this.items.get(i).isEmpty()) {
                NbtCompound nbtCompound = new NbtCompound();
                nbtCompound.putByte("Slot", (byte)i);
                this.items.get(i).writeNbt(nbtCompound);
                nbtList.addElement(nbtCompound);
            }
        }

        for (int j = 0; j < this.armor.size(); j++) {
            if (!this.armor.get(j).isEmpty()) {
                NbtCompound nbtCompound2 = new NbtCompound();
                nbtCompound2.putByte("Slot", (byte)(j + 100));
                this.armor.get(j).writeNbt(nbtCompound2);
                nbtList.addElement(nbtCompound2);
            }
        }

        for (int k = 0; k < this.offhand.size(); k++) {
            if (!this.offhand.get(k).isEmpty()) {
                NbtCompound nbtCompound3 = new NbtCompound();
                nbtCompound3.putByte("Slot", (byte)(k + 150));
                this.offhand.get(k).writeNbt(nbtCompound3);
                nbtList.addElement(nbtCompound3);
            }
        }

        return nbtList;
    }

    public void readNbt(NbtList nbtList) {
        this.items.clear();
        this.armor.clear();
        this.offhand.clear();

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound = nbtList.getCompound(i);
            int j = nbtCompound.getByte("Slot") & 255;
            ItemStack itemStack = new ItemStack(nbtCompound);
            if (!itemStack.isEmpty()) {
                if (j >= 0 && j < this.items.size()) {
                    this.items.set(j, itemStack);
                } else if (j >= 100 && j < this.armor.size() + 100) {
                    this.armor.set(j - 100, itemStack);
                } else if (j >= 150 && j < this.offhand.size() + 150) {
                    this.offhand.set(j - 150, itemStack);
                }
            }
        }
    }

    @Override
    public int getSize() {
        return this.items.size() + this.armor.size() + this.offhand.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemStack : this.items) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }

        for (ItemStack itemStack2 : this.armor) {
            if (!itemStack2.isEmpty()) {
                return false;
            }
        }

        for (ItemStack itemStack3 : this.offhand) {
            if (!itemStack3.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack getItem(int i) {
        List<ItemStack> list = null;

        for (DefaultedList<ItemStack> defaultedList : this.compartments) {
            if (i < defaultedList.size()) {
                list = defaultedList;
                break;
            }

            i -= defaultedList.size();
        }

        return list == null ? ItemStack.EMPTY : list.get(i);
    }

    @Override
    public String getName() {
        return "container.inventory";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public Text getDisplayName() {
        return this.hasCustomName() ? new LiteralText(this.getName()) : new TranslatableText(this.getName());
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    public boolean canMineBlock(BlockState blockState) {
        if (blockState.getMaterial().isToolNotRequired()) {
            return true;
        }

        ItemStack itemStack = this.getItem(this.selectedSlot);
        return !itemStack.isEmpty() ? itemStack.canMineBlock(blockState) : false;
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getArmor(int i) {
        return this.armor.get(i);
    }

    public void damageArmor(float f) {
        f /= 4.0F;
        if (f < 1.0F) {
            f = 1.0F;
        }

        for (int i = 0; i < this.armor.size(); i++) {
            ItemStack itemStack = this.armor.get(i);
            if (itemStack.getItem() instanceof ArmorItem) {
                itemStack.takeDamageAndBreak((int)f, this.player);
            }
        }
    }

    public void dropAll() {
        for (List<ItemStack> list : this.compartments) {
            for (int i = 0; i < list.size(); i++) {
                ItemStack itemStack = list.get(i);
                if (!itemStack.isEmpty()) {
                    this.player.dropItem(itemStack, true, false);
                    list.set(i, ItemStack.EMPTY);
                }
            }
        }
    }

    @Override
    public void markDirty() {
        this.dirty = true;
    }

    public void setCursorItem(ItemStack itemStack) {
        this.cursorItem = itemStack;
    }

    public ItemStack getCursorItem() {
        return this.cursorItem;
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.player.removed ? false : !(playerEntity.squaredDistanceTo(this.player) > 64.0);
    }

    public boolean contains(ItemStack itemStack) {
        for (List<ItemStack> list : this.compartments) {
            for (ItemStack itemStack2 : list) {
                if (!itemStack2.isEmpty() && itemStack2.matchesItem(itemStack)) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public void onOpen(PlayerEntity playerEntity) {
    }

    @Environment(EnvType.CLIENT)
    public int m_33136009(ItemStack itemStack) {
        int i = 0;

        for (ItemStack itemStack2 : this.items) {
            if (CraftingManager.m_79338785(itemStack, itemStack2)) {
                i += itemStack2.getSize();
            }
        }

        if (CraftingManager.m_79338785(itemStack, this.offhand.get(0))) {
            i += this.offhand.get(0).getSize();
        }

        return i;
    }

    @Environment(EnvType.CLIENT)
    public int m_35421141(ItemStack itemStack, int i) {
        for (int j = 0; j < this.items.size(); j++) {
            if (!this.items.get(j).isEmpty()
                && CraftingManager.m_79338785(itemStack, this.items.get(j))
                && (i == 32767 || this.items.get(j).getMetadata() == i)) {
                return j;
            }
        }

        return this.offhand.get(0).isEmpty()
                || !CraftingManager.m_79338785(itemStack, this.offhand.get(0))
                || i != 32767 && this.offhand.get(0).getMetadata() != i
            ? -1
            : 40;
    }

    @Override
    public void onClose(PlayerEntity playerEntity) {
    }

    @Override
    public boolean isItemAllowed(int i, ItemStack itemStack) {
        return true;
    }

    public void copy(PlayerInventory playerInventory) {
        for (int i = 0; i < this.getSize(); i++) {
            this.setItem(i, playerInventory.getItem(i));
        }

        this.selectedSlot = playerInventory.selectedSlot;
    }

    @Override
    public int getData(int i) {
        return 0;
    }

    @Override
    public void setData(int i, int j) {
    }

    @Override
    public int getDataSize() {
        return 0;
    }

    @Override
    public void clear() {
        for (List<ItemStack> list : this.compartments) {
            list.clear();
        }
    }
}

