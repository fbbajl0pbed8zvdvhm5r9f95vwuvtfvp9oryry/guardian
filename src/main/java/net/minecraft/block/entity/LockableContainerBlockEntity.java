package net.minecraft.block.entity;

import net.minecraft.inventory.ScreenHandlerLock;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public abstract class LockableContainerBlockEntity extends BlockEntity implements NamedScreenHandlerFactory, LockableScreenHandlerFactory {
    private ScreenHandlerLock lock = ScreenHandlerLock.NONE;

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        this.lock = ScreenHandlerLock.fromNbt(var1);
    }

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        if (this.lock != null) {
            this.lock.toNbt(var1);
        }
    }

    @Override
    public boolean hasLock() {
        return this.lock != null && !this.lock.hasLock();
    }

    @Override
    public ScreenHandlerLock getLock() {
        return this.lock;
    }

    @Override
    public void setLock(ScreenHandlerLock var1) {
        this.lock = var1;
    }

    @Override
    public Text getName() {
        return this.hasCustomName() ? new LiteralText(this.getTranslationKey()) : new TranslatableText(this.getTranslationKey());
    }
}

