package net.minecraft.unmapped;

import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface C_3804018 {
    CompletableFuture<C_8987975> m_6559868();

    @Environment(EnvType.CLIENT)
    float m_5506368();

    @Environment(EnvType.CLIENT)
    boolean m_9404959();

    @Environment(EnvType.CLIENT)
    boolean m_8959263();

    @Environment(EnvType.CLIENT)
    void m_7024814();
}

