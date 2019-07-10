package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import java.util.stream.Stream;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public final class C_3480970 {
    private final Object2BooleanMap<ServerPlayerEntity> f_0707160 = new Object2BooleanOpenHashMap<>();

    public Stream<ServerPlayerEntity> m_7910441(long l) {
        return this.f_0707160.keySet().stream();
    }

    public void m_2728050(long l, ServerPlayerEntity serverPlayerEntity, boolean bl) {
        this.f_0707160.put(serverPlayerEntity, bl);
    }

    public void m_2915508(long l, ServerPlayerEntity serverPlayerEntity) {
        this.f_0707160.removeBoolean(serverPlayerEntity);
    }

    public void m_9994339(ServerPlayerEntity serverPlayerEntity) {
        this.f_0707160.replace(serverPlayerEntity, true);
    }

    public void m_7826886(ServerPlayerEntity serverPlayerEntity) {
        this.f_0707160.replace(serverPlayerEntity, false);
    }

    public boolean m_6622982(ServerPlayerEntity serverPlayerEntity) {
        return this.f_0707160.getOrDefault(serverPlayerEntity, true);
    }

    public boolean m_3925509(ServerPlayerEntity serverPlayerEntity) {
        return this.f_0707160.getBoolean(serverPlayerEntity);
    }

    public void m_1047081(long l, long m, ServerPlayerEntity serverPlayerEntity) {
    }
}

