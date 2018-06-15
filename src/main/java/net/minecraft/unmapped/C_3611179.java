package net.minecraft.unmapped;

import java.util.Objects;
import java.util.function.Function;

public class C_3611179 extends C_6128795 {
    public C_3611179(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "Villager trade fix", C_3580359.f_1648932, "minecraft:villager");
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        C_4742812<?> c_4742812 = c_2062529.m_0644306().m_7558365("Offers");
        C_4742812<?> c_47428122 = c_4742812.m_3528141().m_7558365("Recipes");
        C_9475358<?> c_9475358 = c_47428122.m_3528141();
        if (!(c_9475358 instanceof C_7470289.C_1583387)) {
            throw new IllegalStateException("Recipes are expected to be a list.");
        }

        C_7470289.C_1583387<?> c_1583387 = (C_7470289.C_1583387<?>)c_9475358;
        C_9475358<?> c_94753582 = c_1583387.m_4298319();
        C_4742812<?> c_47428123 = C_3580359.m_5371591(c_94753582);
        C_4742812<?> c_47428124 = c_94753582.m_7558365("buy");
        C_4742812<?> c_47428125 = c_94753582.m_7558365("buyB");
        C_4742812<?> c_47428126 = c_94753582.m_7558365("sell");
        C_4742812<C_3327223<String, String>> c_47428127 = C_3580359.m_8534045("id", C_3580359.m_5125751(C_3580359.f_6399317.typeName(), C_3580359.m_0433448()));
        Function<C_2062529<?>, C_2062529<?>> function = c_2062529x -> this.m_9044964(c_47428127, c_2062529x);
        return c_2062529.m_4467880(
            c_4742812,
            c_2062529x -> c_2062529x.m_4467880(
                c_47428122,
                c_2062529xx -> c_2062529xx.m_4467880(
                    c_47428123, c_2062529xxx -> c_2062529xxx.m_4467880(c_47428124, function).m_4467880(c_47428125, function).m_4467880(c_47428126, function)
                )
            )
        );
    }

    private C_2062529<?> m_9044964(C_4742812<C_3327223<String, String>> c_4742812, C_2062529<?> c_2062529) {
        return c_2062529.m_9613191(
            c_4742812, c_3327223 -> c_3327223.m_2027688(string -> Objects.equals(string, "minecraft:carved_pumpkin") ? "minecraft:pumpkin" : string)
        );
    }
}

