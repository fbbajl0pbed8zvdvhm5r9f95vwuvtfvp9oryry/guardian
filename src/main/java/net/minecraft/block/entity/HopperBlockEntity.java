package net.minecraft.block.entity;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.inventory.Hopper;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Directions;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class HopperBlockEntity extends BlockEntity implements Hopper {
    private ItemStack[] inventory = new ItemStack[5];
    private String customName;
    private int transferCooldown = -1;

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        NbtList var2 = var1.getList("Items");
        this.inventory = new ItemStack[this.getSize()];
        if (var1.contains("CustomName")) {
            this.customName = var1.getString("CustomName");
        }

        this.transferCooldown = var1.getInt("TransferCooldown");

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = (NbtCompound)var2.get(var3);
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
    public String getInventoryName() {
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
        return this.world.getBlockEntity(this.x, this.y, this.z) != this ? false : !(var1.squaredDistanceTo(this.x + 0.5, this.y + 0.5, this.z + 0.5) > 64.0);
    }

    @Override
    public void onOpen() {
    }

    @Override
    public void onClose() {
    }

    @Override
    public boolean isItemAllowed(int var1, ItemStack var2) {
        return true;
    }

    @Override
    public void tick() {
        if (this.world != null && !this.world.isMultiplayer) {
            this.transferCooldown--;
            if (!this.isOnCooldown()) {
                this.setCooldown(0);
                this.transferItems();
            }
        }
    }

    public boolean transferItems() {
        if (this.world != null && !this.world.isMultiplayer) {
            if (!this.isOnCooldown() && HopperBlock.isEnabled(this.getBlockMetadata())) {
                boolean var1 = this.pushItem() | pullItem(this);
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

    private boolean pushItem() {
        int var1 = getFirstAvailableSlot(this, -1);
        boolean var2 = false;
        if (var1 > -1) {
            Inventory var3 = this.getTargetInventory();
            if (var3 != null) {
                ItemStack var4 = this.getItem(var1).copy();
                ItemStack var5 = pushItem(var3, this.removeItem(var1, 1), Directions.OPPOSITE[HopperBlock.getFacing(this.getBlockMetadata())]);
                if (var5 != null && var5.size != 0) {
                    this.setItem(var1, var4);
                } else {
                    var2 |= true;
                    var3.markDirty();
                }
            }
        }

        return var2;
    }

    public static boolean pullItem(Hopper var0) {
        boolean var1 = false;
        Inventory var2 = getInventoryAbove(var0);
        if (var2 != null) {
            byte var3 = 0;
            int var4 = 0;
            int var5 = var2.getSize();
            if (var2 instanceof SidedInventory && var3 > -1) {
                SidedInventory var6 = (SidedInventory)var2;
                var4 = var6.getFirstSlot(var3);
                var5 = Math.min(var5, var4 + var6.getSlotCount(var3));
            }

            for (int var11 = var4; var11 < var5 && !var1; var11++) {
                ItemStack var7 = var2.getItem(var11);
                if (var7 != null) {
                    ItemStack var8 = var7.copy();
                    ItemStack var9 = pushItem(var0, var2.removeItem(var11, 1), -1);
                    if (var9 != null && var9.size != 0) {
                        var2.setItem(var11, var8);
                    } else {
                        var1 |= true;
                        var2.markDirty();
                    }
                }
            }
        } else {
            ItemEntity var10 = getItem(var0.getWorld(), var0.getX(), var0.getY() + 1.0, var0.getZ());
            if (var10 != null) {
                var1 |= pickUpItem(var0, var10);
            }
        }

        return var1;
    }

    public static boolean pickUpItem(Inventory var0, ItemEntity var1) {
        boolean var2 = false;
        if (var1 == null) {
            return false;
        }

        ItemStack var3 = var1.getItem().copy();
        ItemStack var4 = pushItem(var0, var3, -1);
        if (var4 != null && var4.size != 0) {
            var1.setItem(var4);
        } else {
            var2 = true;
            var1.remove();
        }

        return var2;
    }

    public static int getFirstAvailableSlot(Inventory var0, int var1) {
        int var2 = 0;
        int var3 = var0.getSize();
        if (var0 instanceof SidedInventory && var1 > -1) {
            SidedInventory var4 = (SidedInventory)var0;
            var2 = var4.getFirstSlot(var1);
            var3 = Math.min(var3, var2 + var4.getSlotCount(var1));
        }

        for (int var5 = var2; var5 < var3; var5++) {
            if (var0.getItem(var5) != null) {
                return var5;
            }
        }

        return -1;
    }

    public static ItemStack pushItem(Inventory var0, ItemStack var1, int var2) {
        int var3 = 0;
        int var4 = var0.getSize();
        if (var0 instanceof SidedInventory && var2 > -1) {
            SidedInventory var5 = (SidedInventory)var0;
            var3 = var5.getFirstSlot(var2);
            var4 = Math.min(var4, var3 + var5.getSlotCount(var2));
        }

        for (int var10 = var3; var10 < var4 && var1 != null && var1.size > 0; var10++) {
            ItemStack var6 = var0.getItem(var10);
            if (var0.isItemAllowed(var10, var1)) {
                boolean var7 = false;
                if (var6 == null) {
                    var0.setItem(var10, var1);
                    var1 = null;
                    var7 = true;
                } else if (canMergeItems(var6, var1)) {
                    int var8 = var1.getMaxSize() - var6.size;
                    int var9 = Math.min(var1.size, var8);
                    var1.size -= var9;
                    var6.size += var9;
                    var7 = var9 > 0;
                }

                if (var7) {
                    if (var0 instanceof HopperBlockEntity) {
                        ((HopperBlockEntity)var0).setCooldown(8);
                    }

                    var0.markDirty();
                }
            }
        }

        if (var1 != null && var1.size == 0) {
            var1 = null;
        }

        return var1;
    }

    private Inventory getTargetInventory() {
        int var1 = HopperBlock.getFacing(this.getBlockMetadata());
        return getInventoryAt(this.getWorld(), this.x + Directions.X_OFFSET[var1], this.y + Directions.Y_OFFSET[var1], this.z + Directions.Z_OFFSET[var1]);
    }

    public static Inventory getInventoryAbove(Hopper var0) {
        return getInventoryAt(var0.getWorld(), var0.getX(), var0.getY() + 1.0, var0.getZ());
    }

    public static ItemEntity getItem(World var0, double var1, double var3, double var5) {
        List var7 = var0.getEntitiesOfType(ItemEntity.class, Box.getPool().create(var1, var3, var5, var1 + 1.0, var3 + 1.0, var5 + 1.0), EntityFilter.ALIVE);
        return var7.size() > 0 ? (ItemEntity)var7.get(0) : null;
    }

    public static Inventory getInventoryAt(World var0, double var1, double var3, double var5) {
        Inventory var7 = null;
        int var8 = MathHelper.floor(var1);
        int var9 = MathHelper.floor(var3);
        int var10 = MathHelper.floor(var5);
        if (var7 == null) {
            BlockEntity var11 = var0.getBlockEntity(var8, var9, var10);
            if (var11 != null && var11 instanceof Inventory) {
                var7 = (Inventory)var11;
                if (var7 instanceof ChestBlockEntity) {
                    int var12 = var0.getBlock(var8, var9, var10);
                    Block var13 = Block.BY_ID[var12];
                    if (var13 instanceof ChestBlock) {
                        var7 = ((ChestBlock)var13).getInventory(var0, var8, var9, var10);
                    }
                }
            }
        }

        if (var7 == null) {
            List var14 = var0.getEntities(null, Box.getPool().create(var1, var3, var5, var1 + 1.0, var3 + 1.0, var5 + 1.0), EntityFilter.INVENTORY);
            if (var14 != null && var14.size() > 0) {
                var7 = (Inventory)var14.get(var0.random.nextInt(var14.size()));
            }
        }

        return var7;
    }

    private static boolean canMergeItems(ItemStack var0, ItemStack var1) {
        if (var0.id != var1.id) {
            return false;
        } else if (var0.getMetadata() != var1.getMetadata()) {
            return false;
        } else {
            return var0.size > var0.getMaxSize() ? false : ItemStack.matchesNbt(var0, var1);
        }
    }

    @Override
    public double getX() {
        return this.x;
    }

    @Override
    public double getY() {
        return this.y;
    }

    @Override
    public double getZ() {
        return this.z;
    }

    public void setCooldown(int var1) {
        this.transferCooldown = var1;
    }

    public boolean isOnCooldown() {
        return this.transferCooldown > 0;
    }
}

