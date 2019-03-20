package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.Sound;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public class C_99760851 {
    private final ResourceManager f_86490726;
    private final Map<Identifier, CompletableFuture<C_53519563>> f_92556459 = Maps.newHashMap();

    public C_99760851(ResourceManager resourceManager) {
        this.f_86490726 = resourceManager;
    }

    public CompletableFuture<C_53519563> m_31918462(Identifier identifier) {
        return this.f_92556459.computeIfAbsent(identifier, identifierx -> CompletableFuture.supplyAsync(() -> {
            try (
                Resource resource = this.f_86490726.getResource(identifierx);
                InputStream inputStream = resource.asStream();
                C_80178284 c_80178284 = new C_05141817(inputStream);
            ) {
                ByteBuffer byteBuffer = c_80178284.m_12372116();
                return new C_53519563(byteBuffer, c_80178284.m_27120833());
            } catch (IOException iOException) {
                throw new CompletionException(iOException);
            }
        }, Utils.m_82786589()));
    }

    public CompletableFuture<C_80178284> m_42949576(Identifier identifier) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Resource resource = this.f_86490726.getResource(identifier);
                InputStream inputStream = resource.asStream();
                return new C_05141817(inputStream);
            } catch (IOException iOException) {
                throw new CompletionException(iOException);
            }
        }, Utils.m_82786589());
    }

    public void m_50573037() {
        this.f_92556459.values().forEach(completableFuture -> completableFuture.thenAccept(C_53519563::m_99237579));
        this.f_92556459.clear();
    }

    public CompletableFuture<?> m_20836564(Collection<Sound> collection) {
        return CompletableFuture.allOf(collection.stream().map(sound -> this.m_31918462(sound.getPath())).toArray(CompletableFuture[]::new));
    }
}

