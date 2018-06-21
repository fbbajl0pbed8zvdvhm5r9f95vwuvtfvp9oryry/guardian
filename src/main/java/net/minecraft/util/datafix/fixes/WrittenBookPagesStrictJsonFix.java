package net.minecraft.util.datafix.fixes;

import com.google.gson.JsonParseException;
import net.minecraft.text.LiteralText;
import net.minecraft.text.StringUtils;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_8215692;
import net.minecraft.unmapped.C_9475358;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.Utils;

public class WrittenBookPagesStrictJsonFix extends C_2182729 {
    public WrittenBookPagesStrictJsonFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    public C_8215692<?> m_2839893(C_8215692<?> c_8215692) {
        return Utils.m_3498235(
            c_8215692.m_4434135("pages")
                .flatMap(C_8215692::m_3199031)
                .map(
                    stream -> stream.map(
                        c_8215692x -> {
                            if (!c_8215692x.m_4405949().isPresent()) {
                                return c_8215692x;
                            }

                            String string = c_8215692x.m_4405949().get();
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

                            return c_8215692x.m_7591689(Text.Serializer.toJson(text));
                        }
                    )
                )
                .map(c_8215692::m_9862181),
            c_8215692
        );
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_3739301);
        C_4742812<?> c_4742812 = c_9475358.m_7558365("tag");
        return this.m_2540837(
            "ItemWrittenBookPagesStrictJsonFix",
            c_9475358,
            c_2062529 -> c_2062529.m_4467880(c_4742812, c_2062529x -> c_2062529x.m_9613191(C_3580359.m_4619061(), this::m_2839893))
        );
    }
}

