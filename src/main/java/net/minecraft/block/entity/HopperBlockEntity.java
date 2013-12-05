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
        NbtList var2 = var1.getList("Items", 10);
        this.items = new ItemStack[this.getInvSize()];
        if (var1.contains("CustomName", 8)) {
            this.customName = var1.getString("CustomName");
        }

        this.transferCooldown = var1.getInt("TransferCooldown");

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = var2.getCompound(var3);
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
                var2.add(var4);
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
                boolean var1 = false;
                if (!this.isHopperEmpty()) {
                    var1 = this.insert();
                }

                if (!this.isFull()) {
                    var1 = extract(this) || var1;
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

    private boolean isHopperEmpty() {
        for (ItemStack var4 : this.items) {
            if (var4 != null) {
                return false;
            }
        }

        return true;
    }

    private boolean isFull() {
        for (ItemStack var4 : this.items) {
            if (var4 == null || var4.count == var4.getMaxCount()) {
                return false;
            }
        }

        return true;
    }

    private boolean insert() {
        Inventory var1 = this.getOutputInventory();
        if (var1 == null) {
            return false;
        }

        int var2 = class_830.field_3061[HopperBlock.method_4775(this.getDataValue())];
        if (this.method_6522(var1, var2)) {
            return false;
        }

        for (int var3 = 0; var3 < this.getInvSize(); var3++) {
            if (this.getInvStack(var3) != null) {
                ItemStack var4 = this.getInvStack(var3).copy();
                ItemStack var5 = method_4825(var1, this.takeInvStack(var3, 1), var2);
                if (var5 == null || var5.count == 0) {
                    var1.markDirty();
                    return true;
                }

                this.setInvStack(var3, var4);
            }
        }

        return false;
    }

    private boolean method_6522(Inventory var1, int var2) {
        if (var1 instanceof SidedInventory && var2 > -1) {
            SidedInventory var7 = (SidedInventory)var1;
            int[] var8 = var7.method_5355(var2);

            for (int var9 = 0; var9 < var8.length; var9++) {
                ItemStack var6 = var7.getInvStack(var8[var9]);
                if (var6 == null || var6.count != var6.getMaxCount()) {
                    return false;
                }
            }
        } else {
            int var3 = var1.getInvSize();

            for (int var4 = 0; var4 < var3; var4++) {
                ItemStack var5 = var1.getInvStack(var4);
                if (var5 == null || var5.count != var5.getMaxCount()) {
                    return false;
                }
            }
        }

        return true;
    }

    private static boolean method_6523(Inventory var0, int var1) {
        if (var0 instanceof SidedInventory && var1 > -1) {
            SidedInventory var5 = (SidedInventory)var0;
            int[] var6 = var5.method_5355(var1);

            for (int var4 = 0; var4 < var6.length; var4++) {
                if (var5.getInvStack(var6[var4]) != null) {
                    return false;
                }
            }
        } else {
            int var2 = var0.getInvSize();

            for (int var3 = 0; var3 < var2; var3++) {
                if (var0.getInvStack(var3) != null) {
                    return false;
                }
            }
        }

        return true;
    }

    public static boolean extract(HopperProvider var0) {
        Inventory var1 = getInputInventory(var0);
        if (var1 != null) {
            byte var2 = 0;
            if (method_6523(var1, var2)) {
                return false;
            }

            if (var1 instanceof SidedInventory && var2 > -1) {
                SidedInventory var7 = (SidedInventory)var1;
                int[] var8 = var7.method_5355(var2);

                for (int var5 = 0; var5 < var8.length; var5++) {
                    if (method_4822(var0, var1, var8[var5], var2)) {
                        return true;
                    }
                }
            } else {
                int var3 = var1.getInvSize();

                for (int var4 = 0; var4 < var3; var4++) {
                    if (method_4822(var0, var1, var4, var2)) {
                        return true;
                    }
                }
            }
        } else {
            ItemEntity var6 = method_4820(var0.getEntityWorld(), var0.getX(), var0.getY() + 1.0, var0.getZ());
            if (var6 != null) {
                return extract(var0, var6);
            }
        }

        return false;
    }

    private static boolean method_4822(HopperProvider var0, Inventory var1, int var2, int var3) {
        ItemStack var4 = var1.getInvStack(var2);
        if (var4 != null && method_4830(var1, var4, var2, var3)) {
            ItemStack var5 = var4.copy();
            ItemStack var6 = method_4825(var0, var1.takeInvStack(var2, 1), -1);
            if (var6 == null || var6.count == 0) {
                var1.markDirty();
                return true;
            }

            var1.setInvStack(var2, var5);
        }

        return false;
    }

    public static boolean extract(Inventory var0, ItemEntity var1) {
        boolean var2 = false;
        if (var1 == null) {
            return false;
        }

        ItemStack var3 = var1.getItemStack().copy();
        ItemStack var4 = method_4825(var0, var3, -1);
        if (var4 != null && var4.count != 0) {
            var1.setItemStack(var4);
        } else {
            var2 = true;
            var1.remove();
        }

        return var2;
    }

    public static ItemStack method_4825(Inventory var0, ItemStack var1, int var2) {
        if (var0 instanceof SidedInventory && var2 > -1) {
            SidedInventory var6 = (SidedInventory)var0;
            int[] var7 = var6.method_5355(var2);

            for (int var5 = 0; var5 < var7.length && var1 != null && var1.count > 0; var5++) {
                var1 = method_4832(var0, var1, var7[var5], var2);
            }
        } else {
            int var3 = var0.getInvSize();

            for (int var4 = 0; var4 < var3 && var1 != null && var1.count > 0; var4++) {
                var1 = method_4832(var0, var1, var4, var2);
            }
        }

        if (var1 != null && var1.count == 0) {
            var1 = null;
        }

        return var1;
    }

    private static boolean method_4826(Inventory var0, ItemStack var1, int var2, int var3) {
        return !var0.isValidInvStack(var2, var1) ? false : !(var0 instanceof SidedInventory) || ((SidedInventory)var0).method_5353(var2, var1, var3);
    }

    private static boolean method_4830(Inventory var0, ItemStack var1, int var2, int var3) {
        return !(var0 instanceof SidedInventory) || ((SidedInventory)var0).method_5354(var2, var1, var3);
    }

    private static ItemStack method_4832(Inventory var0, ItemStack var1, int var2, int var3) {
        ItemStack var4 = var0.getInvStack(var2);
        if (method_4826(var0, var1, var2, var3)) {
            boolean var5 = false;
            if (var4 == null) {
                var0.setInvStack(var2, var1);
                var1 = null;
                var5 = true;
            } else if (canMergeItems(var4, var1)) {
                int var6 = var1.getMaxCount() - var4.count;
                int var7 = Math.min(var1.count, var6);
                var1.count -= var7;
                var4.count += var7;
                var5 = var7 > 0;
            }

            if (var5) {
                if (var0 instanceof HopperBlockEntity) {
                    ((HopperBlockEntity)var0).setCooldown(8);
                    var0.markDirty();
                }

                var0.markDirty();
            }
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
            ItemEntity.class, Box.method_22400().method_22403(var1, var3, var5, var1 + 1.0, var3 + 1.0, var5 + 1.0), EntityPredicate.VALID_ENTITY
        );
        return var7.size() > 0 ? (ItemEntity)var7.get(0) : null;
    }

    public static Inventory getInventoryAt(World var0, double var1, double var3, double var5) {
        Inventory var7 = null;
        int var8 = MathHelper.floor(var1);
        int var9 = MathHelper.floor(var3);
        int var10 = MathHelper.floor(var5);
        BlockEntity var11 = var0.getBlockEntity(var8, var9, var10);
        if (var11 != null && var11 instanceof Inventory) {
            var7 = (Inventory)var11;
            if (var7 instanceof ChestBlockEntity) {
                Block var12 = var0.getBlock(var8, var9, var10);
                if (var12 instanceof ChestBlock) {
                    var7 = ((ChestBlock)var12).method_4746(var0, var8, var9, var10);
                }
            }
        }

        if (var7 == null) {
            List var13 = var0.getEntitiesIn(
                null, Box.method_22400().method_22403(var1, var3, var5, var1 + 1.0, var3 + 1.0, var5 + 1.0), EntityPredicate.VALID_INVENTORIES
            );
            if (var13 != null && var13.size() > 0) {
                var7 = (Inventory)var13.get(var0.random.nextInt(var13.size()));
            }
        }

        return var7;
    }

    private static boolean canMergeItems(ItemStack var0, ItemStack var1) {
        if (var0.getItem() != var1.getItem()) {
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

