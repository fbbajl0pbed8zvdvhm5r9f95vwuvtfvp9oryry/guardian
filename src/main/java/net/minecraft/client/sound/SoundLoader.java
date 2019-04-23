package net.minecraft.client.sound;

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
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.SystemUtil;

@Environment(EnvType.CLIENT)
public class SoundLoader {
    private final ResourceManager resourceManager;
    private final Map<Identifier, CompletableFuture<StaticSound>> loadedSounds = Maps.newHashMap();

    public SoundLoader(ResourceManager resourceManager) {
        this.resourceManager = resourceManager;
    }

    public CompletableFuture<StaticSound> loadStatic(Identifier identifier) {
        return this.loadedSounds.computeIfAbsent(identifier, identifierx -> CompletableFuture.supplyAsync(() -> {
            try (
                Resource resource = this.resourceManager.getResource(identifierx);
                InputStream inputStream = resource.getInputStream();
                AudioStream audioStream = new OggAudioStream(inputStream);
            ) {
                ByteBuffer byteBuffer = audioStream.getBuffer();
                return new StaticSound(byteBuffer, audioStream.getFormat());
            } catch (IOException iOException) {
                throw new CompletionException(iOException);
            }
        }, SystemUtil.getServerWorkerExecutor()));
    }

    public CompletableFuture<AudioStream> loadStreamed(Identifier identifier) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Resource resource = this.resourceManager.getResource(identifier);
                InputStream inputStream = resource.getInputStream();
                return new OggAudioStream(inputStream);
            } catch (IOException iOException) {
                throw new CompletionException(iOException);
            }
        }, SystemUtil.getServerWorkerExecutor());
    }

    public void close() {
        this.loadedSounds.values().forEach(completableFuture -> completableFuture.thenAccept(StaticSound::close));
        this.loadedSounds.clear();
    }

    public CompletableFuture<?> loadStatic(Collection<Sound> collection) {
        return CompletableFuture.allOf(collection.stream().map(sound -> this.loadStatic(sound.getLocation())).toArray(CompletableFuture[]::new));
    }
}

