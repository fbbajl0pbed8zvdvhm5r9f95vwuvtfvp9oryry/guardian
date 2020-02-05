package net.minecraft.world.entity.player;

import com.google.common.collect.ImmutableList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.Tag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Nameable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class Inventory implements Container, Nameable {
    public final NonNullList<ItemStack> items;
    public final NonNullList<ItemStack> armor;
    public final NonNullList<ItemStack> offhand;
    private final List<NonNullList<ItemStack>> compartments;
    public int selected;
    public final Player player;
    private ItemStack carried;
    private int timesChanged;

    public Inventory(Player player) {
        this.items = NonNullList.withSize(36, ItemStack.EMPTY);
        this.armor = NonNullList.withSize(4, ItemStack.EMPTY);
        this.offhand = NonNullList.withSize(1, ItemStack.EMPTY);
        this.compartments = ImmutableList.of(this.items, this.armor, this.offhand);
        this.carried = ItemStack.EMPTY;
        this.player = player;
    }

    public ItemStack getSelected() {
        return isHotbarSlot(this.selected) ? (ItemStack)this.items.get(this.selected) : ItemStack.EMPTY;
    }

    public static int getSelectionSize() {
        return 9;
    }

    private boolean hasRemainingSpaceForItem(ItemStack itemStack, ItemStack itemStack2) {
        return !itemStack.isEmpty() && this.isSameItem(itemStack, itemStack2) && itemStack.isStackable() && itemStack.getCount() < itemStack.getMaxStackSize() && itemStack.getCount() < this.getMaxStackSize();
    }

    private boolean isSameItem(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack.getItem() == itemStack2.getItem() && ItemStack.tagMatches(itemStack, itemStack2);
    }

    public int getFreeSlot() {
        for(int i = 0; i < this.items.size(); ++i) {
            if (((ItemStack)this.items.get(i)).isEmpty()) {
                return i;
            }
        }

        return -1;
    }

    @Environment(EnvType.CLIENT)
    public void setPickedItem(ItemStack itemStack) {
        int i = this.findSlotMatchingItem(itemStack);
        if (isHotbarSlot(i)) {
            this.selected = i;
        } else {
            if (i == -1) {
                this.selected = this.getSuitableHotbarSlot();
                if (!((ItemStack)this.items.get(this.selected)).isEmpty()) {
                    int j = this.getFreeSlot();
                    if (j != -1) {
                        this.items.set(j, this.items.get(this.selected));
                    }
                }

                this.items.set(this.selected, itemStack);
            } else {
                this.pickSlot(i);
            }

        }
    }

    public void pickSlot(int i) {
        this.selected = this.getSuitableHotbarSlot();
        ItemStack itemStack = (ItemStack)this.items.get(this.selected);
        this.items.set(this.selected, this.items.get(i));
        this.items.set(i, itemStack);
    }

    public static boolean isHotbarSlot(int i) {
        return i >= 0 && i < 9;
    }

    @Environment(EnvType.CLIENT)
    public int findSlotMatchingItem(ItemStack itemStack) {
        for(int i = 0; i < this.items.size(); ++i) {
            if (!((ItemStack)this.items.get(i)).isEmpty() && this.isSameItem(itemStack, (ItemStack)this.items.get(i))) {
                return i;
            }
        }

        return -1;
    }

    public int findSlotMatchingUnusedItem(ItemStack itemStack) {
        for(int i = 0; i < this.items.size(); ++i) {
            ItemStack itemStack2 = (ItemStack)this.items.get(i);
            if (!((ItemStack)this.items.get(i)).isEmpty() && this.isSameItem(itemStack, (ItemStack)this.items.get(i)) && !((ItemStack)this.items.get(i)).isDamaged() && !itemStack2.isEnchanted() && !itemStack2.hasCustomHoverName()) {
                return i;
            }
        }

        return -1;
    }

    public int getSuitableHotbarSlot() {
        int k;
        int l;
        for(k = 0; k < 9; ++k) {
            l = (this.selected + k) % 9;
            if (((ItemStack)this.items.get(l)).isEmpty()) {
                return l;
            }
        }

        for(k = 0; k < 9; ++k) {
            l = (this.selected + k) % 9;
            if (!((ItemStack)this.items.get(l)).isEnchanted()) {
                return l;
            }
        }

        return this.selected;
    }

    @Environment(EnvType.CLIENT)
    public void swapPaint(double d) {
        if (d > 0.0) {
            d = 1.0;
        }

        if (d < 0.0) {
            d = -1.0;
        }

        for(this.selected = (int)((double)this.selected - d); this.selected < 0; this.selected += 9) {
        }

        while(this.selected >= 9) {
            this.selected -= 9;
        }

    }

    public int clearInventory(Predicate<ItemStack> predicate, int i) {
        int j = 0;

        int k;
        for(k = 0; k < this.getContainerSize(); ++k) {
            ItemStack itemStack = this.getItem(k);
            if (!itemStack.isEmpty() && predicate.test(itemStack)) {
                int l = i <= 0 ? itemStack.getCount() : Math.min(i - j, itemStack.getCount());
                j += l;
                if (i != 0) {
                    itemStack.shrink(l);
                    if (itemStack.isEmpty()) {
                        this.setItem(k, ItemStack.EMPTY);
                    }

                    if (i > 0 && j >= i) {
                        return j;
                    }
                }
            }
        }

        if (!this.carried.isEmpty() && predicate.test(this.carried)) {
            k = i <= 0 ? this.carried.getCount() : Math.min(i - j, this.carried.getCount());
            j += k;
            if (i != 0) {
                this.carried.shrink(k);
                if (this.carried.isEmpty()) {
                    this.carried = ItemStack.EMPTY;
                }

                if (i > 0 && j >= i) {
                    return j;
                }
            }
        }

        return j;
    }

    private int addResource(ItemStack itemStack) {
        int i = this.getSlotWithRemainingSpace(itemStack);
        if (i == -1) {
            i = this.getFreeSlot();
        }

        return i == -1 ? itemStack.getCount() : this.addResource(i, itemStack);
    }

    private int addResource(int i, ItemStack itemStack) {
        Item item = itemStack.getItem();
        int j = itemStack.getCount();
        ItemStack itemStack2 = this.getItem(i);
        if (itemStack2.isEmpty()) {
            itemStack2 = new ItemStack(item, 0);
            if (itemStack.hasTag()) {
                itemStack2.setTag(itemStack.getTag().copy());
            }

            this.setItem(i, itemStack2);
        }

        int k = j;
        if (j > itemStack2.getMaxStackSize() - itemStack2.getCount()) {
            k = itemStack2.getMaxStackSize() - itemStack2.getCount();
        }

        if (k > this.getMaxStackSize() - itemStack2.getCount()) {
            k = this.getMaxStackSize() - itemStack2.getCount();
        }

        if (k == 0) {
            return j;
        } else {
            j -= k;
            itemStack2.grow(k);
            itemStack2.setPopTime(5);
            return j;
        }
    }

    public int getSlotWithRemainingSpace(ItemStack itemStack) {
        if (this.hasRemainingSpaceForItem(this.getItem(this.selected), itemStack)) {
            return this.selected;
        } else if (this.hasRemainingSpaceForItem(this.getItem(40), itemStack)) {
            return 40;
        } else {
            for(int i = 0; i < this.items.size(); ++i) {
                if (this.hasRemainingSpaceForItem((ItemStack)this.items.get(i), itemStack)) {
                    return i;
                }
            }

            return -1;
        }
    }

    public void tick() {
        Iterator var1 = this.compartments.iterator();

        while(var1.hasNext()) {
            NonNullList<ItemStack> nonNullList = (NonNullList)var1.next();

            for(int i = 0; i < nonNullList.size(); ++i) {
                if (!((ItemStack)nonNullList.get(i)).isEmpty()) {
                    ((ItemStack)nonNullList.get(i)).inventoryTick(this.player.level, this.player, i, this.selected == i);
                }
            }
        }

    }

    public boolean add(ItemStack itemStack) {
        return this.add(-1, itemStack);
    }

    public boolean add(int i, ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return false;
        } else {
            try {
                if (itemStack.isDamaged()) {
                    if (i == -1) {
                        i = this.getFreeSlot();
                    }

                    if (i >= 0) {
                        this.items.set(i, itemStack.copy());
                        ((ItemStack)this.items.get(i)).setPopTime(5);
                        itemStack.setCount(0);
                        return true;
                    } else if (this.player.abilities.instabuild) {
                        itemStack.setCount(0);
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    int j;
                    do {
                        j = itemStack.getCount();
                        if (i == -1) {
                            itemStack.setCount(this.addResource(itemStack));
                        } else {
                            itemStack.setCount(this.addResource(i, itemStack));
                        }
                    } while(!itemStack.isEmpty() && itemStack.getCount() < j);

                    if (itemStack.getCount() == j && this.player.abilities.instabuild) {
                        itemStack.setCount(0);
                        return true;
                    } else {
                        return itemStack.getCount() < j;
                    }
                }
            } catch (Throwable var6) {
                CrashReport crashReport = CrashReport.forThrowable(var6, "Adding item to inventory");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Item being added");
                crashReportCategory.setDetail("Item ID", (Object)Item.getId(itemStack.getItem()));
                crashReportCategory.setDetail("Item data", (Object)itemStack.getDamageValue());
                crashReportCategory.setDetail("Item name", () -> {
                    return itemStack.getHoverName().getString();
                });
                throw new ReportedException(crashReport);
            }
        }
    }

    public void placeItemBackInInventory(Level level, ItemStack itemStack) {
        if (!level.isClientSide) {
            while(!itemStack.isEmpty()) {
                int i = this.getSlotWithRemainingSpace(itemStack);
                if (i == -1) {
                    i = this.getFreeSlot();
                }

                if (i == -1) {
                    this.player.drop(itemStack, false);
                    break;
                }

                int j = itemStack.getMaxStackSize() - this.getItem(i).getCount();
                if (this.add(i, itemStack.split(j))) {
                    ((ServerPlayer)this.player).connection.send(new ClientboundContainerSetSlotPacket(-2, i, this.getItem(i)));
                }
            }

        }
    }

    public ItemStack removeItem(int i, int j) {
        List<ItemStack> list = null;

        NonNullList nonNullList;
        for(Iterator var4 = this.compartments.iterator(); var4.hasNext(); i -= nonNullList.size()) {
            nonNullList = (NonNullList)var4.next();
            if (i < nonNullList.size()) {
                list = nonNullList;
                break;
            }
        }

        return list != null && !((ItemStack)list.get(i)).isEmpty() ? ContainerHelper.removeItem(list, i, j) : ItemStack.EMPTY;
    }

    public void removeItem(ItemStack itemStack) {
        Iterator var2 = this.compartments.iterator();

        while(true) {
            while(var2.hasNext()) {
                NonNullList<ItemStack> nonNullList = (NonNullList)var2.next();

                for(int i = 0; i < nonNullList.size(); ++i) {
                    if (nonNullList.get(i) == itemStack) {
                        nonNullList.set(i, ItemStack.EMPTY);
                        break;
                    }
                }
            }

            return;
        }
    }

    public ItemStack removeItemNoUpdate(int i) {
        NonNullList<ItemStack> nonNullList = null;

        NonNullList nonNullList2;
        for(Iterator var3 = this.compartments.iterator(); var3.hasNext(); i -= nonNullList2.size()) {
            nonNullList2 = (NonNullList)var3.next();
            if (i < nonNullList2.size()) {
                nonNullList = nonNullList2;
                break;
            }
        }

        if (nonNullList != null && !((ItemStack)nonNullList.get(i)).isEmpty()) {
            ItemStack itemStack = (ItemStack)nonNullList.get(i);
            nonNullList.set(i, ItemStack.EMPTY);
            return itemStack;
        } else {
            return ItemStack.EMPTY;
        }
    }

    public void setItem(int i, ItemStack itemStack) {
        NonNullList<ItemStack> nonNullList = null;

        NonNullList nonNullList2;
        for(Iterator var4 = this.compartments.iterator(); var4.hasNext(); i -= nonNullList2.size()) {
            nonNullList2 = (NonNullList)var4.next();
            if (i < nonNullList2.size()) {
                nonNullList = nonNullList2;
                break;
            }
        }

        if (nonNullList != null) {
            nonNullList.set(i, itemStack);
        }

    }

    public float getDestroySpeed(BlockState blockState) {
        return ((ItemStack)this.items.get(this.selected)).getDestroySpeed(blockState);
    }

    public ListTag save(ListTag listTag) {
        int k;
        CompoundTag compoundTag3;
        for(k = 0; k < this.items.size(); ++k) {
            if (!((ItemStack)this.items.get(k)).isEmpty()) {
                compoundTag3 = new CompoundTag();
                compoundTag3.putByte("Slot", (byte)k);
                ((ItemStack)this.items.get(k)).save(compoundTag3);
                listTag.add(compoundTag3);
            }
        }

        for(k = 0; k < this.armor.size(); ++k) {
            if (!((ItemStack)this.armor.get(k)).isEmpty()) {
                compoundTag3 = new CompoundTag();
                compoundTag3.putByte("Slot", (byte)(k + 100));
                ((ItemStack)this.armor.get(k)).save(compoundTag3);
                listTag.add(compoundTag3);
            }
        }

        for(k = 0; k < this.offhand.size(); ++k) {
            if (!((ItemStack)this.offhand.get(k)).isEmpty()) {
                compoundTag3 = new CompoundTag();
                compoundTag3.putByte("Slot", (byte)(k + 150));
                ((ItemStack)this.offhand.get(k)).save(compoundTag3);
                listTag.add(compoundTag3);
            }
        }

        return listTag;
    }

    public void load(ListTag listTag) {
        this.items.clear();
        this.armor.clear();
        this.offhand.clear();

        for(int i = 0; i < listTag.size(); ++i) {
            CompoundTag compoundTag = listTag.getCompound(i);
            int j = compoundTag.getByte("Slot") & 255;
            ItemStack itemStack = ItemStack.of(compoundTag);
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

    public int getContainerSize() {
        return this.items.size() + this.armor.size() + this.offhand.size();
    }

    public boolean isEmpty() {
        Iterator var1 = this.items.iterator();

        ItemStack itemStack3;
        do {
            if (!var1.hasNext()) {
                var1 = this.armor.iterator();

                do {
                    if (!var1.hasNext()) {
                        var1 = this.offhand.iterator();

                        do {
                            if (!var1.hasNext()) {
                                return true;
                            }

                            itemStack3 = (ItemStack)var1.next();
                        } while(itemStack3.isEmpty());

                        return false;
                    }

                    itemStack3 = (ItemStack)var1.next();
                } while(itemStack3.isEmpty());

                return false;
            }

            itemStack3 = (ItemStack)var1.next();
        } while(itemStack3.isEmpty());

        return false;
    }

    public ItemStack getItem(int i) {
        List<ItemStack> list = null;

        NonNullList nonNullList;
        for(Iterator var3 = this.compartments.iterator(); var3.hasNext(); i -= nonNullList.size()) {
            nonNullList = (NonNullList)var3.next();
            if (i < nonNullList.size()) {
                list = nonNullList;
                break;
            }
        }

        return list == null ? ItemStack.EMPTY : (ItemStack)list.get(i);
    }

    public Component getName() {
        return new TranslatableComponent("container.inventory", new Object[0]);
    }

    public boolean canDestroy(BlockState blockState) {
        return this.getItem(this.selected).canDestroySpecial(blockState);
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getArmor(int i) {
        return (ItemStack)this.armor.get(i);
    }

    public void hurtArmor(DamageSource damageSource, float f) {
        if (!(f <= 0.0F)) {
            f /= 4.0F;
            if (f < 1.0F) {
                f = 1.0F;
            }

            for(int i = 0; i < this.armor.size(); ++i) {
                ItemStack itemStack = (ItemStack)this.armor.get(i);
                if ((!damageSource.isFire() || !itemStack.getItem().isFireResistant()) && itemStack.getItem() instanceof ArmorItem) {
                    itemStack.hurtAndBreak((int)f, this.player, (player) -> {
                        player.broadcastBreakEvent(EquipmentSlot.byTypeAndIndex(EquipmentSlot.Type.ARMOR, i));
                    });
                }
            }

        }
    }

    public void dropAll() {
        Iterator var1 = this.compartments.iterator();

        while(var1.hasNext()) {
            List<ItemStack> list = (List)var1.next();

            for(int i = 0; i < list.size(); ++i) {
                ItemStack itemStack = (ItemStack)list.get(i);
                if (!itemStack.isEmpty()) {
                    this.player.drop(itemStack, true, false);
                    list.set(i, ItemStack.EMPTY);
                }
            }
        }

    }

    public void setChanged() {
        ++this.timesChanged;
    }

    public void setCarried(ItemStack itemStack) {
        this.carried = itemStack;
    }

    @Environment(EnvType.CLIENT)
    public int getTimesChanged() {
        return this.timesChanged;
    }

    public ItemStack getCarried() {
        return this.carried;
    }

    public boolean stillValid(Player player) {
        if (this.player.removed) {
            return false;
        } else {
            return !(player.distanceToSqr(this.player) > 64.0);
        }
    }

    public boolean contains(ItemStack itemStack) {
        Iterator var2 = this.compartments.iterator();

        while(var2.hasNext()) {
            List<ItemStack> list = (List)var2.next();
            Iterator var4 = list.iterator();

            while(var4.hasNext()) {
                ItemStack itemStack2 = (ItemStack)var4.next();
                if (!itemStack2.isEmpty() && itemStack2.sameItem(itemStack)) {
                    return true;
                }
            }
        }

        return false;
    }

    public void replaceWith(Inventory inventory) {
        for(int i = 0; i < this.getContainerSize(); ++i) {
            this.setItem(i, inventory.getItem(i));
        }

        this.selected = inventory.selected;
    }

    @Environment(EnvType.CLIENT)
    public boolean contains(Tag<Item> tag) {
        Iterator var2 = this.compartments.iterator();

        while(var2.hasNext()) {
            List<ItemStack> list = (List)var2.next();
            Iterator var4 = list.iterator();

            while(var4.hasNext()) {
                ItemStack itemStack = (ItemStack)var4.next();
                if (!itemStack.isEmpty() && tag.contains(itemStack.getItem())) {
                    return true;
                }
            }
        }

        return false;
    }

    public void clearContent() {
        Iterator var1 = this.compartments.iterator();

        while(var1.hasNext()) {
            List<ItemStack> list = (List)var1.next();
            list.clear();
        }

    }

    public void fillStackedContents(StackedContents stackedContents) {
        Iterator var2 = this.items.iterator();

        while(var2.hasNext()) {
            ItemStack itemStack = (ItemStack)var2.next();
            stackedContents.accountSimpleStack(itemStack);
        }

    }
}

