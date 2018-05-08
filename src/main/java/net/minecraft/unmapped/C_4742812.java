package net.minecraft.unmapped;

public interface C_4742812<FT> {
    C_9475358<FT> m_3528141();

    <A, FR> C_6158535<C_5119210<A, ?, FT, FR>, C_9475358.C_6975227> m_3696590(C_9475358<A> c_9475358, C_9475358<FR> c_94753582, boolean bl);

    default <A> C_6158535<C_5119210<A, ?, FT, FT>, C_9475358.C_6975227> m_2921832(C_9475358<A> c_9475358, boolean bl) {
        return this.m_3696590(c_9475358, this.m_3528141(), bl);
    }
}

