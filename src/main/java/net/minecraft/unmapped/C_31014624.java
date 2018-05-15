package net.minecraft.unmapped;

import java.util.Objects;

final class C_31014624<FT> implements C_82644596<FT> {
    private final String f_96018849;
    private final C_50967849<FT> f_74006950;

    public C_31014624(String string, C_50967849<FT> c_50967849) {
        this.f_96018849 = string;
        this.f_74006950 = c_50967849;
    }

    @Override
    public C_50967849<FT> m_45374451() {
        return this.f_74006950;
    }

    @Override
    public <A, FR> C_24124181<C_77493202<A, ?, FT, FR>, C_50967849.C_15783759> m_80423992(C_50967849<A> c_50967849, C_50967849<FR> c_509678492, boolean bl) {
        return c_50967849.m_86691783(this.f_74006950, c_509678492, new C_31014624.C_69940681<>(this.f_96018849, this.f_74006950, c_509678492), bl);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_31014624)) {
            return false;
        }

        C_31014624<?> c_31014624 = (C_31014624<?>)object;
        return Objects.equals(this.f_96018849, c_31014624.f_96018849) && Objects.equals(this.f_74006950, c_31014624.f_74006950);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_96018849, this.f_74006950);
    }

    static class C_69940681<FT, FR> implements C_50967849.C_28423354<FT, FR> {
        private final C_50967849<FR> f_07029283;
        private final String f_40654005;
        private final C_50967849<FT> f_63576846;

        public C_69940681(String string, C_50967849<FT> c_50967849, C_50967849<FR> c_509678492) {
            this.f_07029283 = c_509678492;
            this.f_40654005 = string;
            this.f_63576846 = c_50967849;
        }

        @Override
        public <S> C_24124181<C_77493202<S, ?, FT, FR>, C_50967849.C_15783759> m_21258706(C_50967849<S> c_50967849) {
            if (c_50967849 instanceof C_57879492.C_86853855) {
                C_57879492.C_86853855<?> c_86853855 = (C_57879492.C_86853855<?>)c_50967849;
                if (c_86853855.m_49908730().containsKey(this.f_40654005)) {
                    C_50967849<?> c_509678492 = c_86853855.m_49908730().get(this.f_40654005);
                    return !Objects.equals(this.f_63576846, c_509678492)
                        ? C_24124181.m_35805582(
                            new C_50967849.C_15783759(
                                String.format(
                                    "Type error for choice type \"%s\": expected type: %s, actual type: %s)", this.f_40654005, c_50967849, c_509678492
                                )
                            )
                        )
                        : C_24124181.m_30981803(C_77493202.m_01444903(c_86853855, this.f_40654005, this.f_63576846, this.f_07029283));
                } else {
                    return C_24124181.m_35805582(new C_50967849.C_29922496());
                }
            } else {
                return c_50967849 instanceof C_26575934.C_42523119
                    ? C_24124181.m_35805582(new C_50967849.C_15783759("in tag"))
                    : C_24124181.m_35805582(new C_50967849.C_29922496());
            }
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                C_31014624.C_69940681<?, ?> c_69940681 = (C_31014624.C_69940681<?, ?>)object;
                return Objects.equals(this.f_07029283, c_69940681.f_07029283)
                    && Objects.equals(this.f_40654005, c_69940681.f_40654005)
                    && Objects.equals(this.f_63576846, c_69940681.f_63576846);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_07029283, this.f_40654005, this.f_63576846);
        }
    }
}

