package net.minecraft.unmapped;

import java.util.Objects;

final class C_4187275<FT> implements C_4742812<FT> {
    private final String f_2308275;
    private final C_9475358<FT> f_2829044;

    public C_4187275(String string, C_9475358<FT> c_9475358) {
        this.f_2308275 = string;
        this.f_2829044 = c_9475358;
    }

    @Override
    public C_9475358<FT> m_3528141() {
        return this.f_2829044;
    }

    @Override
    public <A, FR> C_6158535<C_5119210<A, ?, FT, FR>, C_9475358.C_6975227> m_3696590(C_9475358<A> c_9475358, C_9475358<FR> c_94753582, boolean bl) {
        return c_9475358.m_7213744(this.f_2829044, c_94753582, new C_4187275.C_8610632<>(this.f_2308275, this.f_2829044, c_94753582), bl);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_4187275)) {
            return false;
        }

        C_4187275<?> c_4187275 = (C_4187275<?>)object;
        return Objects.equals(this.f_2308275, c_4187275.f_2308275) && Objects.equals(this.f_2829044, c_4187275.f_2829044);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_2308275, this.f_2829044);
    }

    static class C_8610632<FT, FR> implements C_9475358.C_4257505<FT, FR> {
        private final C_9475358<FR> f_5681888;
        private final String f_6299401;
        private final C_9475358<FT> f_5571822;

        public C_8610632(String string, C_9475358<FT> c_9475358, C_9475358<FR> c_94753582) {
            this.f_5681888 = c_94753582;
            this.f_6299401 = string;
            this.f_5571822 = c_9475358;
        }

        @Override
        public <S> C_6158535<C_5119210<S, ?, FT, FR>, C_9475358.C_6975227> m_1734890(C_9475358<S> c_9475358) {
            if (c_9475358 instanceof C_9100291.C_1267420) {
                C_9100291.C_1267420<?> c_1267420 = (C_9100291.C_1267420<?>)c_9475358;
                if (c_1267420.m_9153264().containsKey(this.f_6299401)) {
                    C_9475358<?> c_94753582 = c_1267420.m_9153264().get(this.f_6299401);
                    return !Objects.equals(this.f_5571822, c_94753582)
                        ? C_6158535.m_8444405(
                            new C_9475358.C_6975227(
                                String.format("Type error for choice type \"%s\": expected type: %s, actual type: %s)", this.f_6299401, c_9475358, c_94753582)
                            )
                        )
                        : C_6158535.m_2008699(C_3580359.m_5635966(c_1267420, this.f_6299401, this.f_5571822, this.f_5681888));
                } else {
                    return C_6158535.m_8444405(new C_9475358.C_2063123());
                }
            } else {
                return c_9475358 instanceof C_5685649.C_2973896
                    ? C_6158535.m_8444405(new C_9475358.C_6975227("in tag"))
                    : C_6158535.m_8444405(new C_9475358.C_2063123());
            }
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                C_4187275.C_8610632<?, ?> c_8610632 = (C_4187275.C_8610632<?, ?>)object;
                return Objects.equals(this.f_5681888, c_8610632.f_5681888)
                    && Objects.equals(this.f_6299401, c_8610632.f_6299401)
                    && Objects.equals(this.f_5571822, c_8610632.f_5571822);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_5681888, this.f_6299401, this.f_5571822);
        }
    }
}

