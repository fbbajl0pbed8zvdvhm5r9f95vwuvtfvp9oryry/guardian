package net.minecraft.unmapped;

import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.util.datafix.optics.Optics;
import net.minecraft.util.datafix.optics.Proj1;
import net.minecraft.util.datafix.optics.profunctors.Cartesian;
import net.minecraft.util.datafix.optics.profunctors.Profunctor;

public final class C_0752236<FT> implements C_4742812<FT> {
    @Nullable
    private final String f_2246396;
    private final C_9475358<FT> f_6156031;

    public C_0752236(@Nullable String string, C_9475358<FT> c_9475358) {
        this.f_2246396 = string;
        this.f_6156031 = c_9475358;
    }

    @Override
    public C_9475358<FT> m_3528141() {
        return this.f_6156031;
    }

    @Override
    public <A, FR> C_6158535<C_5119210<A, ?, FT, FR>, C_9475358.C_6975227> m_3696590(C_9475358<A> c_9475358, C_9475358<FR> c_94753582, boolean bl) {
        return c_9475358.m_7213744(this.f_6156031, c_94753582, new C_0752236.C_5107018<>(this.f_2246396, this.f_6156031, c_94753582), bl);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_0752236)) {
            return false;
        }

        C_0752236<?> c_0752236 = (C_0752236<?>)object;
        return Objects.equals(this.f_2246396, c_0752236.f_2246396) && Objects.equals(this.f_6156031, c_0752236.f_6156031);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_2246396, this.f_6156031);
    }

    static final class C_5107018<FT, FR> implements C_9475358.C_4257505<FT, FR> {
        private final C_9475358<FR> f_7456121;
        @Nullable
        private final String f_1124148;
        private final C_9475358<FT> f_4940787;

        public C_5107018(@Nullable String string, C_9475358<FT> c_9475358, C_9475358<FR> c_94753582) {
            this.f_7456121 = c_94753582;
            this.f_1124148 = string;
            this.f_4940787 = c_9475358;
        }

        @Override
        public <S> C_6158535<C_5119210<S, ?, FT, FR>, C_9475358.C_6975227> m_1734890(C_9475358<S> c_9475358) {
            if (this.f_1124148 == null && Objects.equals(this.f_4940787, c_9475358)) {
                return C_6158535.m_2008699(
                    new C_5119210<>(Profunctor.Mu.f_3218631, c_9475358, this.f_7456121, (C_9475358<FT>)c_9475358, this.f_7456121, Optics.m_5077650())
                );
            }

            if (c_9475358 instanceof C_5685649.C_2973896) {
                C_5685649.C_2973896<S> c_2973896 = (C_5685649.C_2973896<S>)c_9475358;
                if (!Objects.equals(c_2973896.m_5022255(), this.f_1124148)) {
                    return C_6158535.m_8444405(new C_9475358.C_6975227(String.format("Not found: \"%s\" (in type: %s)", this.f_1124148, c_9475358)));
                } else {
                    return !Objects.equals(this.f_4940787, c_2973896.m_2238676())
                        ? C_6158535.m_8444405(
                            new C_9475358.C_6975227(
                                String.format(
                                    "Type error for field \"%s\": expected type: %s, actual type: %s)", this.f_1124148, this.f_4940787, c_2973896.m_2238676()
                                )
                            )
                        )
                        : C_6158535.m_2008699(
                            new C_5119210<>(
                                Profunctor.Mu.f_3218631,
                                c_2973896,
                                C_3580359.m_6752539(c_2973896.m_5022255(), this.f_7456121),
                                this.f_4940787,
                                this.f_7456121,
                                Optics.m_5077650()
                            )
                        );
                }
            } else {
                if (c_9475358 instanceof C_9100291.C_1267420) {
                    C_9100291.C_1267420<FT> c_1267420 = (C_9100291.C_1267420<FT>)c_9475358;
                    if (Objects.equals(this.f_1124148, c_1267420.m_0999947())) {
                        if (!Objects.equals(this.f_4940787, c_1267420.m_8659026())) {
                            return C_6158535.m_8444405(
                                new C_9475358.C_6975227(
                                    String.format(
                                        "Type error for field \"%s\": expected type: %s, actual type: %s)",
                                        this.f_1124148,
                                        this.f_4940787,
                                        c_1267420.m_8659026()
                                    )
                                )
                            );
                        }

                        if (!Objects.equals(this.f_4940787, this.f_7456121)) {
                            return C_6158535.m_8444405(new C_9475358.C_6975227("TaggedChoiceType key type change is unsupported."));
                        }

                        return C_6158535.m_2008699(this.m_1561005(c_1267420));
                    }
                }

                return C_6158535.m_8444405(new C_9475358.C_2063123());
            }
        }

        private <V> C_5119210<C_3327223<FT, V>, ?, FT, FT> m_1561005(C_9475358<?> c_9475358) {
            return new C_5119210<>(Cartesian.Mu.f_6357125, (C_9475358<C_3327223<FT, V>>)c_9475358, c_9475358, this.f_4940787, this.f_4940787, new Proj1<>());
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                C_0752236.C_5107018<?, ?> c_5107018 = (C_0752236.C_5107018<?, ?>)object;
                return Objects.equals(this.f_7456121, c_5107018.f_7456121)
                    && Objects.equals(this.f_1124148, c_5107018.f_1124148)
                    && Objects.equals(this.f_4940787, c_5107018.f_4940787);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_7456121, this.f_1124148, this.f_4940787);
        }
    }
}

