package net.minecraft.unmapped;

public class C_20331851 extends C_78351241 {
    public C_20331851(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_25473915().m_12844247(C_17592268.f_68183984);
        return this.m_17688254("SavedDataVillageCropFix", this.m_72622138().m_12844247(C_17592268.f_68183984), c_50967849, c_32811432 -> {
            C_22499196<?> c_22499196 = this.m_33769027(c_32811432.m_13619890(C_17592268.m_72489512()));
            return c_50967849.m_50411663(c_22499196).m_43755248().orElseThrow(() -> new IllegalStateException("Could not parse new village data."));
        });
    }

    private C_22499196<?> m_33769027(C_22499196<?> c_22499196) {
        c_22499196.m_58132698("Children").flatMap(C_22499196::m_65668453).map(stream -> stream.map(c_22499196x -> {
            String string = c_22499196x.m_54032749("id");
            if ("ViF".equals(string)) {
                c_22499196x = m_92713254(c_22499196x, "CA");
                c_22499196x = m_92713254(c_22499196x, "CB");
            } else if ("ViDF".equals(string)) {
                c_22499196x = m_92713254(c_22499196x, "CA");
                c_22499196x = m_92713254(c_22499196x, "CB");
                c_22499196x = m_92713254(c_22499196x, "CC");
                c_22499196x = m_92713254(c_22499196x, "CD");
            }

            return c_22499196x;
        })).map(c_22499196::m_24652055);
        return c_22499196;
    }

    private static C_22499196<?> m_92713254(C_22499196<?> c_22499196, String string) {
        return c_22499196.m_58132698(string).flatMap(C_22499196::m_12658505).isPresent()
            ? c_22499196.m_19569765(string, C_80754635.m_46884624(c_22499196.m_62446335(string) << 4))
            : c_22499196;
    }
}

