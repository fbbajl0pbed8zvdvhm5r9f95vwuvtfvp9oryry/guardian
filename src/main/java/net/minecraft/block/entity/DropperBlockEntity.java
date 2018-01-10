package net.minecraft.block.entity;

import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntityInventoryFix;

public class DropperBlockEntity extends DispenserBlockEntity {
    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntityInventoryFix("dropper", "Items"));
    }

    public DropperBlockEntity() {
        super(BlockEntityType.DROPPER);
    }

    @Override
    public Text getName() {
        Text text = this.getCustomName();
        return text != null ? text : new TranslatableText("container.dropper");
    }

    @Override
    public String getMenuType() {
        return "minecraft:dropper";
    }
}

