package net.minecraft.entity.vehicle;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Hopper;
import net.minecraft.inventory.menu.HopperMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class HopperMinecartEntity extends InventoryMinecartEntity implements Hopper {
    private boolean enabled = true;
    private int transferCooldown = -1;
    private final BlockPos f_63105603 = BlockPos.ORIGIN;

    public HopperMinecartEntity(World world) {
        super(world);
    }

    public HopperMinecartEntity(World world, double d, double e, double f) {
        super(world, d, e, f);
    }

    @Override
    public MinecartEntity.Type getMinecartType() {
        return MinecartEntity.Type.HOPPER;
    }

    @Override
    public BlockState getDefaultDisplayBlock() {
        return Blocks.HOPPER.defaultState();
    }

    @Override
    public int getDefaultDisplayBlockOffset() {
        return 1;
    }

    @Override
    public int getSize() {
        return 5;
    }

    @Override
    public boolean interact(PlayerEntity playerEntity, @Nullable ItemStack itemStack, InteractionHand interactionHand) {
        if (!this.world.isClient) {
            playerEntity.openChestMenu(this);
        }

        return true;
    }

    @Override
    public void onActivatorRail(int i, int j, int k, boolean bl) {
        boolean bl2 = !bl;
        if (bl2 != this.isEnabled()) {
            this.setEnabled(bl2);
        }
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean bl) {
        this.enabled = bl;
    }

    @Override
    public World getWorld() {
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
            BlockPos blockPos = new BlockPos(this);
            if (blockPos.equals(this.f_63105603)) {
                this.transferCooldown--;
            } else {
                this.setTransferCooldown(0);
            }

            if (!this.hasTransferCooldown()) {
                this.setTransferCooldown(0);
                if (this.transferItems()) {
                    this.setTransferCooldown(4);
                    this.markDirty();
                }
            }
        }
    }

    public boolean transferItems() {
        if (HopperBlockEntity.pullItem(this)) {
            return true;
        }

        List<ItemEntity> list = this.world.getEntitiesOfType(ItemEntity.class, this.getShape().grown(0.25, 0.0, 0.25), EntityFilter.ALIVE);
        if (!list.isEmpty()) {
            HopperBlockEntity.pickUpItem(this, list.get(0));
        }

        return false;
    }

    @Override
    public void dropItems(DamageSource damageSource) {
        super.dropItems(damageSource);
        if (this.world.getGameRules().getBoolean("doEntityDrops")) {
            this.dropItem(Item.byBlock(Blocks.HOPPER), 1, 0.0F);
        }
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        InventoryMinecartEntity.registerSchema(dataFixerUpper, "MinecartHopper");
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("TransferCooldown", this.transferCooldown);
        nbtCompound.putBoolean("Enabled", this.enabled);
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.transferCooldown = nbtCompound.getInt("TransferCooldown");
        this.enabled = nbtCompound.contains("Enabled") ? nbtCompound.getBoolean("Enabled") : true;
    }

    public void setTransferCooldown(int i) {
        this.transferCooldown = i;
    }

    public boolean hasTransferCooldown() {
        return this.transferCooldown > 0;
    }

    @Override
    public String getMenuType() {
        return "minecraft:hopper";
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
        return new HopperMenu(playerInventory, this, playerEntity);
    }
}

