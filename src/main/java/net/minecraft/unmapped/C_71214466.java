package net.minecraft.unmapped;

import com.google.common.collect.Sets;
import com.google.common.collect.Streams;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public final class C_71214466 {
    private final Set<ServerPlayerEntity> f_90066755 = Sets.newHashSet();
    private final Set<ServerPlayerEntity> f_69153375 = Sets.newHashSet();

    public Stream<ServerPlayerEntity> m_31487869(long l) {
        return Streams.concat(this.f_90066755.stream(), this.f_69153375.stream());
    }

    public void m_58247788(long l, ServerPlayerEntity serverPlayerEntity, boolean bl) {
        (bl ? this.f_69153375 : this.f_90066755).add(serverPlayerEntity);
    }

    public void m_30949504(long l, ServerPlayerEntity serverPlayerEntity) {
        this.f_90066755.remove(serverPlayerEntity);
        this.f_69153375.remove(serverPlayerEntity);
    }

    public void m_40623288(ServerPlayerEntity serverPlayerEntity) {
        this.f_69153375.add(serverPlayerEntity);
        this.f_90066755.remove(serverPlayerEntity);
    }

    public void m_14952563(ServerPlayerEntity serverPlayerEntity) {
        this.f_69153375.remove(serverPlayerEntity);
        this.f_90066755.add(serverPlayerEntity);
    }

    public boolean m_09273060(ServerPlayerEntity serverPlayerEntity) {
        return !this.f_90066755.contains(serverPlayerEntity);
    }

    public void m_45034854(long l, long m, ServerPlayerEntity serverPlayerEntity) {
    }
}

