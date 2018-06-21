package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class C_64696993 extends C_78351241 {
    public C_64696993(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    private C_22499196<?> m_67619037(C_22499196<?> c_22499196) {
        Optional<? extends C_22499196<?>> optional = c_22499196.m_58132698("display");
        if (optional.isPresent()) {
            C_22499196<?> c_224991962 = (C_22499196<?>)optional.get();
            Optional<String> optional2 = c_224991962.m_58132698("Name").flatMap(C_22499196::m_14072185);
            if (optional2.isPresent()) {
                c_224991962 = c_224991962.m_19569765("Name", c_224991962.m_87124683(Text.Serializer.toJson(new LiteralText(optional2.get()))));
            } else {
                Optional<String> optional3 = c_224991962.m_58132698("LocName").flatMap(C_22499196::m_14072185);
                if (optional3.isPresent()) {
                    c_224991962 = c_224991962.m_19569765("Name", c_224991962.m_87124683(Text.Serializer.toJson(new TranslatableText(optional3.get()))));
                    c_224991962 = c_224991962.m_02104771("LocName");
                }
            }

            return c_22499196.m_19569765("display", c_224991962);
        } else {
            return c_22499196;
        }
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_31537164);
        C_82644596<?> c_82644596 = c_50967849.m_75424284("tag");
        return this.m_72574737(
            "ItemCustomNameToComponentFix",
            c_50967849,
            c_32811432 -> c_32811432.m_93288156(c_82644596, c_32811432x -> c_32811432x.m_21880976(C_17592268.m_72489512(), this::m_67619037))
        );
    }
}

