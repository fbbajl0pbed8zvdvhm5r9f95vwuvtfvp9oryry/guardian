package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class C_6984930 extends C_2182729 {
    public C_6984930(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    private C_8215692<?> m_7776721(C_8215692<?> c_8215692) {
        Optional<? extends C_8215692<?>> optional = c_8215692.m_4434135("display");
        if (optional.isPresent()) {
            C_8215692<?> c_82156922 = (C_8215692<?>)optional.get();
            Optional<String> optional2 = c_82156922.m_4434135("Name").flatMap(C_8215692::m_4405949);
            if (optional2.isPresent()) {
                c_82156922 = c_82156922.m_8354728("Name", c_82156922.m_7591689(Text.Serializer.toJson(new LiteralText(optional2.get()))));
            } else {
                Optional<String> optional3 = c_82156922.m_4434135("LocName").flatMap(C_8215692::m_4405949);
                if (optional3.isPresent()) {
                    c_82156922 = c_82156922.m_8354728("Name", c_82156922.m_7591689(Text.Serializer.toJson(new TranslatableText(optional3.get()))));
                    c_82156922 = c_82156922.m_4282120("LocName");
                }
            }

            return c_8215692.m_8354728("display", c_82156922);
        } else {
            return c_8215692;
        }
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_3739301);
        C_4742812<?> c_4742812 = c_9475358.m_7558365("tag");
        return this.m_2540837(
            "ItemCustomNameToComponentFix",
            c_9475358,
            c_2062529 -> c_2062529.m_4467880(c_4742812, c_2062529x -> c_2062529x.m_9613191(C_3580359.m_4619061(), this::m_7776721))
        );
    }
}

