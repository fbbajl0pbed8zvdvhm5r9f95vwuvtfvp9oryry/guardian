package net.minecraft.util.datafix.fixes;

import com.google.gson.JsonParseException;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.datafix.TypeReference;

public class SignTextStrictJsonFix implements TypeReference {
    @Override
    public int getVersion() {
        return 101;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if ("Sign".equals(nbtCompound.getString("id"))) {
            this.fixLine(nbtCompound, "Text1");
            this.fixLine(nbtCompound, "Text2");
            this.fixLine(nbtCompound, "Text3");
            this.fixLine(nbtCompound, "Text4");
        }

        return nbtCompound;
    }

    private void fixLine(NbtCompound nbtCompound, String string) {
        String string2 = nbtCompound.getString(string);
        Text text = null;

        try {
            text = Text.Serializer.fromJson(string2);
        } catch (JsonParseException var7) {
        }

        if (text == null) {
            try {
                text = Text.Serializer.fromJsonLenient(string2);
            } catch (JsonParseException var6) {
            }
        }

        if (text == null) {
            text = new LiteralText(string2);
        }

        nbtCompound.putString(string, Text.Serializer.toJson(text));
    }
}

