package net.minecraft.advancement.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.server.command.AbstractCommand;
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
        return this == ANY ? true : this.matches(AbstractCommand.getEntityNbt(entity));
    }

    public boolean matches(@Nullable NbtElement nbtElement) {
        return nbtElement == null ? this == ANY : this.nbt == null || NbtUtils.matches(this.nbt, nbtElement, true);
    }

    public static NbtPredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            NbtCompound nbtCompound;
            try {
                nbtCompound = SnbtParser.parse(JsonUtils.asString(jsonElement, "nbt"));
            } catch (NbtException nbtException) {
                throw new JsonSyntaxException("Invalid nbt tag: " + nbtException.getMessage());
            }

            return new NbtPredicate(nbtCompound);
        } else {
            return ANY;
        }
    }
}

