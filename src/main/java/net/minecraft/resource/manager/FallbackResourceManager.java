package net.minecraft.resource.manager;

import com.google.common.collect.Lists;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.SimpleResource;
import net.minecraft.resource.pack.Pack;
import net.minecraft.resource.pack.PackType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FallbackResourceManager implements ResourceManager {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final List<Pack> fallbacks = Lists.newArrayList();
    private final PackType type;

    public FallbackResourceManager(PackType packType) {
        this.type = packType;
    }

    @Override
    public void add(Pack pack) {
        this.fallbacks.add(pack);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Set<String> getNamespaces() {
        return Collections.emptySet();
    }

    @Override
    public Resource getResource(Identifier identifier) throws IOException {
        this.validateLocation(identifier);
        Pack pack = null;
        Identifier identifier2 = getMetadataLocation(identifier);

        for (int i = this.fallbacks.size() - 1; i >= 0; i--) {
            Pack pack2 = this.fallbacks.get(i);
            if (pack == null && pack2.hasResource(this.type, identifier2)) {
                pack = pack2;
            }

            if (pack2.hasResource(this.type, identifier)) {
                InputStream inputStream = null;
                if (pack != null) {
                    inputStream = this.wrapResource(identifier2, pack);
                }

                return new SimpleResource(pack2.getName(), identifier, this.wrapResource(identifier, pack2), inputStream);
            }
        }

        throw new FileNotFoundException(identifier.toString());
    }

    protected InputStream wrapResource(Identifier identifier, Pack pack) throws IOException {
        InputStream inputStream = pack.getResource(this.type, identifier);
        return LOGGER.isDebugEnabled() ? new FallbackResourceManager.WrappedResource(inputStream, identifier, pack.getName()) : inputStream;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean m_12351820(Identifier identifier) {
        if (!this.m_78389733(identifier)) {
            return false;
        }

        for (int i = this.fallbacks.size() - 1; i >= 0; i--) {
            Pack pack = this.fallbacks.get(i);
            if (pack.hasResource(this.type, identifier)) {
                return true;
            }
        }

        return false;
    }

    private void validateLocation(Identifier identifier) throws IOException {
        if (!this.m_78389733(identifier)) {
            throw new IOException("Invalid relative path to resource: " + identifier);
        }
    }

    private boolean m_78389733(Identifier identifier) {
        return !identifier.getPath().contains("..");
    }

    @Override
    public List<Resource> getResources(Identifier identifier) throws IOException {
        this.validateLocation(identifier);
        List<Resource> list = Lists.newArrayList();
        Identifier identifier2 = getMetadataLocation(identifier);

        for (Pack pack : this.fallbacks) {
            if (pack.hasResource(this.type, identifier)) {
                InputStream inputStream = pack.hasResource(this.type, identifier2) ? this.wrapResource(identifier2, pack) : null;
                list.add(new SimpleResource(pack.getName(), identifier, this.wrapResource(identifier, pack), inputStream));
            }
        }

        if (list.isEmpty()) {
            throw new FileNotFoundException(identifier.toString());
        } else {
            return list;
        }
    }

    @Override
    public Collection<Identifier> listResources(String string, Predicate<String> predicate) {
        List<Identifier> list = Lists.newArrayList();

        for (Pack pack : this.fallbacks) {
            list.addAll(pack.findResources(this.type, string, Integer.MAX_VALUE, predicate));
        }

        Collections.sort(list);
        return list;
    }

    static Identifier getMetadataLocation(Identifier identifier) {
        return new Identifier(identifier.getNamespace(), identifier.getPath() + ".mcmeta");
    }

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

