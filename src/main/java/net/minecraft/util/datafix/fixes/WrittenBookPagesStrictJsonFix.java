package net.minecraft.util.datafix.fixes;

import com.google.gson.JsonParseException;
import net.minecraft.text.LiteralText;
import net.minecraft.text.StringUtils;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_22499196;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.Utils;

public class WrittenBookPagesStrictJsonFix extends C_78351241 {
    public WrittenBookPagesStrictJsonFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    public C_22499196<?> m_74681398(C_22499196<?> c_22499196) {
        return Utils.m_35906685(
            c_22499196.m_58132698("pages")
                .flatMap(C_22499196::m_65668453)
                .map(
                    stream -> stream.map(
                        c_22499196x -> {
                            if (!c_22499196x.m_14072185().isPresent()) {
                                return c_22499196x;
                            }

                            String string = c_22499196x.m_14072185().get();
                            Text text = null;
                            if (!"null".equals(string) && !StringUtils.isStringEmpty(string)) {
                                if (string.charAt(0) == '"' && string.charAt(string.length() - 1) == '"'
                                    || string.charAt(0) == '{' && string.charAt(string.length() - 1) == '}') {
                                    try {
                                        text = JsonUtils.fromJson(SignTextStrictJsonFix.GSON, string, Text.class, true);
                                        if (text == null) {
                                            text = new LiteralText("");
                                        }
                                    } catch (JsonParseException var6) {
                                    }

                                    if (text == null) {
                                        try {
                                            text = Text.Serializer.fromJson(string);
                                        } catch (JsonParseException var5) {
                                        }
                                    }

                                    if (text == null) {
                                        try {
                                            text = Text.Serializer.fromJsonLenient(string);
                                        } catch (JsonParseException var4) {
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

                            return c_22499196x.m_87124683(Text.Serializer.toJson(text));
                        }
                    )
                )
                .map(c_22499196::m_24652055),
            c_22499196
        );
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_31537164);
        C_82644596<?> c_82644596 = c_50967849.m_75424284("tag");
        return this.m_72574737(
            "ItemWrittenBookPagesStrictJsonFix",
            c_50967849,
            c_32811432 -> c_32811432.m_93288156(c_82644596, c_32811432x -> c_32811432x.m_21880976(C_17592268.m_72489512(), this::m_74681398))
        );
    }
}

