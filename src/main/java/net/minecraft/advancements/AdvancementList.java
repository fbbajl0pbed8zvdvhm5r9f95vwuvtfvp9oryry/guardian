package net.minecraft.advancements;

import com.google.common.base.Functions;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AdvancementList {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<ResourceLocation, Advancement> advancements = Maps.newHashMap();
    private final Set<Advancement> roots = Sets.newLinkedHashSet();
    private final Set<Advancement> tasks = Sets.newLinkedHashSet();
    private AdvancementList.Listener listener;

    @Environment(EnvType.CLIENT)
    private void remove(Advancement advancement) {
        for (Advancement advancement2 : advancement.getChildren()) {
            this.remove(advancement2);
        }

        LOGGER.info("Forgot about advancement {}", advancement.getId());
        this.advancements.remove(advancement.getId());
        if (advancement.getParent() == null) {
            this.roots.remove(advancement);
            if (this.listener != null) {
                this.listener.onRemoveAdvancementRoot(advancement);
            }
        } else {
            this.tasks.remove(advancement);
            if (this.listener != null) {
                this.listener.onRemoveAdvancementTask(advancement);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public void remove(Set<ResourceLocation> ids) {
        for (ResourceLocation resourceLocation : ids) {
            Advancement advancement = this.advancements.get(resourceLocation);
            if (advancement == null) {
                LOGGER.warn("Told to remove advancement {} but I don't know what that is", resourceLocation);
            } else {
                this.remove(advancement);
            }
        }
    }

    public void add(Map<ResourceLocation, Advancement.Builder> advancements) {
        Function<ResourceLocation, Advancement> function = Functions.forMap(this.advancements, null);

        while (!advancements.isEmpty()) {
            boolean bl = false;
            Iterator<Entry<ResourceLocation, Advancement.Builder>> iterator = advancements.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry<ResourceLocation, Advancement.Builder> entry = iterator.next();
                ResourceLocation resourceLocation = entry.getKey();
                Advancement.Builder builder = entry.getValue();
                if (builder.canBuild(function)) {
                    Advancement advancement = builder.build(resourceLocation);
                    this.advancements.put(resourceLocation, advancement);
                    bl = true;
                    iterator.remove();
                    if (advancement.getParent() == null) {
                        this.roots.add(advancement);
                        if (this.listener != null) {
                            this.listener.onAddAdvancementRoot(advancement);
                        }
                    } else {
                        this.tasks.add(advancement);
                        if (this.listener != null) {
                            this.listener.onAddAdvancementTask(advancement);
                        }
                    }
                }
            }

            if (!bl) {
                for (Entry<ResourceLocation, Advancement.Builder> entry2 : advancements.entrySet()) {
                    LOGGER.error("Couldn't load advancement {}: {}", entry2.getKey(), entry2.getValue());
                }
                break;
            }
        }

        LOGGER.info("Loaded {} advancements", this.advancements.size());
    }

    public Iterable<Advancement> getRoots() {
        return this.roots;
    }

    @Environment(EnvType.CLIENT)
    public void clear() {
        this.advancements.clear();
        this.roots.clear();
        this.tasks.clear();
        if (this.listener != null) {
            this.listener.onAdvancementsCleared();
        }
    }

    public Collection<Advancement> getAllAdvancements() {
        return this.advancements.values();
    }

    @Nullable
    public Advancement get(ResourceLocation id) {
        return this.advancements.get(id);
    }

    @Environment(EnvType.CLIENT)
    public void setListener(@Nullable AdvancementList.Listener listener) {
        this.listener = listener;
        if (listener != null) {
            for (Advancement advancement : this.roots) {
                listener.onAddAdvancementRoot(advancement);
            }

            for (Advancement advancement2 : this.tasks) {
                listener.onAddAdvancementTask(advancement2);
            }
        }
    }

    public interface Listener {
        void onAddAdvancementRoot(Advancement advancement);

        @Environment(EnvType.CLIENT)
        void onRemoveAdvancementRoot(Advancement advancement);

        void onAddAdvancementTask(Advancement advancement);

        @Environment(EnvType.CLIENT)
        void onRemoveAdvancementTask(Advancement advancement);

        @Environment(EnvType.CLIENT)
        void onAdvancementsCleared();
    }
}

