package net.minecraft.command.argument;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;

public class ItemInput implements Predicate<ItemStack> {
    private static final ParameterizedCommandExceptionType OVERSTACKED_EXCEPTION = new ParameterizedCommandExceptionType(
        "arguments.item.overstacked", "${item} can only stack up to ${count}", "item", "count"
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
            throw OVERSTACKED_EXCEPTION.create(Item.REGISTRY.getKey(this.item), itemStack.getMaxSize());
        } else {
            return itemStack;
        }
    }

    public String serialize() {
        StringBuilder stringBuilder = new StringBuilder(Item.REGISTRY.getId(this.item));
        if (this.nbt != null) {
            stringBuilder.append(this.nbt.toString());
        }

        return stringBuilder.toString();
    }
}

