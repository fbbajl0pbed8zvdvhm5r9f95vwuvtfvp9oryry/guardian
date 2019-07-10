package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import java.util.stream.Stream;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public final class C_71214466 {
    private final Object2BooleanMap<ServerPlayerEntity> f_90066755 = new Object2BooleanOpenHashMap<>();

    public Stream<ServerPlayerEntity> m_31487869(long l) {
        return this.f_90066755.keySet().stream();
    }

    public void m_58247788(long l, ServerPlayerEntity serverPlayerEntity, boolean bl) {
        this.f_90066755.put(serverPlayerEntity, bl);
    }

    public void m_30949504(long l, ServerPlayerEntity serverPlayerEntity) {
        this.f_90066755.removeBoolean(serverPlayerEntity);
    }

    public void m_40623288(ServerPlayerEntity serverPlayerEntity) {
        this.f_90066755.replace(serverPlayerEntity, true);
    }

    public void m_14952563(ServerPlayerEntity serverPlayerEntity) {
        this.f_90066755.replace(serverPlayerEntity, false);
    }

    public boolean m_10564652(ServerPlayerEntity serverPlayerEntity) {
        return this.f_90066755.getOrDefault(serverPlayerEntity, true);
    }

    public boolean m_09273060(ServerPlayerEntity serverPlayerEntity) {
        return this.f_90066755.getBoolean(serverPlayerEntity);
    }

    public void m_45034854(long l, long m, ServerPlayerEntity serverPlayerEntity) {
    }
}

