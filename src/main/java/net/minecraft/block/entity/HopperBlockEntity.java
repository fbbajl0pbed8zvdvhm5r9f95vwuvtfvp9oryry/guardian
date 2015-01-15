package net.minecraft.block.entity;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.predicate.EntityPredicate;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.screen.HopperScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.HopperProvider;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class HopperBlockEntity extends LockableContainerBlockEntity implements HopperProvider, Tickable {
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
    public String getTranslationKey() {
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
        return this.world.getBlockEntity(this.pos) != this
            ? false
            : !(var1.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public void onInvOpen(PlayerEntity var1) {
    }

    @Override
    public void onInvClose(PlayerEntity var1) {
    }

    @Override
    public boolean isValidInvStack(int var1, ItemStack var2) {
        return true;
    }

    @Override
    public void tick() {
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
            if (var4 == null || var4.count != var4.getMaxCount()) {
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

        Direction var2 = HopperBlock.getDirection(this.getDataValue()).getOpposite();
        if (this.isInventoryFull(var1, var2)) {
            return false;
        }

        for (int var3 = 0; var3 < this.getInvSize(); var3++) {
            if (this.getInvStack(var3) != null) {
                ItemStack var4 = this.getInvStack(var3).copy();
                ItemStack var5 = transfer(var1, this.takeInvStack(var3, 1), var2);
                if (var5 == null || var5.count == 0) {
                    var1.markDirty();
                    return true;
                }

                this.setInvStack(var3, var4);
            }
        }

        return false;
    }

    private boolean isInventoryFull(Inventory var1, Direction var2) {
        if (var1 instanceof SidedInventory) {
            SidedInventory var3 = (SidedInventory)var1;
            int[] var4 = var3.getAvailableSlots(var2);

            for (int var5 = 0; var5 < var4.length; var5++) {
                ItemStack var6 = var3.getInvStack(var4[var5]);
                if (var6 == null || var6.count != var6.getMaxCount()) {
                    return false;
                }
            }
        } else {
            int var7 = var1.getInvSize();

            for (int var8 = 0; var8 < var7; var8++) {
                ItemStack var9 = var1.getInvStack(var8);
                if (var9 == null || var9.count != var9.getMaxCount()) {
                    return false;
                }
            }
        }

        return true;
    }

    private static boolean isInventoryEmpty(Inventory var0, Direction var1) {
        if (var0 instanceof SidedInventory) {
            SidedInventory var2 = (SidedInventory)var0;
            int[] var3 = var2.getAvailableSlots(var1);

            for (int var4 = 0; var4 < var3.length; var4++) {
                if (var2.getInvStack(var3[var4]) != null) {
                    return false;
                }
            }
        } else {
            int var5 = var0.getInvSize();

            for (int var6 = 0; var6 < var5; var6++) {
                if (var0.getInvStack(var6) != null) {
                    return false;
                }
            }
        }

        return true;
    }

    public static boolean extract(HopperProvider var0) {
        Inventory var1 = getInputInventory(var0);
        if (var1 != null) {
            Direction var2 = Direction.DOWN;
            if (isInventoryEmpty(var1, var2)) {
                return false;
            }

            if (var1 instanceof SidedInventory) {
                SidedInventory var3 = (SidedInventory)var1;
                int[] var4 = var3.getAvailableSlots(var2);

                for (int var5 = 0; var5 < var4.length; var5++) {
                    if (extract(var0, var1, var4[var5], var2)) {
                        return true;
                    }
                }
            } else {
                int var7 = var1.getInvSize();

                for (int var9 = 0; var9 < var7; var9++) {
                    if (extract(var0, var1, var9, var2)) {
                        return true;
                    }
                }
            }
        } else {
            for (ItemEntity var8 : getInputItemEntities(var0.getEntityWorld(), var0.getX(), var0.getY() + 1.0, var0.getZ())) {
                if (extract(var0, var8)) {
                    return true;
                }
            }
        }

        return false;
    }

    private static boolean extract(HopperProvider var0, Inventory var1, int var2, Direction var3) {
        ItemStack var4 = var1.getInvStack(var2);
        if (var4 != null && canExtract(var1, var4, var2, var3)) {
            ItemStack var5 = var4.copy();
            ItemStack var6 = transfer(var0, var1.takeInvStack(var2, 1), null);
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
        ItemStack var4 = transfer(var0, var3, null);
        if (var4 != null && var4.count != 0) {
            var1.setItemStack(var4);
        } else {
            var2 = true;
            var1.remove();
        }

        return var2;
    }

    public static ItemStack transfer(Inventory var0, ItemStack var1, Direction var2) {
        if (var0 instanceof SidedInventory && var2 != null) {
            SidedInventory var6 = (SidedInventory)var0;
            int[] var7 = var6.getAvailableSlots(var2);

            for (int var5 = 0; var5 < var7.length && var1 != null && var1.count > 0; var5++) {
                var1 = transfer(var0, var1, var7[var5], var2);
            }
        } else {
            int var3 = var0.getInvSize();

            for (int var4 = 0; var4 < var3 && var1 != null && var1.count > 0; var4++) {
                var1 = transfer(var0, var1, var4, var2);
            }
        }

        if (var1 != null && var1.count == 0) {
            var1 = null;
        }

        return var1;
    }

    private static boolean canInsert(Inventory var0, ItemStack var1, int var2, Direction var3) {
        return !var0.isValidInvStack(var2, var1) ? false : !(var0 instanceof SidedInventory) || ((SidedInventory)var0).canInsertInvStack(var2, var1, var3);
    }

    private static boolean canExtract(Inventory var0, ItemStack var1, int var2, Direction var3) {
        return !(var0 instanceof SidedInventory) || ((SidedInventory)var0).canExtractInvStack(var2, var1, var3);
    }

    private static ItemStack transfer(Inventory var0, ItemStack var1, int var2, Direction var3) {
        ItemStack var4 = var0.getInvStack(var2);
        if (canInsert(var0, var1, var2, var3)) {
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
                    HopperBlockEntity var8 = (HopperBlockEntity)var0;
                    if (var8.isReady()) {
                        var8.setCooldown(8);
                    }

                    var0.markDirty();
                }

                var0.markDirty();
            }
        }

        return var1;
    }

    private Inventory getOutputInventory() {
        Direction var1 = HopperBlock.getDirection(this.getDataValue());
        return getInventoryAt(
            this.getEntityWorld(), this.pos.getX() + var1.getOffsetX(), this.pos.getY() + var1.getOffsetY(), this.pos.getZ() + var1.getOffsetZ()
        );
    }

    public static Inventory getInputInventory(HopperProvider var0) {
        return getInventoryAt(var0.getEntityWorld(), var0.getX(), var0.getY() + 1.0, var0.getZ());
    }

    public static List getInputItemEntities(World var0, double var1, double var3, double var5) {
        return var0.getEntitiesInBox(
            ItemEntity.class, new Box(var1 - 0.5, var3 - 0.5, var5 - 0.5, var1 + 0.5, var3 + 0.5, var5 + 0.5), EntityPredicate.VALID_ENTITY
        );
    }

    public static Inventory getInventoryAt(World var0, double var1, double var3, double var5) {
        Inventory var7 = null;
        int var8 = MathHelper.floor(var1);
        int var9 = MathHelper.floor(var3);
        int var10 = MathHelper.floor(var5);
        BlockPos var11 = new BlockPos(var8, var9, var10);
        Block var12 = var0.getBlockState(var11).getBlock();
        if (!var12.hasBlockEntity()) {
            BlockEntity var13 = var0.getBlockEntity(var11);
            if (var13 instanceof Inventory) {
                var7 = (Inventory)var13;
                if (var7 instanceof ChestBlockEntity && var12 instanceof ChestBlock) {
                    var7 = ((ChestBlock)var12).createScreenHandlerFactory(var0, var11);
                }
            }
        }

        if (var7 == null) {
            List var14 = var0.getEntitiesIn(null, new Box(var1, var3, var5, var1 + 1.0, var3 + 1.0, var5 + 1.0), EntityPredicate.VALID_INVENTORY);
            if (var14.size() > 0) {
                var7 = (Inventory)var14.get(var0.random.nextInt(var14.size()));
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
        return this.pos.getX() + 0.5;
    }

    @Override
    public double getY() {
        return this.pos.getY() + 0.5;
    }

    @Override
    public double getZ() {
        return this.pos.getZ() + 0.5;
    }

    public void setCooldown(int var1) {
        this.transferCooldown = var1;
    }

    public boolean needsCooldown() {
        return this.transferCooldown > 0;
    }

    public boolean isReady() {
        return this.transferCooldown <= 1;
    }

    @Override
    public String getId() {
        return "minecraft:hopper";
    }

    @Override
    public ScreenHandler createScreenHandler(PlayerInventory var1, PlayerEntity var2) {
        return new HopperScreenHandler(var1, this, var2);
    }

    @Override
    public int getProperty(int var1) {
        return 0;
    }

    @Override
    public void setProperty(int var1, int var2) {
    }

    @Override
    public int getProperties() {
        return 0;
    }

    @Override
    public void clear() {
        for (int var1 = 0; var1 < this.items.length; var1++) {
            this.items[var1] = null;
        }
    }
}

