package net.minecraft.unmapped;

import com.google.common.collect.Sets;
import com.google.common.collect.Streams;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public final class C_3480970 {
    private final Set<ServerPlayerEntity> f_0707160 = Sets.newHashSet();
    private final Set<ServerPlayerEntity> f_8066889 = Sets.newHashSet();

    public Stream<ServerPlayerEntity> m_7910441(long l) {
        return Streams.concat(this.f_0707160.stream(), this.f_8066889.stream());
    }

    public void m_2728050(long l, ServerPlayerEntity serverPlayerEntity, boolean bl) {
        (bl ? this.f_8066889 : this.f_0707160).add(serverPlayerEntity);
    }

    public void m_2915508(long l, ServerPlayerEntity serverPlayerEntity) {
        this.f_0707160.remove(serverPlayerEntity);
        this.f_8066889.remove(serverPlayerEntity);
    }

    public void m_9994339(ServerPlayerEntity serverPlayerEntity) {
        this.f_8066889.add(serverPlayerEntity);
        this.f_0707160.remove(serverPlayerEntity);
    }

    public void m_7826886(ServerPlayerEntity serverPlayerEntity) {
        this.f_8066889.remove(serverPlayerEntity);
        this.f_0707160.add(serverPlayerEntity);
    }

    public boolean m_3925509(ServerPlayerEntity serverPlayerEntity) {
        return !this.f_0707160.contains(serverPlayerEntity);
    }

    public void m_1047081(long l, long m, ServerPlayerEntity serverPlayerEntity) {
    }
}

