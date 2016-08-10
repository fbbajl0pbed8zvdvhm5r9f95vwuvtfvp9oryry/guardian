package net.minecraft.block.entity;

import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntityInventoryFix;

public class DropperBlockEntity extends DispenserBlockEntity {
    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntityInventoryFix(DropperBlockEntity.class, "Items"));
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? this.customName : "container.dropper";
    }

    @Override
    public String getMenuType() {
        return "minecraft:dropper";
    }
}

