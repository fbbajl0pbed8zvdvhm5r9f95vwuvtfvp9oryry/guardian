package net.minecraft.util.datafix.fixes;

import com.google.gson.JsonParseException;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.text.LiteralText;
import net.minecraft.text.StringUtils;
import net.minecraft.text.Text;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.datafix.DataFix;

public class WrittenBookPagesStrictJsonFix extends DataFix {
    public WrittenBookPagesStrictJsonFix(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if ("minecraft:written_book".equals(nbtCompound.getString("id"))) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("tag");
            if (nbtCompound2.contains("pages", 9)) {
                NbtList nbtList = nbtCompound2.getList("pages", 8);

                for (int i = 0; i < nbtList.size(); i++) {
                    String string = nbtList.getString(i);
                    Text text = null;
                    if (!"null".equals(string) && !StringUtils.isStringEmpty(string)) {
                        if (string.charAt(0) == '"' && string.charAt(string.length() - 1) == '"'
                            || string.charAt(0) == '{' && string.charAt(string.length() - 1) == '}') {
                            try {
                                text = JsonUtils.fromJson(SignTextStrictJsonFix.GSON, string, Text.class, true);
                                if (text == null) {
                                    text = new LiteralText("");
                                }
                            } catch (JsonParseException var10) {
                            }

                            if (text == null) {
                                try {
                                    text = Text.Serializer.fromJson(string);
                                } catch (JsonParseException var9) {
                                }
                            }

                            if (text == null) {
                                try {
                                    text = Text.Serializer.fromJsonLenient(string);
                                } catch (JsonParseException var8) {
                                }
                            }

                            if (text == null) {
                                text = new LiteralText(string);
                            }
                        } else {
                            text = new LiteralText(string);
                        }
                    } else {
                        text = new LiteralText("");
                    }

                    nbtList.setElement(i, new NbtString(Text.Serializer.toJson(text)));
                }

                nbtCompound2.put("pages", nbtList);
            }
        }

        return nbtCompound;
    }
}

