package net.minecraft.util.datafix.fixes;

import com.google.gson.JsonParseException;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.text.LiteralText;
import net.minecraft.text.StringUtils;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.Utils;

public class WrittenBookPagesStrictJsonFix extends C_78351241 {
    public WrittenBookPagesStrictJsonFix(int i, boolean bl) {
        super(i, bl);
    }

    public void m_74681398(NbtCompound nbtCompound) {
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
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_31537164);
        C_50967849<?> c_509678492 = c_50967849.m_14105428("tag");
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        C_82644596<?> c_826445962 = C_17592268.m_30143339("tag", c_509678492);
        return this.m_72574737(
            "ItemWrittenBookPagesStrictJsonFix", c_50967849, c_32811432 -> Utils.m_35906685(c_32811432.m_17268687(c_826445962).map(c_328114322 -> {
                NbtCompound nbtCompound = c_328114322.m_13619890(c_82644596);
                this.m_74681398(nbtCompound);
                return c_32811432.m_57521111(c_82644596, nbtCompound);
            }), c_32811432)
        );
    }
}

