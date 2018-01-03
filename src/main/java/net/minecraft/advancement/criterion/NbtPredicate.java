package net.minecraft.advancement.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.util.JsonUtils;

public class NbtPredicate {
    public static final NbtPredicate ANY = new NbtPredicate(null);
    @Nullable
    private final NbtCompound nbt;

    public NbtPredicate(@Nullable NbtCompound nbtCompound) {
        this.nbt = nbtCompound;
    }

    public boolean matches(ItemStack itemStack) {
        return this == ANY ? true : this.matches(itemStack.getNbt());
    }

    public boolean matches(Entity entity) {
        return this == ANY ? true : this.matches(getNbtForComparison(entity));
    }

    public boolean matches(@Nullable NbtElement nbtElement) {
        return nbtElement == null ? this == ANY : this.nbt == null || NbtUtils.matches(this.nbt, nbtElement, true);
    }

    public JsonElement toJson() {
        return this != ANY && this.nbt != null ? new JsonPrimitive(this.nbt.toString()) : JsonNull.INSTANCE;
    }

    public static NbtPredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            NbtCompound nbtCompound;
            try {
                nbtCompound = SnbtParser.parse(JsonUtils.asString(jsonElement, "nbt"));
            } catch (CommandSyntaxException commandSyntaxException) {
                throw new JsonSyntaxException("Invalid nbt tag: " + commandSyntaxException.getMessage());
            }

            return new NbtPredicate(nbtCompound);
        } else {
            return ANY;
        }
    }

    public static NbtCompound getNbtForComparison(Entity entity) {
        NbtCompound nbtCompound = entity.writeNbtWithoutId(new NbtCompound());
        if (entity instanceof PlayerEntity) {
            ItemStack itemStack = ((PlayerEntity)entity).inventory.getSelectedItem();
            if (!itemStack.isEmpty()) {
                nbtCompound.put("SelectedItem", itemStack.writeNbt(new NbtCompound()));
            }
        }

        return nbtCompound;
    }
}

