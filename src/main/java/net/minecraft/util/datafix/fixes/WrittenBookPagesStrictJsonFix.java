package net.minecraft.util.datafix.fixes;

import com.google.gson.JsonParseException;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.text.LiteralText;
import net.minecraft.text.StringUtils;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_9475358;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.Utils;

public class WrittenBookPagesStrictJsonFix extends C_2182729 {
    public WrittenBookPagesStrictJsonFix(int i, boolean bl) {
        super(i, bl);
    }

    public void m_2839893(NbtCompound nbtCompound) {
        if (nbtCompound.contains("pages", 9)) {
            NbtList nbtList = nbtCompound.getList("pages", 8);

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
                        } catch (JsonParseException var9) {
                        }

                        if (text == null) {
                            try {
                                text = Text.Serializer.fromJson(string);
                            } catch (JsonParseException var8) {
                            }
                        }

                        if (text == null) {
                            try {
                                text = Text.Serializer.fromJsonLenient(string);
                            } catch (JsonParseException var7) {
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

                nbtList.set(i, new NbtString(Text.Serializer.toJson(text)));
            }

            nbtCompound.put("pages", nbtList);
        }
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_3739301);
        C_9475358<?> c_94753582 = c_9475358.m_7960740("tag");
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        C_4742812<?> c_47428122 = C_3580359.m_8534045("tag", c_94753582);
        return this.m_2540837("ItemWrittenBookPagesStrictJsonFix", c_9475358, c_2062529 -> Utils.m_3498235(c_2062529.m_9067389(c_47428122).map(c_20625292 -> {
            NbtCompound nbtCompound = c_20625292.m_9099615(c_4742812);
            this.m_2839893(nbtCompound);
            return c_2062529.m_1112527(c_4742812, nbtCompound);
        }), c_2062529));
    }
}

