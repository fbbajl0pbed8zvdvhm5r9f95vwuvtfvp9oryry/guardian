package net.minecraft.unmapped;

public interface C_82644596<FT> {
    C_50967849<FT> m_45374451();

    <A, FR> C_24124181<C_77493202<A, ?, FT, FR>, C_50967849.C_15783759> m_80423992(C_50967849<A> c_50967849, C_50967849<FR> c_509678492, boolean bl);

    default <A> C_24124181<C_77493202<A, ?, FT, FT>, C_50967849.C_15783759> m_94884925(C_50967849<A> c_50967849, boolean bl) {
        return this.m_80423992(c_50967849, this.m_45374451(), bl);
    }
}

