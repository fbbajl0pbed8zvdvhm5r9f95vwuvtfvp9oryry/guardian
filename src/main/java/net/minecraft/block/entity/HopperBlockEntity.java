package net.minecraft.block.entity;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.predicate.EntityPredicate;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.HopperProvider;
import net.minecraft.util.class_830;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class HopperBlockEntity extends BlockEntity implements HopperProvider {
    private ItemStack[] items = new ItemStack[5];
    private String customName;
    private int transferCooldown = -1;

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        NbtList var2 = var1.getList("Items");
        this.items = new ItemStack[this.getInvSize()];
        if (var1.contains("CustomName")) {
            this.customName = var1.getString("CustomName");
        }

        this.transferCooldown = var1.getInt("TransferCooldown");

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = (NbtCompound)var2.getItem(var3);
            byte var5 = var4.getByte("Slot");
            if (var5 >= 0 && var5 < this.items.length) {
                this.items[var5] = ItemStack.fromNbt(var4);
            }
        }
    }

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.items.length; var3++) {
            if (this.items[var3] != null) {
                NbtCompound var4 = new NbtCompound();
                var4.putByte("Slot", (byte)var3);
                this.items[var3].toNbt(var4);
                var2.addItem(var4);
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
    public int getInvSize() {
        return this.items.length;
    }

    @Override
    public ItemStack getInvStack(int var1) {
        return this.items[var1];
    }

    @Override
    public ItemStack takeInvStack(int var1, int var2) {
        if (this.items[var1] != null) {
            if (this.items[var1].count <= var2) {
                ItemStack var4 = this.items[var1];
                this.items[var1] = null;
                return var4;
            }

            ItemStack var3 = this.items[var1].split(var2);
            if (this.items[var1].count == 0) {
                this.items[var1] = null;
            }

            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeInvStack(int var1) {
        if (this.items[var1] != null) {
            ItemStack var2 = this.items[var1];
            this.items[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setInvStack(int var1, ItemStack var2) {
        this.items[var1] = var2;
        if (var2 != null && var2.count > this.getInvMaxStackAmount()) {
            var2.count = this.getInvMaxStackAmount();
        }
    }

    @Override
    public String getInvName() {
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
    public int getInvMaxStackAmount() {
        return 64;
    }

    @Override
    public boolean canPlayerUseInv(PlayerEntity var1) {
        return this.world.getBlockEntity(this.x, this.y, this.z) != this ? false : !(var1.squaredDistanceTo(this.x + 0.5, this.y + 0.5, this.z + 0.5) > 64.0);
    }

    @Override
    public void method_2390() {
    }

    @Override
    public void method_2387() {
    }

    @Override
    public boolean isValidInvStack(int var1, ItemStack var2) {
        return true;
    }

    @Override
    public void method_545() {
        if (this.world != null && !this.world.isClient) {
            this.transferCooldown--;
            if (!this.needsCooldown()) {
                this.setCooldown(0);
                this.insertAndExtract();
            }
        }
    }

    public boolean insertAndExtract() {
        if (this.world != null && !this.world.isClient) {
            if (!this.needsCooldown() && HopperBlock.isEnabled(this.getDataValue())) {
                boolean var1 = this.insert() | extract(this);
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

    private boolean insert() {
        int var1 = method_21873(this, -1);
        boolean var2 = false;
        if (var1 > -1) {
            Inventory var3 = this.getOutputInventory();
            if (var3 != null) {
                ItemStack var4 = this.getInvStack(var1).copy();
                ItemStack var5 = method_4825(var3, this.takeInvStack(var1, 1), class_830.field_3061[HopperBlock.method_4775(this.getDataValue())]);
                if (var5 != null && var5.count != 0) {
                    this.setInvStack(var1, var4);
                } else {
                    var2 |= true;
                    var3.markDirty();
                }
            }
        }

        return var2;
    }

    public static boolean extract(HopperProvider var0) {
        boolean var1 = false;
        Inventory var2 = getInputInventory(var0);
        if (var2 != null) {
            byte var3 = 0;
            int var4 = 0;
            int var5 = var2.getInvSize();
            if (var2 instanceof SidedInventory && var3 > -1) {
                SidedInventory var6 = (SidedInventory)var2;
                var4 = var6.method_5355(var3);
                var5 = Math.min(var5, var4 + var6.method_21872(var3));
            }

            for (int var11 = var4; var11 < var5 && !var1; var11++) {
                ItemStack var7 = var2.getInvStack(var11);
                if (var7 != null) {
                    ItemStack var8 = var7.copy();
                    ItemStack var9 = method_4825(var0, var2.takeInvStack(var11, 1), -1);
                    if (var9 != null && var9.count != 0) {
                        var2.setInvStack(var11, var8);
                    } else {
                        var1 |= true;
                        var2.markDirty();
                    }
                }
            }
        } else {
            ItemEntity var10 = method_4820(var0.getEntityWorld(), var0.getX(), var0.getY() + 1.0, var0.getZ());
            if (var10 != null) {
                var1 |= extract(var0, var10);
            }
        }

        return var1;
    }

    public static boolean extract(Inventory var0, ItemEntity var1) {
        boolean var2 = false;
        if (var1 == null) {
            return false;
        }

        ItemStack var3 = var1.method_4548().copy();
        ItemStack var4 = method_4825(var0, var3, -1);
        if (var4 != null && var4.count != 0) {
            var1.setItemStack(var4);
        } else {
            var2 = true;
            var1.remove();
        }

        return var2;
    }

    public static int method_21873(Inventory var0, int var1) {
        int var2 = 0;
        int var3 = var0.getInvSize();
        if (var0 instanceof SidedInventory && var1 > -1) {
            SidedInventory var4 = (SidedInventory)var0;
            var2 = var4.method_5355(var1);
            var3 = Math.min(var3, var2 + var4.method_21872(var1));
        }

        for (int var5 = var2; var5 < var3; var5++) {
            if (var0.getInvStack(var5) != null) {
                return var5;
            }
        }

        return -1;
    }

    public static ItemStack method_4825(Inventory var0, ItemStack var1, int var2) {
        int var3 = 0;
        int var4 = var0.getInvSize();
        if (var0 instanceof SidedInventory && var2 > -1) {
            SidedInventory var5 = (SidedInventory)var0;
            var3 = var5.method_5355(var2);
            var4 = Math.min(var4, var3 + var5.method_21872(var2));
        }

        for (int var10 = var3; var10 < var4 && var1 != null && var1.count > 0; var10++) {
            ItemStack var6 = var0.getInvStack(var10);
            if (var0.isValidInvStack(var10, var1)) {
                boolean var7 = false;
                if (var6 == null) {
                    var0.setInvStack(var10, var1);
                    var1 = null;
                    var7 = true;
                } else if (canMergeItems(var6, var1)) {
                    int var8 = var1.getMaxCount() - var6.count;
                    int var9 = Math.min(var1.count, var8);
                    var1.count -= var9;
                    var6.count += var9;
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

        if (var1 != null && var1.count == 0) {
            var1 = null;
        }

        return var1;
    }

    private Inventory getOutputInventory() {
        int var1 = HopperBlock.method_4775(this.getDataValue());
        return getInventoryAt(
            this.getEntityWorld(), this.x + class_830.field_3062[var1], this.y + class_830.field_3063[var1], this.z + class_830.field_3064[var1]
        );
    }

    public static Inventory getInputInventory(HopperProvider var0) {
        return getInventoryAt(var0.getEntityWorld(), var0.getX(), var0.getY() + 1.0, var0.getZ());
    }

    public static ItemEntity method_4820(World var0, double var1, double var3, double var5) {
        List var7 = var0.getEntitiesInBox(
            ItemEntity.class, Box.getLocalPool().getOrCreate(var1, var3, var5, var1 + 1.0, var3 + 1.0, var5 + 1.0), EntityPredicate.VALID_ENTITY
        );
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
                    Block var13 = Block.BLOCKS[var12];
                    if (var13 instanceof ChestBlock) {
                        var7 = ((ChestBlock)var13).method_4746(var0, var8, var9, var10);
                    }
                }
            }
        }

        if (var7 == null) {
            List var14 = var0.getEntitiesIn(
                null, Box.getLocalPool().getOrCreate(var1, var3, var5, var1 + 1.0, var3 + 1.0, var5 + 1.0), EntityPredicate.VALID_INVENTORIES
            );
            if (var14 != null && var14.size() > 0) {
                var7 = (Inventory)var14.get(var0.random.nextInt(var14.size()));
            }
        }

        return var7;
    }

    private static boolean canMergeItems(ItemStack var0, ItemStack var1) {
        if (var0.id != var1.id) {
            return false;
        } else if (var0.getData() != var1.getData()) {
            return false;
        } else {
            return var0.count > var0.getMaxCount() ? false : ItemStack.equalsIgnoreDamage(var0, var1);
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

    public boolean needsCooldown() {
        return this.transferCooldown > 0;
    }
}

