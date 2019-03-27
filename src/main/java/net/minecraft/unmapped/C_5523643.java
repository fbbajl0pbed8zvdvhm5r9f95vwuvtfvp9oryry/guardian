package net.minecraft.unmapped;

import java.util.function.Supplier;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class C_5523643<U extends C_0209968<?>> {
    public static final C_5523643<C_2811667> f_9428606 = m_0084195("dummy", C_2811667::new);
    public static final C_5523643<C_6263063> f_4395468 = m_0084195("nearest_living_entities", C_6263063::new);
    public static final C_5523643<C_3820068> f_7379820 = m_0084195("nearest_players", C_3820068::new);
    public static final C_5523643<C_6520318> f_7090542 = m_0084195("interactable_doors", C_6520318::new);
    public static final C_5523643<C_2538464> f_9948707 = m_0084195("nearest_bed", C_2538464::new);
    public static final C_5523643<C_9372869> f_5663082 = m_0084195("hurt_by", C_9372869::new);
    public static final C_5523643<C_9183792> f_8015079 = m_0084195("villager_hostiles", C_9183792::new);
    public static final C_5523643<C_0144413> f_5857451 = m_0084195("villager_babies", C_0144413::new);
    public static final C_5523643<C_0421487> f_1081183 = m_0084195("secondary_pois", C_0421487::new);
    private final Supplier<U> f_8917721;
    private final Identifier f_7293069;

    private C_5523643(Supplier<U> supplier, String string) {
        this.f_8917721 = supplier;
        this.f_7293069 = new Identifier(string);
    }

    public U m_0113407() {
        return this.f_8917721.get();
    }

    private static <U extends C_0209968<?>> C_5523643<U> m_0084195(String string, Supplier<U> supplier) {
        return Registry.register(Registry.f_7115271, new Identifier(string), new C_5523643<>(supplier, string));
    }
}

