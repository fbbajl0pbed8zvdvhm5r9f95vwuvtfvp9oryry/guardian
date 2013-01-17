package net.minecraft.block.entity;

public class DropperBlockEntity extends DispenserBlockEntity {
    @Override
    public String getInventoryName() {
        return this.hasCustomName() ? this.customName : "container.dropper";
    }
}

