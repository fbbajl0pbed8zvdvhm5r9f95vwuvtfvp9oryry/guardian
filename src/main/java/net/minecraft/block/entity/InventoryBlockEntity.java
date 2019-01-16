package net.minecraft.block.entity;

import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.InventoryLock;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.NamedMenuProvider;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.Nameable;

public abstract class InventoryBlockEntity extends BlockEntity implements Inventory, NamedMenuProvider, Nameable {
    private InventoryLock lock = InventoryLock.NONE;
    private Text f_2274070;

    protected InventoryBlockEntity(BlockEntityType<?> blockEntityType) {
        super(blockEntityType);
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.lock = InventoryLock.fromNbt(nbtCompound);
        if (nbtCompound.contains("CustomName", 8)) {
            this.f_2274070 = Text.Serializer.fromJson(nbtCompound.getString("CustomName"));
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        this.lock.writeNbt(nbtCompound);
        if (this.f_2274070 != null) {
            nbtCompound.putString("CustomName", Text.Serializer.toJson(this.f_2274070));
        }

        return nbtCompound;
    }

    public void m_9439416(Text text) {
        this.f_2274070 = text;
    }

    @Override
    public Text getName() {
        return this.f_2274070 != null ? this.f_2274070 : this.m_2185983();
    }

    @Override
    public Text getDisplayName() {
        return this.getName();
    }

    @Nullable
    @Override
    public Text getCustomName() {
        return this.f_2274070;
    }

    protected abstract Text m_2185983();

    public boolean m_2419158(PlayerEntity playerEntity) {
        return m_5338903(playerEntity, this.lock, this.getDisplayName());
    }

    public static boolean m_5338903(PlayerEntity playerEntity, InventoryLock inventoryLock, Text text) {
        if (!playerEntity.isSpectator() && !inventoryLock.isEmpty(playerEntity.getItemInMainHand())) {
            playerEntity.addMessage(new TranslatableText("container.isLocked", text), true);
            playerEntity.m_5925698(SoundEvents.BLOCK_CHEST_LOCKED, SoundCategory.BLOCKS, 1.0F, 1.0F);
            return false;
        } else {
            return true;
        }
    }

    @Nullable
    @Override
    public InventoryMenu createMenu(int i, PlayerInventory playerInventory, PlayerEntity playerEntity) {
        return this.m_2419158(playerEntity) ? this.m_8820840(i, playerInventory) : null;
    }

    protected abstract InventoryMenu m_8820840(int i, PlayerInventory playerInventory);
}

