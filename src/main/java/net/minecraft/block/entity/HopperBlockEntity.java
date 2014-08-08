package net.minecraft.block.entity;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Hopper;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.inventory.menu.HopperMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class HopperBlockEntity extends InventoryBlockEntity implements Hopper, Tickable {
    private ItemStack[] inventory = new ItemStack[5];
    private String customName;
    private int transferCooldown = -1;

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        NbtList var2 = var1.getList("Items", 10);
        this.inventory = new ItemStack[this.getSize()];
        if (var1.contains("CustomName", 8)) {
            this.customName = var1.getString("CustomName");
        }

        this.transferCooldown = var1.getInt("TransferCooldown");

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = var2.getCompound(var3);
            byte var5 = var4.getByte("Slot");
            if (var5 >= 0 && var5 < this.inventory.length) {
                this.inventory[var5] = ItemStack.fromNbt(var4);
            }
        }
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.inventory.length; var3++) {
            if (this.inventory[var3] != null) {
                NbtCompound var4 = new NbtCompound();
                var4.putByte("Slot", (byte)var3);
                this.inventory[var3].writeNbt(var4);
                var2.addElement(var4);
            }
        }

        var1.put("Items", var2);
        var1.putInt("TransferCooldown", this.transferCooldown);
        if (this.hasCustomName()) {
            var1.putString("CustomName", this.customName);
        }
    }

    @Override
    public void markDirty() {
        super.markDirty();
    }

    @Override
    public int getSize() {
        return this.inventory.length;
    }

    @Override
    public ItemStack getItem(int var1) {
        return this.inventory[var1];
    }

    @Override
    public ItemStack removeItem(int var1, int var2) {
        if (this.inventory[var1] != null) {
            if (this.inventory[var1].size <= var2) {
                ItemStack var4 = this.inventory[var1];
                this.inventory[var1] = null;
                return var4;
            }

            ItemStack var3 = this.inventory[var1].split(var2);
            if (this.inventory[var1].size == 0) {
                this.inventory[var1] = null;
            }

            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeItemQuietly(int var1) {
        if (this.inventory[var1] != null) {
            ItemStack var2 = this.inventory[var1];
            this.inventory[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setItem(int var1, ItemStack var2) {
        this.inventory[var1] = var2;
        if (var2 != null && var2.size > this.getMaxStackSize()) {
            var2.size = this.getMaxStackSize();
        }
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? this.customName : "container.hopper";
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null && this.customName.length() > 0;
    }

    public void setCustomName(String var1) {
        this.customName = var1;
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.world.getBlockEntity(this.pos) != this
            ? false
            : !(var1.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public void onOpen(PlayerEntity var1) {
    }

    @Override
    public void onClose(PlayerEntity var1) {
    }

    @Override
    public boolean isItemAllowed(int var1, ItemStack var2) {
        return true;
    }

    @Override
    public void tick() {
        if (this.world != null && !this.world.isClient) {
            this.transferCooldown--;
            if (!this.isOnCooldown()) {
                this.setCooldown(0);
                this.transferItems();
            }
        }
    }

    public boolean transferItems() {
        if (this.world != null && !this.world.isClient) {
            if (!this.isOnCooldown() && HopperBlock.isEnabled(this.getBlockMetadata())) {
                boolean var1 = false;
                if (!this.isInventoryEmpty()) {
                    var1 = this.pushItem();
                }

                if (!this.isFull()) {
                    var1 = pullItem(this) || var1;
                }

                if (var1) {
                    this.setCooldown(8);
                    this.markDirty();
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    private boolean isInventoryEmpty() {
        for (ItemStack var4 : this.inventory) {
            if (var4 != null) {
                return false;
            }
        }

        return true;
    }

    private boolean isFull() {
        for (ItemStack var4 : this.inventory) {
            if (var4 == null || var4.size != var4.getMaxSize()) {
                return false;
            }
        }

        return true;
    }

    private boolean pushItem() {
        Inventory var1 = this.getTargetInventory();
        if (var1 == null) {
            return false;
        }

        Direction var2 = HopperBlock.getFacing(this.getBlockMetadata()).getOpposite();
        if (this.isFullInventory(var1, var2)) {
            return false;
        }

        for (int var3 = 0; var3 < this.getSize(); var3++) {
            if (this.getItem(var3) != null) {
                ItemStack var4 = this.getItem(var3).copy();
                ItemStack var5 = pushItem(var1, this.removeItem(var3, 1), var2);
                if (var5 == null || var5.size == 0) {
                    var1.markDirty();
                    return true;
                }

                this.setItem(var3, var4);
            }
        }

        return false;
    }

    private boolean isFullInventory(Inventory var1, Direction var2) {
        if (var1 instanceof SidedInventory) {
            SidedInventory var3 = (SidedInventory)var1;
            int[] var4 = var3.getSlots(var2);

            for (int var5 = 0; var5 < var4.length; var5++) {
                ItemStack var6 = var3.getItem(var4[var5]);
                if (var6 == null || var6.size != var6.getMaxSize()) {
                    return false;
                }
            }
        } else {
            int var7 = var1.getSize();

            for (int var8 = 0; var8 < var7; var8++) {
                ItemStack var9 = var1.getItem(var8);
                if (var9 == null || var9.size != var9.getMaxSize()) {
                    return false;
                }
            }
        }

        return true;
    }

    private static boolean isEmptyInventory(Inventory var0, Direction var1) {
        if (var0 instanceof SidedInventory) {
            SidedInventory var2 = (SidedInventory)var0;
            int[] var3 = var2.getSlots(var1);

            for (int var4 = 0; var4 < var3.length; var4++) {
                if (var2.getItem(var3[var4]) != null) {
                    return false;
                }
            }
        } else {
            int var5 = var0.getSize();

            for (int var6 = 0; var6 < var5; var6++) {
                if (var0.getItem(var6) != null) {
                    return false;
                }
            }
        }

        return true;
    }

    public static boolean pullItem(Hopper var0) {
        Inventory var1 = getInventoryAbove(var0);
        if (var1 != null) {
            Direction var2 = Direction.DOWN;
            if (isEmptyInventory(var1, var2)) {
                return false;
            }

            if (var1 instanceof SidedInventory) {
                SidedInventory var3 = (SidedInventory)var1;
                int[] var4 = var3.getSlots(var2);

                for (int var5 = 0; var5 < var4.length; var5++) {
                    if (pullItems(var0, var1, var4[var5], var2)) {
                        return true;
                    }
                }
            } else {
                int var7 = var1.getSize();

                for (int var8 = 0; var8 < var7; var8++) {
                    if (pullItems(var0, var1, var8, var2)) {
                        return true;
                    }
                }
            }
        } else {
            ItemEntity var6 = getItem(var0.getWorld(), var0.getX(), var0.getY() + 1.0, var0.getZ());
            if (var6 != null) {
                return pickUpItem(var0, var6);
            }
        }

        return false;
    }

    private static boolean pullItems(Hopper var0, Inventory var1, int var2, Direction var3) {
        ItemStack var4 = var1.getItem(var2);
        if (var4 != null && canPullItem(var1, var4, var2, var3)) {
            ItemStack var5 = var4.copy();
            ItemStack var6 = pushItem(var0, var1.removeItem(var2, 1), null);
            if (var6 == null || var6.size == 0) {
                var1.markDirty();
                return true;
            }

            var1.setItem(var2, var5);
        }

        return false;
    }

    public static boolean pickUpItem(Inventory var0, ItemEntity var1) {
        boolean var2 = false;
        if (var1 == null) {
            return false;
        }

        ItemStack var3 = var1.getItem().copy();
        ItemStack var4 = pushItem(var0, var3, null);
        if (var4 != null && var4.size != 0) {
            var1.setItem(var4);
        } else {
            var2 = true;
            var1.remove();
        }

        return var2;
    }

    public static ItemStack pushItem(Inventory var0, ItemStack var1, Direction var2) {
        if (var0 instanceof SidedInventory && var2 != null) {
            SidedInventory var6 = (SidedInventory)var0;
            int[] var7 = var6.getSlots(var2);

            for (int var5 = 0; var5 < var7.length && var1 != null && var1.size > 0; var5++) {
                var1 = pushItem(var0, var1, var7[var5], var2);
            }
        } else {
            int var3 = var0.getSize();

            for (int var4 = 0; var4 < var3 && var1 != null && var1.size > 0; var4++) {
                var1 = pushItem(var0, var1, var4, var2);
            }
        }

        if (var1 != null && var1.size == 0) {
            var1 = null;
        }

        return var1;
    }

    private static boolean canPushItem(Inventory var0, ItemStack var1, int var2, Direction var3) {
        return !var0.isItemAllowed(var2, var1) ? false : !(var0 instanceof SidedInventory) || ((SidedInventory)var0).canPushItem(var2, var1, var3);
    }

    private static boolean canPullItem(Inventory var0, ItemStack var1, int var2, Direction var3) {
        return !(var0 instanceof SidedInventory) || ((SidedInventory)var0).canPullItem(var2, var1, var3);
    }

    private static ItemStack pushItem(Inventory var0, ItemStack var1, int var2, Direction var3) {
        ItemStack var4 = var0.getItem(var2);
        if (canPushItem(var0, var1, var2, var3)) {
            boolean var5 = false;
            if (var4 == null) {
                var0.setItem(var2, var1);
                var1 = null;
                var5 = true;
            } else if (canMergeItems(var4, var1)) {
                int var6 = var1.getMaxSize() - var4.size;
                int var7 = Math.min(var1.size, var6);
                var1.size -= var7;
                var4.size += var7;
                var5 = var7 > 0;
            }

            if (var5) {
                if (var0 instanceof HopperBlockEntity) {
                    HopperBlockEntity var8 = (HopperBlockEntity)var0;
                    if (var8.canTransferNextTick()) {
                        var8.setCooldown(8);
                    }

                    var0.markDirty();
                }

                var0.markDirty();
            }
        }

        return var1;
    }

    private Inventory getTargetInventory() {
        Direction var1 = HopperBlock.getFacing(this.getBlockMetadata());
        return getInventoryAt(this.getWorld(), this.pos.getX() + var1.getOffsetX(), this.pos.getY() + var1.getOffsetY(), this.pos.getZ() + var1.getOffsetZ());
    }

    public static Inventory getInventoryAbove(Hopper var0) {
        return getInventoryAt(var0.getWorld(), var0.getX(), var0.getY() + 1.0, var0.getZ());
    }

    public static ItemEntity getItem(World var0, double var1, double var3, double var5) {
        List var7 = var0.getEntitiesOfType(ItemEntity.class, new Box(var1, var3, var5, var1 + 1.0, var3 + 1.0, var5 + 1.0), EntityFilter.ALIVE);
        return var7.size() > 0 ? (ItemEntity)var7.get(0) : null;
    }

    public static Inventory getInventoryAt(World var0, double var1, double var3, double var5) {
        Inventory var7 = null;
        int var8 = MathHelper.floor(var1);
        int var9 = MathHelper.floor(var3);
        int var10 = MathHelper.floor(var5);
        BlockPos var11 = new BlockPos(var8, var9, var10);
        BlockEntity var12 = var0.getBlockEntity(new BlockPos(var8, var9, var10));
        if (var12 instanceof Inventory) {
            var7 = (Inventory)var12;
            if (var7 instanceof ChestBlockEntity) {
                Block var13 = var0.getBlockState(new BlockPos(var8, var9, var10)).getBlock();
                if (var13 instanceof ChestBlock) {
                    var7 = ((ChestBlock)var13).getInventory(var0, var11);
                }
            }
        }

        if (var7 == null) {
            List var14 = var0.getEntities(null, new Box(var1, var3, var5, var1 + 1.0, var3 + 1.0, var5 + 1.0), EntityFilter.INVENTORY);
            if (var14.size() > 0) {
                var7 = (Inventory)var14.get(var0.random.nextInt(var14.size()));
            }
        }

        return var7;
    }

    private static boolean canMergeItems(ItemStack var0, ItemStack var1) {
        if (var0.getItem() != var1.getItem()) {
            return false;
        } else if (var0.getMetadata() != var1.getMetadata()) {
            return false;
        } else {
            return var0.size > var0.getMaxSize() ? false : ItemStack.matchesNbt(var0, var1);
        }
    }

    @Override
    public double getX() {
        return this.pos.getX();
    }

    @Override
    public double getY() {
        return this.pos.getY();
    }

    @Override
    public double getZ() {
        return this.pos.getZ();
    }

    public void setCooldown(int var1) {
        this.transferCooldown = var1;
    }

    public boolean isOnCooldown() {
        return this.transferCooldown > 0;
    }

    public boolean canTransferNextTick() {
        return this.transferCooldown <= 1;
    }

    @Override
    public String getMenuType() {
        return "minecraft:hopper";
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory var1, PlayerEntity var2) {
        return new HopperMenu(var1, this, var2);
    }

    @Override
    public int getData(int var1) {
        return 0;
    }

    @Override
    public void setData(int var1, int var2) {
    }

    @Override
    public int getDataSize() {
        return 0;
    }

    @Override
    public void clear() {
        for (int var1 = 0; var1 < this.inventory.length; var1++) {
            this.inventory[var1] = null;
        }
    }
}

