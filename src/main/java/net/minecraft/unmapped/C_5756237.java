package net.minecraft.unmapped;

public class C_5756237 extends C_2182729 {
    private final String f_4514294;
    private final C_3580359.C_4939535 f_9862018;

    public C_5756237(C_2367458 c_2367458, String string, C_3580359.C_4939535 c_4939535) {
        super(c_2367458, true);
        this.f_4514294 = string;
        this.f_9862018 = c_4939535;
    }

    @Override
    public C_6383824 m_2569017() {
        C_9100291.C_1267420<?> c_1267420 = this.m_6724949().m_9798566(this.f_9862018);
        C_9100291.C_1267420<?> c_12674202 = this.m_5723448().m_9798566(this.f_9862018);
        return this.m_6308890(this.f_4514294, c_1267420, c_12674202);
    }

    protected final <K> C_6383824 m_6308890(String string, C_9100291.C_1267420<K> c_1267420, C_9100291.C_1267420<?> c_12674202) {
        if (c_1267420.m_8659026() != c_12674202.m_8659026()) {
            throw new IllegalStateException("Could not inject: key type is not the same");
        }

        C_9100291.C_1267420<K> c_12674203 = (C_9100291.C_1267420<K>)c_12674202;
        return this.m_8592687(string, c_1267420, c_12674203, c_8785082 -> c_3327223 -> {
            if (!c_12674203.m_6137768(c_3327223.m_1278000())) {
                throw new IllegalArgumentException(String.format("Unknown type %s in %s ", c_3327223.m_1278000(), this.f_9862018));
            } else {
                return c_3327223;
            }
        });
    }
}

