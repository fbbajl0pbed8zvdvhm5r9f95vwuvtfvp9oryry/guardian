package net.minecraft;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import java.util.Random;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;

public class class_2810 extends class_2795 {
    private final NbtCompound field_13237;

    public class_2810(class_2816[] lvt1, NbtCompound nbtCompound) {
        super(lvt1);
        this.field_13237 = nbtCompound;
    }

    @Override
    public ItemStack method_12029(ItemStack itemStack, Random random, class_2782 lvt3) {
        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound == null) {
            nbtCompound = (NbtCompound)this.field_13237.copy();
        } else {
            nbtCompound.copyFrom(this.field_13237);
        }

        itemStack.setNbt(nbtCompound);
        return itemStack;
    }

    public static class class_2811 extends class_2795.class_2796<class_2810> {
        public class_2811() {
            super(new Identifier("set_nbt"), class_2810.class);
        }

        public void method_12065(JsonObject jsonObject, class_2810 lvt2, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("tag", lvt2.field_13237.toString());
        }

        public class_2810 method_12066(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, class_2816[] lvt3) {
            try {
                NbtCompound nbtCompound = StringNbtReader.parse(JsonHelper.getString(jsonObject, "tag"));
                return new class_2810(lvt3, nbtCompound);
            } catch (NbtException nbtException) {
                throw new JsonSyntaxException(nbtException);
            }
        }
    }
}

