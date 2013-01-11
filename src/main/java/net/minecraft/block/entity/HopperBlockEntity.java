package net.minecraft.block.entity;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.HopperBlock;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Directions;

public class HopperBlockEntity extends BlockEntity implements Inventory {
    private static final EntityFilter TARGET_INVENTORY_FILTER = new HopperBlockEntity__61567270();
    private ItemStack[] inventory = new ItemStack[5];
    private int transferCooldown = -1;
    private String customName;

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        NbtList var2 = var1.getList("Items");
        this.inventory = new ItemStack[this.getSize()];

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
            if (this.transferCooldown == -1) {
                this.transferCooldown = this.x + this.z << 8 + this.y << 16;
            }

            if (this.transferCooldown++ % 7 == 0) {
                if (HopperBlock.isEnabled(this.getBlockMetadata())) {
                    boolean var1 = this.pushItem() | this.pullItem();
                    if (var1) {
                        this.markDirty();
                    }
                }
            }
        }
    }

    private boolean pushItem() {
        int var1 = this.getFirstAvailableSlot(this, -1);
        boolean var2 = false;
        if (var1 > -1) {
            Inventory var3 = this.getTargetInventory();
            if (var3 != null) {
                ItemStack var4 = this.getItem(var1).copy();
                ItemStack var5 = this.pushItem(var3, this.removeItem(var1, 1), Directions.OPPOSITE[HopperBlock.getFacing(this.getBlockMetadata())]);
                if (var5 != null && var5.size != 0) {
                    this.setItem(var1, var4);
                } else {
                    var2 = true;
                    var3.markDirty();
                }
            }
        }

        return var2;
    }

    private boolean pullItem() {
        boolean var1 = false;
        Inventory var2 = this.getInventoryAbove();
        if (var2 != null) {
            int var3 = this.getFirstAvailableSlot(var2, 0);
            if (var3 > -1) {
                ItemStack var4 = var2.getItem(var3).copy();
                ItemStack var5 = this.pushItem(this, var2.removeItem(var3, 1), -1);
                if (var5 != null && var5.size != 0) {
                    var2.setItem(var3, var4);
                } else {
                    var1 = true;
                    var2.markDirty();
                }
            }
        } else {
            ItemEntity var6 = this.getItem(this.x, this.y + 1, this.z);
            if (var6 != null) {
                ItemStack var7 = var6.getItem().copy();
                ItemStack var8 = this.pushItem(this, var7, -1);
                if (var8 != null && var8.size != 0) {
                    var6.setItem(var8);
                } else {
                    var1 = true;
                    var6.remove();
                }
            }
        }

        return var1;
    }

    private int getFirstAvailableSlot(Inventory var1, int var2) {
        int var3 = 0;
        int var4 = var1.getSize();
        if (var1 instanceof SidedInventory && var2 > -1) {
            SidedInventory var5 = (SidedInventory)var1;
            var3 = var5.getFirstSlot(var2);
            var4 = Math.min(var4, var3 + var5.getSlotCount(var2));
        }

        for (int var6 = var3; var6 < var4; var6++) {
            if (var1.getItem(var6) != null) {
                return var6;
            }
        }

        return -1;
    }

    public ItemStack pushItem(Inventory var1, ItemStack var2, int var3) {
        int var4 = 0;
        int var5 = var1.getSize();
        if (var1 instanceof SidedInventory && var3 > -1) {
            SidedInventory var6 = (SidedInventory)var1;
            var4 = var6.getFirstSlot(var3);
            var5 = Math.min(var5, var4 + var6.getSlotCount(var3));
        }

        for (int var10 = var4; var10 < var5 && var2 != null && var2.size > 0; var10++) {
            ItemStack var7 = var1.getItem(var10);
            if (var1.isItemAllowed(var10, var2)) {
                if (var7 == null) {
                    var1.setItem(var10, var2);
                    var2 = null;
                } else if (this.canMergeItems(var7, var2)) {
                    int var8 = var2.getMaxSize() - var7.size;
                    int var9 = Math.min(var2.size, var8);
                    var2.size -= var9;
                    var7.size += var9;
                }
            }
        }

        if (var2 != null && var2.size == 0) {
            var2 = null;
        }

        return var2;
    }

    private Inventory getTargetInventory() {
        int var1 = HopperBlock.getFacing(this.getBlockMetadata());
        return this.getInventoryAt(this.x + Directions.X_OFFSET[var1], this.y + Directions.Y_OFFSET[var1], this.z + Directions.Z_OFFSET[var1]);
    }

    private Inventory getInventoryAbove() {
        return this.getInventoryAt(this.x, this.y + 1, this.z);
    }

    private ItemEntity getItem(int var1, int var2, int var3) {
        List var4 = this.world.getEntitiesOfType(ItemEntity.class, Box.getPool().create(var1, var2, var3, var1 + 1, var2 + 1, var3 + 1), EntityFilter.ALIVE);
        return var4.size() > 0 ? (ItemEntity)var4.get(0) : null;
    }

    private Inventory getInventoryAt(int var1, int var2, int var3) {
        Inventory var4 = null;
        if (var4 == null) {
            BlockEntity var5 = this.world.getBlockEntity(var1, var2, var3);
            if (var5 != null && var5 instanceof Inventory) {
                var4 = (Inventory)var5;
                if (var4 instanceof ChestBlockEntity) {
                    var4 = Block.CHEST.getInventory(this.world, var1, var2, var3);
                }
            }
        }

        if (var4 == null) {
            List var6 = this.world.getEntities(null, Box.getPool().create(var1, var2, var3, var1 + 1, var2 + 1, var3 + 1), TARGET_INVENTORY_FILTER);
            if (var6 != null && var6.size() > 0) {
                var4 = (Inventory)var6.get(this.world.random.nextInt(var6.size()));
            }
        }

        return var4;
    }

    private boolean canMergeItems(ItemStack var1, ItemStack var2) {
        if (var1.id != var2.id) {
            return false;
        } else if (var1.getMetadata() != var2.getMetadata()) {
            return false;
        } else {
            return var1.size > var1.getMaxSize() ? false : ItemStack.matchesNbt(var1, var2);
        }
    }
}

