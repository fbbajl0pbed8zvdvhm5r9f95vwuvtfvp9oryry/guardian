package net.minecraft.unmapped;

import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.util.datafix.optics.Optics;
import net.minecraft.util.datafix.optics.Proj1;
import net.minecraft.util.datafix.optics.profunctors.Cartesian;
import net.minecraft.util.datafix.optics.profunctors.Profunctor;

public final class C_54323813<FT> implements C_82644596<FT> {
    @Nullable
    private final String f_95569208;
    private final C_50967849<FT> f_43970986;

    public C_54323813(@Nullable String string, C_50967849<FT> c_50967849) {
        this.f_95569208 = string;
        this.f_43970986 = c_50967849;
    }

    @Override
    public C_50967849<FT> m_45374451() {
        return this.f_43970986;
    }

    @Override
    public <A, FR> C_24124181<C_77493202<A, ?, FT, FR>, C_50967849.C_15783759> m_80423992(C_50967849<A> c_50967849, C_50967849<FR> c_509678492, boolean bl) {
        return c_50967849.m_86691783(this.f_43970986, c_509678492, new C_54323813.C_46354231<>(this.f_95569208, this.f_43970986, c_509678492), bl);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_54323813)) {
            return false;
        }

        C_54323813<?> c_54323813 = (C_54323813<?>)object;
        return Objects.equals(this.f_95569208, c_54323813.f_95569208) && Objects.equals(this.f_43970986, c_54323813.f_43970986);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_95569208, this.f_43970986);
    }

    static final class C_46354231<FT, FR> implements C_50967849.C_28423354<FT, FR> {
        private final C_50967849<FR> f_74960644;
        @Nullable
        private final String f_02914333;
        private final C_50967849<FT> f_42477356;

        public C_46354231(@Nullable String string, C_50967849<FT> c_50967849, C_50967849<FR> c_509678492) {
            this.f_74960644 = c_509678492;
            this.f_02914333 = string;
            this.f_42477356 = c_50967849;
        }

        @Override
        public <S> C_24124181<C_77493202<S, ?, FT, FR>, C_50967849.C_15783759> m_21258706(C_50967849<S> c_50967849) {
            if (this.f_02914333 == null && this.f_42477356.m_26727293(c_50967849, true)) {
                return C_24124181.m_30981803(
                    new C_77493202<>(Profunctor.Mu.f_93862416, c_50967849, this.f_74960644, (C_50967849<FT>)c_50967849, this.f_74960644, Optics.m_22073860())
                );
            }

            if (c_50967849 instanceof C_26575934.C_42523119) {
                C_26575934.C_42523119<S> c_42523119 = (C_26575934.C_42523119<S>)c_50967849;
                if (!Objects.equals(c_42523119.m_33367392(), this.f_02914333)) {
                    return C_24124181.m_35805582(new C_50967849.C_15783759(String.format("Not found: \"%s\" (in type: %s)", this.f_02914333, c_50967849)));
                } else {
                    return !Objects.equals(this.f_42477356, c_42523119.m_73283026())
                        ? C_24124181.m_35805582(
                            new C_50967849.C_15783759(
                                String.format(
                                    "Type error for field \"%s\": expected type: %s, actual type: %s)",
                                    this.f_02914333,
                                    this.f_42477356,
                                    c_42523119.m_73283026()
                                )
                            )
                        )
                        : C_24124181.m_30981803(
                            new C_77493202<>(
                                Profunctor.Mu.f_93862416,
                                c_42523119,
                                C_17592268.m_09416411(c_42523119.m_33367392(), this.f_74960644),
                                this.f_42477356,
                                this.f_74960644,
                                Optics.m_22073860()
                            )
                        );
                }
            } else {
                if (c_50967849 instanceof C_57879492.C_86853855) {
                    C_57879492.C_86853855<FT> c_86853855 = (C_57879492.C_86853855<FT>)c_50967849;
                    if (Objects.equals(this.f_02914333, c_86853855.m_29573634())) {
                        if (!Objects.equals(this.f_42477356, c_86853855.m_13373213())) {
                            return C_24124181.m_35805582(
                                new C_50967849.C_15783759(
                                    String.format(
                                        "Type error for field \"%s\": expected type: %s, actual type: %s)",
                                        this.f_02914333,
                                        this.f_42477356,
                                        c_86853855.m_13373213()
                                    )
                                )
                            );
                        }

                        if (!Objects.equals(this.f_42477356, this.f_74960644)) {
                            return C_24124181.m_35805582(new C_50967849.C_15783759("TaggedChoiceType key type change is unsupported."));
                        }

                        return C_24124181.m_30981803(this.m_22237647(c_86853855));
                    }
                }

                return C_24124181.m_35805582(new C_50967849.C_29922496());
            }
        }

        private <V> C_77493202<C_16692459<FT, V>, ?, FT, FT> m_22237647(C_50967849<?> c_50967849) {
            return new C_77493202<>(
                Cartesian.Mu.f_03517617, (C_50967849<C_16692459<FT, V>>)c_50967849, c_50967849, this.f_42477356, this.f_42477356, new Proj1<>()
            );
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                C_54323813.C_46354231<?, ?> c_46354231 = (C_54323813.C_46354231<?, ?>)object;
                return Objects.equals(this.f_74960644, c_46354231.f_74960644)
                    && Objects.equals(this.f_02914333, c_46354231.f_02914333)
                    && Objects.equals(this.f_42477356, c_46354231.f_42477356);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_74960644, this.f_02914333, this.f_42477356);
        }
    }
}

