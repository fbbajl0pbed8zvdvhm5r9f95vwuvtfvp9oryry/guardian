package net.minecraft.block.entity;

public class DropperBlockEntity extends DispenserBlockEntity {
    @Override
    public String getInvName() {
        return this.hasCustomName() ? this.customName : "container.dropper";
    }
}

