package net.minecraft.block.entity;

import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class DropperBlockEntity extends DispenserBlockEntity {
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

