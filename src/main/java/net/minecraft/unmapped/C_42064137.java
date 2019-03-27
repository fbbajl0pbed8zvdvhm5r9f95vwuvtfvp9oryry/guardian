package net.minecraft.unmapped;

import java.util.function.Supplier;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class C_42064137<U extends C_49935367<?>> {
    public static final C_42064137<C_37713348> f_97250983 = m_11084935("dummy", C_37713348::new);
    public static final C_42064137<C_48287955> f_38861799 = m_11084935("nearest_living_entities", C_48287955::new);
    public static final C_42064137<C_39234706> f_87509394 = m_11084935("nearest_players", C_39234706::new);
    public static final C_42064137<C_08685481> f_65892089 = m_11084935("interactable_doors", C_08685481::new);
    public static final C_42064137<C_32947589> f_09208798 = m_11084935("nearest_bed", C_32947589::new);
    public static final C_42064137<C_66450966> f_71440091 = m_11084935("hurt_by", C_66450966::new);
    public static final C_42064137<C_17140511> f_26556988 = m_11084935("villager_hostiles", C_17140511::new);
    public static final C_42064137<C_66981545> f_24591280 = m_11084935("villager_babies", C_66981545::new);
    public static final C_42064137<C_96745917> f_08952267 = m_11084935("secondary_pois", C_96745917::new);
    private final Supplier<U> f_74381326;
    private final Identifier f_68193513;

    private C_42064137(Supplier<U> supplier, String string) {
        this.f_74381326 = supplier;
        this.f_68193513 = new Identifier(string);
    }

    public U m_73127748() {
        return this.f_74381326.get();
    }

    private static <U extends C_49935367<?>> C_42064137<U> m_11084935(String string, Supplier<U> supplier) {
        return Registry.register(Registry.f_85785327, new Identifier(string), new C_42064137<>(supplier, string));
    }
}

