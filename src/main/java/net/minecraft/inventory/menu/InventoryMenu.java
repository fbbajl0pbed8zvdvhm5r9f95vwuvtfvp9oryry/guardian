package net.minecraft.inventory.menu;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.ResultInventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.InventoryMenuSlotContentS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.unmapped.C_43668050;
import net.minecraft.unmapped.C_45135695;
import net.minecraft.unmapped.C_92821142;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public abstract class InventoryMenu {
    private final DefaultedList<ItemStack> items = DefaultedList.ofNull();
    public final List<InventorySlot> slots = Lists.newArrayList();
    private final List<C_92821142> f_82220217 = Lists.newArrayList();
    public final int networkId;
    @Environment(EnvType.CLIENT)
    private short nextInteractionId;
    private int clickDragMode = -1;
    private int clickDragStage;
    private final Set<InventorySlot> clickDragSlots = Sets.newHashSet();
    private final List<InventoryMenuListener> listeners = Lists.newArrayList();
    private final Set<PlayerEntity> restrictedPlayers = Sets.newHashSet();

    public InventoryMenu(int i) {
        this.networkId = i;
    }

    public abstract C_43668050<?> m_20734866();

    protected static void m_81676992(Inventory inventory, int i) {
        int j = inventory.getSize();
        if (j < i) {
            throw new IllegalArgumentException("Container size " + j + " is smaller than expected " + i);
        }
    }

    protected static void m_82975971(C_45135695 c_45135695, int i) {
        int j = c_45135695.m_76505058();
        if (j < i) {
            throw new IllegalArgumentException("Container data count " + j + " is smaller than expected " + i);
        }
    }

    protected InventorySlot addSlot(InventorySlot inventorySlot) {
        inventorySlot.index = this.slots.size();
        this.slots.add(inventorySlot);
        this.items.add(ItemStack.EMPTY);
        return inventorySlot;
    }

    protected C_92821142 m_87151453(C_92821142 c_92821142) {
        this.f_82220217.add(c_92821142);
        return c_92821142;
    }

    protected void m_73887176(C_45135695 c_45135695) {
        for (int i = 0; i < c_45135695.m_76505058(); i++) {
            this.m_87151453(C_92821142.m_68177139(c_45135695, i));
        }
    }

    public void addListener(InventoryMenuListener inventoryMenuListener) {
        if (this.listeners.contains(inventoryMenuListener)) {
            throw new IllegalArgumentException("Listener already listening");
        }

        this.listeners.add(inventoryMenuListener);
        inventoryMenuListener.onMenuChanged(this, this.getItems());
        this.updateListeners();
    }

    @Environment(EnvType.CLIENT)
    public void removeListener(InventoryMenuListener inventoryMenuListener) {
        this.listeners.remove(inventoryMenuListener);
    }

    public DefaultedList<ItemStack> getItems() {
        DefaultedList<ItemStack> defaultedList = DefaultedList.ofNull();

        for (int i = 0; i < this.slots.size(); i++) {
            defaultedList.add(this.slots.get(i).getItem());
        }

        return defaultedList;
    }

    public void updateListeners() {
        for (int i = 0; i < this.slots.size(); i++) {
            ItemStack itemStack = this.slots.get(i).getItem();
            ItemStack itemStack2 = this.items.get(i);
            if (!ItemStack.matches(itemStack2, itemStack)) {
                itemStack2 = itemStack.isEmpty() ? ItemStack.EMPTY : itemStack.copy();
                this.items.set(i, itemStack2);

                for (InventoryMenuListener inventoryMenuListener : this.listeners) {
                    inventoryMenuListener.onSlotChanged(this, i, itemStack2);
                }
            }
        }

        for (int j = 0; j < this.f_82220217.size(); j++) {
            C_92821142 c_92821142 = this.f_82220217.get(j);
            if (c_92821142.m_32215906()) {
                for (InventoryMenuListener inventoryMenuListener2 : this.listeners) {
                    inventoryMenuListener2.onDataChanged(this, j, c_92821142.m_76634887());
                }
            }
        }
    }

    public boolean onButtonClick(PlayerEntity playerEntity, int i) {
        return false;
    }

    public InventorySlot getSlot(int i) {
        return this.slots.get(i);
    }

    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        InventorySlot inventorySlot = this.slots.get(i);
        return inventorySlot != null ? inventorySlot.getItem() : ItemStack.EMPTY;
    }

    public ItemStack onClickSlot(int i, int j, ActionType actionType, PlayerEntity playerEntity) {
        ItemStack itemStack = ItemStack.EMPTY;
        PlayerInventory playerInventory = playerEntity.inventory;
        if (actionType == ActionType.QUICK_CRAFT) {
            int k = this.clickDragStage;
            this.clickDragStage = unpackClickDragStage(j);
            if ((k != 1 || this.clickDragStage != 2) && k != this.clickDragStage) {
                this.dropClickDragging();
            } else if (playerInventory.getCursorItem().isEmpty()) {
                this.dropClickDragging();
            } else if (this.clickDragStage == 0) {
                this.clickDragMode = unpackClickDragMode(j);
                if (isValidClickDragMode(this.clickDragMode, playerEntity)) {
                    this.clickDragStage = 1;
                    this.clickDragSlots.clear();
                } else {
                    this.dropClickDragging();
                }
            } else if (this.clickDragStage == 1) {
                InventorySlot inventorySlot = this.slots.get(i);
                ItemStack itemStack2 = playerInventory.getCursorItem();
                if (inventorySlot != null
                    && canClickDragInto(inventorySlot, itemStack2, true)
                    && inventorySlot.isItemAllowed(itemStack2)
                    && (this.clickDragMode == 2 || itemStack2.getSize() > this.clickDragSlots.size())
                    && this.canClickDragInto(inventorySlot)) {
                    this.clickDragSlots.add(inventorySlot);
                }
            } else if (this.clickDragStage == 2) {
                if (!this.clickDragSlots.isEmpty()) {
                    ItemStack itemStack3 = playerInventory.getCursorItem().copy();
                    int l = playerInventory.getCursorItem().getSize();

                    for (InventorySlot inventorySlot2 : this.clickDragSlots) {
                        ItemStack itemStack4 = playerInventory.getCursorItem();
                        if (inventorySlot2 != null
                            && canClickDragInto(inventorySlot2, itemStack4, true)
                            && inventorySlot2.isItemAllowed(itemStack4)
                            && (this.clickDragMode == 2 || itemStack4.getSize() >= this.clickDragSlots.size())
                            && this.canClickDragInto(inventorySlot2)) {
                            ItemStack itemStack5 = itemStack3.copy();
                            int m = inventorySlot2.hasItem() ? inventorySlot2.getItem().getSize() : 0;
                            updateClickDragStackSize(this.clickDragSlots, this.clickDragMode, itemStack5, m);
                            int n = Math.min(itemStack5.getMaxSize(), inventorySlot2.getMaxStackSize(itemStack5));
                            if (itemStack5.getSize() > n) {
                                itemStack5.setSize(n);
                            }

                            l -= itemStack5.getSize() - m;
                            inventorySlot2.setItem(itemStack5);
                        }
                    }

                    itemStack3.setSize(l);
                    playerInventory.setCursorItem(itemStack3);
                }

                this.dropClickDragging();
            } else {
                this.dropClickDragging();
            }
        } else if (this.clickDragStage != 0) {
            this.dropClickDragging();
        } else if ((actionType == ActionType.PICKUP || actionType == ActionType.QUICK_MOVE) && (j == 0 || j == 1)) {
            if (i == -999) {
                if (!playerInventory.getCursorItem().isEmpty()) {
                    if (j == 0) {
                        playerEntity.dropItem(playerInventory.getCursorItem(), true);
                        playerInventory.setCursorItem(ItemStack.EMPTY);
                    }

                    if (j == 1) {
                        playerEntity.dropItem(playerInventory.getCursorItem().split(1), true);
                    }
                }
            } else if (actionType == ActionType.QUICK_MOVE) {
                if (i < 0) {
                    return ItemStack.EMPTY;
                }

                InventorySlot inventorySlot3 = this.slots.get(i);
                if (inventorySlot3 == null || !inventorySlot3.canPickUp(playerEntity)) {
                    return ItemStack.EMPTY;
                }

                for (ItemStack itemStack6 = this.quickMoveItem(playerEntity, i);
                    !itemStack6.isEmpty() && ItemStack.matchesItem(inventorySlot3.getItem(), itemStack6);
                    itemStack6 = this.quickMoveItem(playerEntity, i)
                ) {
                    itemStack = itemStack6.copy();
                }
            } else {
                if (i < 0) {
                    return ItemStack.EMPTY;
                }

                InventorySlot inventorySlot4 = this.slots.get(i);
                if (inventorySlot4 != null) {
                    ItemStack itemStack7 = inventorySlot4.getItem();
                    ItemStack itemStack8 = playerInventory.getCursorItem();
                    if (!itemStack7.isEmpty()) {
                        itemStack = itemStack7.copy();
                    }

                    if (itemStack7.isEmpty()) {
                        if (!itemStack8.isEmpty() && inventorySlot4.isItemAllowed(itemStack8)) {
                            int o = j == 0 ? itemStack8.getSize() : 1;
                            if (o > inventorySlot4.getMaxStackSize(itemStack8)) {
                                o = inventorySlot4.getMaxStackSize(itemStack8);
                            }

                            inventorySlot4.setItem(itemStack8.split(o));
                        }
                    } else if (inventorySlot4.canPickUp(playerEntity)) {
                        if (itemStack8.isEmpty()) {
                            if (itemStack7.isEmpty()) {
                                inventorySlot4.setItem(ItemStack.EMPTY);
                                playerInventory.setCursorItem(ItemStack.EMPTY);
                            } else {
                                int p = j == 0 ? itemStack7.getSize() : (itemStack7.getSize() + 1) / 2;
                                playerInventory.setCursorItem(inventorySlot4.removeItem(p));
                                if (itemStack7.isEmpty()) {
                                    inventorySlot4.setItem(ItemStack.EMPTY);
                                }

                                inventorySlot4.onItemRemoved(playerEntity, playerInventory.getCursorItem());
                            }
                        } else if (inventorySlot4.isItemAllowed(itemStack8)) {
                            if (isSameItem(itemStack7, itemStack8)) {
                                int q = j == 0 ? itemStack8.getSize() : 1;
                                if (q > inventorySlot4.getMaxStackSize(itemStack8) - itemStack7.getSize()) {
                                    q = inventorySlot4.getMaxStackSize(itemStack8) - itemStack7.getSize();
                                }

                                if (q > itemStack8.getMaxSize() - itemStack7.getSize()) {
                                    q = itemStack8.getMaxSize() - itemStack7.getSize();
                                }

                                itemStack8.decrease(q);
                                itemStack7.increase(q);
                            } else if (itemStack8.getSize() <= inventorySlot4.getMaxStackSize(itemStack8)) {
                                inventorySlot4.setItem(itemStack8);
                                playerInventory.setCursorItem(itemStack7);
                            }
                        } else if (itemStack8.getMaxSize() > 1 && isSameItem(itemStack7, itemStack8) && !itemStack7.isEmpty()) {
                            int r = itemStack7.getSize();
                            if (r + itemStack8.getSize() <= itemStack8.getMaxSize()) {
                                itemStack8.increase(r);
                                itemStack7 = inventorySlot4.removeItem(r);
                                if (itemStack7.isEmpty()) {
                                    inventorySlot4.setItem(ItemStack.EMPTY);
                                }

                                inventorySlot4.onItemRemoved(playerEntity, playerInventory.getCursorItem());
                            }
                        }
                    }

                    inventorySlot4.markDirty();
                }
            }
        } else if (actionType == ActionType.SWAP && j >= 0 && j < 9) {
            InventorySlot inventorySlot5 = this.slots.get(i);
            ItemStack itemStack9 = playerInventory.getItem(j);
            ItemStack itemStack10 = inventorySlot5.getItem();
            if (!itemStack9.isEmpty() || !itemStack10.isEmpty()) {
                if (itemStack9.isEmpty()) {
                    if (inventorySlot5.canPickUp(playerEntity)) {
                        playerInventory.setItem(j, itemStack10);
                        inventorySlot5.onSwapCraft(itemStack10.getSize());
                        inventorySlot5.setItem(ItemStack.EMPTY);
                        inventorySlot5.onItemRemoved(playerEntity, itemStack10);
                    }
                } else if (itemStack10.isEmpty()) {
                    if (inventorySlot5.isItemAllowed(itemStack9)) {
                        int s = inventorySlot5.getMaxStackSize(itemStack9);
                        if (itemStack9.getSize() > s) {
                            inventorySlot5.setItem(itemStack9.split(s));
                        } else {
                            inventorySlot5.setItem(itemStack9);
                            playerInventory.setItem(j, ItemStack.EMPTY);
                        }
                    }
                } else if (inventorySlot5.canPickUp(playerEntity) && inventorySlot5.isItemAllowed(itemStack9)) {
                    int t = inventorySlot5.getMaxStackSize(itemStack9);
                    if (itemStack9.getSize() > t) {
                        inventorySlot5.setItem(itemStack9.split(t));
                        inventorySlot5.onItemRemoved(playerEntity, itemStack10);
                        if (!playerInventory.addItem(itemStack10)) {
                            playerEntity.dropItem(itemStack10, true);
                        }
                    } else {
                        inventorySlot5.setItem(itemStack9);
                        playerInventory.setItem(j, itemStack10);
                        inventorySlot5.onItemRemoved(playerEntity, itemStack10);
                    }
                }
            }
        } else if (actionType == ActionType.CLONE && playerEntity.abilities.creativeMode && playerInventory.getCursorItem().isEmpty() && i >= 0) {
            InventorySlot inventorySlot6 = this.slots.get(i);
            if (inventorySlot6 != null && inventorySlot6.hasItem()) {
                ItemStack itemStack11 = inventorySlot6.getItem().copy();
                itemStack11.setSize(itemStack11.getMaxSize());
                playerInventory.setCursorItem(itemStack11);
            }
        } else if (actionType == ActionType.THROW && playerInventory.getCursorItem().isEmpty() && i >= 0) {
            InventorySlot inventorySlot7 = this.slots.get(i);
            if (inventorySlot7 != null && inventorySlot7.hasItem() && inventorySlot7.canPickUp(playerEntity)) {
                ItemStack itemStack12 = inventorySlot7.removeItem(j == 0 ? 1 : inventorySlot7.getItem().getSize());
                inventorySlot7.onItemRemoved(playerEntity, itemStack12);
                playerEntity.dropItem(itemStack12, true);
            }
        } else if (actionType == ActionType.PICKUP_ALL && i >= 0) {
            InventorySlot inventorySlot8 = this.slots.get(i);
            ItemStack itemStack13 = playerInventory.getCursorItem();
            if (!itemStack13.isEmpty() && (inventorySlot8 == null || !inventorySlot8.hasItem() || !inventorySlot8.canPickUp(playerEntity))) {
                int u = j == 0 ? 0 : this.slots.size() - 1;
                int v = j == 0 ? 1 : -1;

                for (int w = 0; w < 2; w++) {
                    for (int x = u; x >= 0 && x < this.slots.size() && itemStack13.getSize() < itemStack13.getMaxSize(); x += v) {
                        InventorySlot inventorySlot9 = this.slots.get(x);
                        if (inventorySlot9.hasItem()
                            && canClickDragInto(inventorySlot9, itemStack13, true)
                            && inventorySlot9.canPickUp(playerEntity)
                            && this.canRemoveForPickupAll(itemStack13, inventorySlot9)) {
                            ItemStack itemStack14 = inventorySlot9.getItem();
                            if (w != 0 || itemStack14.getSize() != itemStack14.getMaxSize()) {
                                int y = Math.min(itemStack13.getMaxSize() - itemStack13.getSize(), itemStack14.getSize());
                                ItemStack itemStack15 = inventorySlot9.removeItem(y);
                                itemStack13.increase(y);
                                if (itemStack15.isEmpty()) {
                                    inventorySlot9.setItem(ItemStack.EMPTY);
                                }

                                inventorySlot9.onItemRemoved(playerEntity, itemStack15);
                            }
                        }
                    }
                }
            }

            this.updateListeners();
        }

        return itemStack;
    }

    public static boolean isSameItem(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack.getItem() == itemStack2.getItem() && ItemStack.matchesNbt(itemStack, itemStack2);
    }

    public boolean canRemoveForPickupAll(ItemStack itemStack, InventorySlot inventorySlot) {
        return true;
    }

    public void close(PlayerEntity playerEntity) {
        PlayerInventory playerInventory = playerEntity.inventory;
        if (!playerInventory.getCursorItem().isEmpty()) {
            playerEntity.dropItem(playerInventory.getCursorItem(), false);
            playerInventory.setCursorItem(ItemStack.EMPTY);
        }
    }

    protected void dropAll(PlayerEntity playerEntity, World world, Inventory inventory) {
        if (!playerEntity.isAlive() || playerEntity instanceof ServerPlayerEntity && ((ServerPlayerEntity)playerEntity).isDisconnected()) {
            for (int i = 0; i < inventory.getSize(); i++) {
                playerEntity.dropItem(inventory.removeItemQuietly(i), false);
            }
        } else {
            for (int j = 0; j < inventory.getSize(); j++) {
                playerEntity.inventory.offerItem(world, inventory.removeItemQuietly(j));
            }
        }
    }

    public void onContentsChanged(Inventory inventory) {
        this.updateListeners();
    }

    public void setItem(int i, ItemStack itemStack) {
        this.getSlot(i).setItem(itemStack);
    }

    @Environment(EnvType.CLIENT)
    public void setItems(List<ItemStack> list) {
        for (int i = 0; i < list.size(); i++) {
            this.getSlot(i).setItem(list.get(i));
        }
    }

    public void setData(int i, int j) {
        this.f_82220217.get(i).m_59284026(j);
    }

    public boolean isSynced(PlayerEntity playerEntity) {
        return !this.restrictedPlayers.contains(playerEntity);
    }

    @Environment(EnvType.CLIENT)
    public short nextInteractionId(PlayerInventory playerInventory) {
        this.nextInteractionId++;
        return this.nextInteractionId;
    }

    public void setSynced(PlayerEntity playerEntity, boolean bl) {
        if (bl) {
            this.restrictedPlayers.remove(playerEntity);
        } else {
            this.restrictedPlayers.add(playerEntity);
        }
    }

    public abstract boolean isValid(PlayerEntity playerEntity);

    protected boolean moveItem(ItemStack itemStack, int i, int j, boolean bl) {
        boolean bl2 = false;
        int k = i;
        if (bl) {
            k = j - 1;
        }

        if (itemStack.isStackable()) {
            while (!itemStack.isEmpty() && (bl ? k >= i : k < j)) {
                InventorySlot inventorySlot = this.slots.get(k);
                ItemStack itemStack2 = inventorySlot.getItem();
                if (!itemStack2.isEmpty() && isSameItem(itemStack, itemStack2)) {
                    int l = itemStack2.getSize() + itemStack.getSize();
                    if (l <= itemStack.getMaxSize()) {
                        itemStack.setSize(0);
                        itemStack2.setSize(l);
                        inventorySlot.markDirty();
                        bl2 = true;
                    } else if (itemStack2.getSize() < itemStack.getMaxSize()) {
                        itemStack.decrease(itemStack.getMaxSize() - itemStack2.getSize());
                        itemStack2.setSize(itemStack.getMaxSize());
                        inventorySlot.markDirty();
                        bl2 = true;
                    }
                }

                if (bl) {
                    k--;
                } else {
                    k++;
                }
            }
        }

        if (!itemStack.isEmpty()) {
            if (bl) {
                k = j - 1;
            } else {
                k = i;
            }

            while (bl ? k >= i : k < j) {
                InventorySlot inventorySlot2 = this.slots.get(k);
                ItemStack itemStack3 = inventorySlot2.getItem();
                if (itemStack3.isEmpty() && inventorySlot2.isItemAllowed(itemStack)) {
                    if (itemStack.getSize() > inventorySlot2.getMaxStackSize()) {
                        inventorySlot2.setItem(itemStack.split(inventorySlot2.getMaxStackSize()));
                    } else {
                        inventorySlot2.setItem(itemStack.split(itemStack.getSize()));
                    }

                    inventorySlot2.markDirty();
                    bl2 = true;
                    break;
                }

                if (bl) {
                    k--;
                } else {
                    k++;
                }
            }
        }

        return bl2;
    }

    public static int unpackClickDragMode(int i) {
        return i >> 2 & 3;
    }

    public static int unpackClickDragStage(int i) {
        return i & 3;
    }

    public static boolean isValidClickDragMode(int i, PlayerEntity playerEntity) {
        if (i == 0) {
            return true;
        } else {
            return i == 1 ? true : i == 2 && playerEntity.abilities.creativeMode;
        }
    }

    @Environment(EnvType.CLIENT)
    public static int packClickData(int i, int j) {
        return i & 3 | (j & 3) << 2;
    }

    protected void dropClickDragging() {
        this.clickDragStage = 0;
        this.clickDragSlots.clear();
    }

    public static boolean canClickDragInto(@Nullable InventorySlot inventorySlot, ItemStack itemStack, boolean bl) {
        boolean bl2 = inventorySlot == null || !inventorySlot.hasItem();
        return !bl2 && itemStack.matchesItem(inventorySlot.getItem()) && ItemStack.matchesNbt(inventorySlot.getItem(), itemStack)
            ? inventorySlot.getItem().getSize() + (bl ? 0 : itemStack.getSize()) <= itemStack.getMaxSize()
            : bl2;
    }

    public static void updateClickDragStackSize(Set<InventorySlot> set, int i, ItemStack itemStack, int j) {
        switch (i) {
            case 0:
                itemStack.setSize(MathHelper.floor((float)itemStack.getSize() / set.size()));
                break;
            case 1:
                itemStack.setSize(1);
                break;
            case 2:
                itemStack.setSize(itemStack.getItem().getMaxStackSize());
        }

        itemStack.increase(j);
    }

    public boolean canClickDragInto(InventorySlot inventorySlot) {
        return true;
    }

    public static int getAnalogSignal(@Nullable BlockEntity blockEntity) {
        return blockEntity instanceof Inventory ? getAnalogSignal((Inventory)blockEntity) : 0;
    }

    public static int getAnalogSignal(@Nullable Inventory inventory) {
        if (inventory == null) {
            return 0;
        }

        int i = 0;
        float f = 0.0F;

        for (int j = 0; j < inventory.getSize(); j++) {
            ItemStack itemStack = inventory.getItem(j);
            if (!itemStack.isEmpty()) {
                f += (float)itemStack.getSize() / Math.min(inventory.getMaxStackSize(), itemStack.getMaxSize());
                i++;
            }
        }

        f /= inventory.getSize();
        return MathHelper.floor(f * 14.0F) + (i > 0 ? 1 : 0);
    }

    protected void updateCraftingMenuSlot(World world, PlayerEntity playerEntity, Inventory inventory, ResultInventory resultInventory) {
        if (!world.isClient) {
            ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)playerEntity;
            ItemStack itemStack = ItemStack.EMPTY;
            Recipe recipe = world.getServer().getCraftingManager().findRecipe(inventory, world);
            if (resultInventory.shouldCraftRecipe(world, serverPlayerEntity, recipe) && recipe != null) {
                itemStack = recipe.getResult(inventory);
            }

            resultInventory.setItem(0, itemStack);
            serverPlayerEntity.networkHandler.sendPacket(new InventoryMenuSlotContentS2CPacket(this.networkId, 0, itemStack));
        }
    }
}

