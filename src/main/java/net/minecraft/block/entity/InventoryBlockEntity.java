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
    private Text f_07997497;

    protected InventoryBlockEntity(BlockEntityType<?> blockEntityType) {
        super(blockEntityType);
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.lock = InventoryLock.fromNbt(nbtCompound);
        if (nbtCompound.contains("CustomName", 8)) {
            this.f_07997497 = Text.Serializer.fromJson(nbtCompound.getString("CustomName"));
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        this.lock.writeNbt(nbtCompound);
        if (this.f_07997497 != null) {
            nbtCompound.putString("CustomName", Text.Serializer.toJson(this.f_07997497));
        }

        return nbtCompound;
    }

    public void m_62100563(Text text) {
        this.f_07997497 = text;
    }

    @Override
    public Text getName() {
        return this.f_07997497 != null ? this.f_07997497 : this.m_68140721();
    }

    @Override
    public Text getDisplayName() {
        return this.getName();
    }

    @Nullable
    @Override
    public Text getCustomName() {
        return this.f_07997497;
    }

    protected abstract Text m_68140721();

    public boolean m_60130750(PlayerEntity playerEntity) {
        return m_47632939(playerEntity, this.lock, this.getDisplayName());
    }

    public static boolean m_47632939(PlayerEntity playerEntity, InventoryLock inventoryLock, Text text) {
        if (!playerEntity.isSpectator() && !inventoryLock.isEmpty(playerEntity.getItemInMainHand())) {
            playerEntity.addMessage(new TranslatableText("container.isLocked", text), true);
            playerEntity.m_02744415(SoundEvents.BLOCK_CHEST_LOCKED, SoundCategory.BLOCKS, 1.0F, 1.0F);
            return false;
        } else {
            return true;
        }
    }

    @Nullable
    @Override
    public InventoryMenu m_74002254(int i, PlayerInventory playerInventory, PlayerEntity playerEntity) {
        return this.m_60130750(playerEntity) ? this.m_98062691(i, playerInventory) : null;
    }

    protected abstract InventoryMenu m_98062691(int i, PlayerInventory playerInventory);
}

