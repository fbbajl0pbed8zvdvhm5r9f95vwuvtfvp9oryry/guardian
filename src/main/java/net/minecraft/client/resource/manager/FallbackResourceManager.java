package net.minecraft.client.resource.manager;

import com.google.common.collect.Lists;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.SimpleResource;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;
import net.minecraft.client.resource.pack.ResourcePack;
import net.minecraft.resource.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class FallbackResourceManager implements ResourceManager {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final List<ResourcePack> fallbacks = Lists.newArrayList();
    private final ResourceMetadataSerializerRegistry metadataSerializers;

    public FallbackResourceManager(ResourceMetadataSerializerRegistry resourceMetadataSerializerRegistry) {
        this.metadataSerializers = resourceMetadataSerializerRegistry;
    }

    public void add(ResourcePack resourcePack) {
        this.fallbacks.add(resourcePack);
    }

    @Override
    public Set<String> getNamespaces() {
        return Collections.emptySet();
    }

    @Override
    public Resource getResource(Identifier identifier) throws IOException {
        this.validateLocation(identifier);
        ResourcePack resourcePack = null;
        Identifier identifier2 = getMetadataLocation(identifier);

        for (int i = this.fallbacks.size() - 1; i >= 0; i--) {
            ResourcePack resourcePack2 = this.fallbacks.get(i);
            if (resourcePack == null && resourcePack2.hasResource(identifier2)) {
                resourcePack = resourcePack2;
            }

            if (resourcePack2.hasResource(identifier)) {
                InputStream inputStream = null;
                if (resourcePack != null) {
                    inputStream = this.wrapResource(identifier2, resourcePack);
                }

                return new SimpleResource(
                    resourcePack2.getName(), identifier, this.wrapResource(identifier, resourcePack2), inputStream, this.metadataSerializers
                );
            }
        }

        throw new FileNotFoundException(identifier.toString());
    }

    protected InputStream wrapResource(Identifier identifier, ResourcePack resourcePack) throws IOException {
        InputStream inputStream = resourcePack.getResource(identifier);
        return LOGGER.isDebugEnabled() ? new FallbackResourceManager.WrappedResource(inputStream, identifier, resourcePack.getName()) : inputStream;
    }

    private void validateLocation(Identifier identifier) throws IOException {
        if (identifier.getPath().contains("..")) {
            throw new IOException("Invalid relative path to resource: " + identifier);
        }
    }

    @Override
    public List<Resource> getResources(Identifier identifier) throws IOException {
        this.validateLocation(identifier);
        List<Resource> list = Lists.newArrayList();
        Identifier identifier2 = getMetadataLocation(identifier);

        for (ResourcePack resourcePack : this.fallbacks) {
            if (resourcePack.hasResource(identifier)) {
                InputStream inputStream = resourcePack.hasResource(identifier2) ? this.wrapResource(identifier2, resourcePack) : null;
                list.add(
                    new SimpleResource(resourcePack.getName(), identifier, this.wrapResource(identifier, resourcePack), inputStream, this.metadataSerializers)
                );
            }
        }

        if (list.isEmpty()) {
            throw new FileNotFoundException(identifier.toString());
        } else {
            return list;
        }
    }

    static Identifier getMetadataLocation(Identifier identifier) {
        return new Identifier(identifier.getNamespace(), identifier.getPath() + ".mcmeta");
    }

    @Environment(EnvType.CLIENT)
    static class WrappedResource extends InputStream {
        private final InputStream resource;
        private final String resourceLeakWarning;
        private boolean closed;

        public WrappedResource(InputStream inputStream, Identifier identifier, String string) {
            this.resource = inputStream;
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            new Exception().printStackTrace(new PrintStream(byteArrayOutputStream));
            this.resourceLeakWarning = "Leaked resource: '" + identifier + "' loaded from pack: '" + string + "'\n" + byteArrayOutputStream;
        }

        @Override
        public void close() throws IOException {
            this.resource.close();
            this.closed = true;
        }

        @Override
        protected void finalize() throws Throwable {
            if (!this.closed) {
                FallbackResourceManager.LOGGER.warn(this.resourceLeakWarning);
            }

            super.finalize();
        }

        @Override
        public int read() throws IOException {
            return this.resource.read();
        }
    }
}

