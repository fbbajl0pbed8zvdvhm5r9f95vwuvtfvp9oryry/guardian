package net.minecraft.entity.vehicle;

import java.util.List;
import net.minecraft.class_2638;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.predicate.EntityPredicate;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.HopperScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.HopperProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class HopperMinecartEntity extends StorageMinecartEntity implements HopperProvider {
    private boolean enabled = true;
    private int transferCooldown = -1;
    private BlockPos currentBlockPos = BlockPos.ORIGIN;

    public HopperMinecartEntity(World var1) {
        super(var1);
    }

    public HopperMinecartEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    public class_2638 method_11169() {
        return class_2638.HOPPER;
    }

    @Override
    public BlockState getDefaultContainedBlock() {
        return Blocks.HOPPER.getDefaultState();
    }

    @Override
    public int getDefaultBlockOffset() {
        return 1;
    }

    @Override
    public int getInvSize() {
        return 5;
    }

    @Override
    public boolean openInventory(PlayerEntity var1) {
        if (!this.world.isClient) {
            var1.openInventory(this);
        }

        return true;
    }

    @Override
    public void onActivatorRail(int var1, int var2, int var3, boolean var4) {
        boolean var5 = !var4;
        if (var5 != this.isEnabled()) {
            this.setEnabled(var5);
        }
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean var1) {
        this.enabled = var1;
    }

    @Override
    public World getEntityWorld() {
        return this.world;
    }

    @Override
    public double getX() {
        return this.x;
    }

    @Override
    public double getY() {
        return this.y + 0.5;
    }

    @Override
    public double getZ() {
        return this.z;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.world.isClient && this.isAlive() && this.isEnabled()) {
            BlockPos var1 = new BlockPos(this);
            if (var1.equals(this.currentBlockPos)) {
                this.transferCooldown--;
            } else {
                this.setTransferCooldown(0);
            }

            if (!this.isCoolingDown()) {
                this.setTransferCooldown(0);
                if (this.canOperate()) {
                    this.setTransferCooldown(4);
                    this.markDirty();
                }
            }
        }
    }

    public boolean canOperate() {
        if (HopperBlockEntity.extract(this)) {
            return true;
        }

        List var1 = this.world.getEntitiesInBox(ItemEntity.class, this.getBoundingBox().expand(0.25, 0.0, 0.25), EntityPredicate.VALID_ENTITY);
        if (var1.size() > 0) {
            HopperBlockEntity.extract(this, (ItemEntity)var1.get(0));
        }

        return false;
    }

    @Override
    public void dropItems(DamageSource var1) {
        super.dropItems(var1);
        if (this.world.getGameRules().getBoolean("doEntityDrops")) {
            this.dropItem(Item.fromBlock(Blocks.HOPPER), 1, 0.0F);
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putInt("TransferCooldown", this.transferCooldown);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.transferCooldown = var1.getInt("TransferCooldown");
    }

    public void setTransferCooldown(int var1) {
        this.transferCooldown = var1;
    }

    public boolean isCoolingDown() {
        return this.transferCooldown > 0;
    }

    @Override
    public String getId() {
        return "minecraft:hopper";
    }

    @Override
    public ScreenHandler createScreenHandler(PlayerInventory var1, PlayerEntity var2) {
        return new HopperScreenHandler(var1, this, var2);
    }
}

