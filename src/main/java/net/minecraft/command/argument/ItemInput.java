package net.minecraft.command.argument;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.registry.Registry;

public class ItemInput implements Predicate<ItemStack> {
    private static final Dynamic2CommandExceptionType OVERSTACKED_EXCEPTION = new Dynamic2CommandExceptionType(
        (object, object2) -> new TranslatableText("arguments.item.overstacked", object, object2)
    );
    private final Item item;
    @Nullable
    private final NbtCompound nbt;

    public ItemInput(Item item, @Nullable NbtCompound nbtCompound) {
        this.item = item;
        this.nbt = nbtCompound;
    }

    public Item getItem() {
        return this.item;
    }

    public boolean test(ItemStack itemStack) {
        return itemStack.getItem() == this.item && NbtUtils.matches(this.nbt, itemStack.getNbt(), true);
    }

    public ItemStack createItem(int i, boolean bl) throws CommandSyntaxException {
        ItemStack itemStack = new ItemStack(this.item, i);
        if (this.nbt != null) {
            itemStack.setNbt(this.nbt);
        }

        if (bl && i > itemStack.getMaxSize()) {
            throw OVERSTACKED_EXCEPTION.create(Registry.ITEM.getKey(this.item), itemStack.getMaxSize());
        } else {
            return itemStack;
        }
    }

    public String serialize() {
        StringBuilder stringBuilder = new StringBuilder(Registry.ITEM.getId(this.item));
        if (this.nbt != null) {
            stringBuilder.append(this.nbt);
        }

        return stringBuilder.toString();
    }
}

