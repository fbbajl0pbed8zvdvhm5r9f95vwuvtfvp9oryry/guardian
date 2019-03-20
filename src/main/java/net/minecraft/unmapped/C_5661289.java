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
public class C_5661289 {
    private final ResourceManager f_8846985;
    private final Map<Identifier, CompletableFuture<C_0056035>> f_6219449 = Maps.newHashMap();

    public C_5661289(ResourceManager resourceManager) {
        this.f_8846985 = resourceManager;
    }

    public CompletableFuture<C_0056035> m_4192628(Identifier identifier) {
        return this.f_6219449.computeIfAbsent(identifier, identifierx -> CompletableFuture.supplyAsync(() -> {
            try (
                Resource resource = this.f_8846985.getResource(identifierx);
                InputStream inputStream = resource.asStream();
                C_0909121 c_0909121 = new C_9836207(inputStream);
            ) {
                ByteBuffer byteBuffer = c_0909121.m_1283323();
                return new C_0056035(byteBuffer, c_0909121.m_6390557());
            } catch (IOException iOException) {
                throw new CompletionException(iOException);
            }
        }, Utils.m_5883471()));
    }

    public CompletableFuture<C_0909121> m_1796686(Identifier identifier) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Resource resource = this.f_8846985.getResource(identifier);
                InputStream inputStream = resource.asStream();
                return new C_9836207(inputStream);
            } catch (IOException iOException) {
                throw new CompletionException(iOException);
            }
        }, Utils.m_5883471());
    }

    public void m_1286729() {
        this.f_6219449.values().forEach(completableFuture -> completableFuture.thenAccept(C_0056035::m_4527225));
        this.f_6219449.clear();
    }

    public CompletableFuture<?> m_7476714(Collection<Sound> collection) {
        return CompletableFuture.allOf(collection.stream().map(sound -> this.m_4192628(sound.getPath())).toArray(CompletableFuture[]::new));
    }
}

