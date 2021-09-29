package net.minecraft.advancements;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AdvancementList {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<ResourceLocation, Advancement> advancements = Maps.newHashMap();
    private final Set<Advancement> roots = Sets.newLinkedHashSet();
    private final Set<Advancement> tasks = Sets.newLinkedHashSet();
    @Nullable
    private Listener listener;

    private void remove(Advancement advancement) {
        Iterator var2 = advancement.getChildren().iterator();

        while(var2.hasNext()) {
            Advancement advancement2 = (Advancement)var2.next();
            this.remove(advancement2);
        }

        LOGGER.info((String)"Forgot about advancement {}", (Object)advancement.getId());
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

    public void remove(Set<ResourceLocation> set) {
        Iterator var2 = set.iterator();

        while(var2.hasNext()) {
            ResourceLocation resourceLocation = (ResourceLocation)var2.next();
            Advancement advancement = (Advancement)this.advancements.get(resourceLocation);
            if (advancement == null) {
                LOGGER.warn((String)"Told to remove advancement {} but I don't know what that is", (Object)resourceLocation);
            } else {
                this.remove(advancement);
            }
        }

    }

    public void add(Map<ResourceLocation, Advancement.Builder> map) {
        Map<ResourceLocation, Advancement.Builder> map2 = Maps.newHashMap(map);

        label42:
        while(!map2.isEmpty()) {
            boolean bl = false;
            Iterator<Map.Entry<ResourceLocation, Advancement.Builder>> iterator = map2.entrySet().iterator();

            Map.Entry entry2;
            while(iterator.hasNext()) {
                entry2 = (Map.Entry)iterator.next();
                ResourceLocation resourceLocation = (ResourceLocation)entry2.getKey();
                Advancement.Builder builder = (Advancement.Builder)entry2.getValue();
                Map var10001 = this.advancements;
                Objects.requireNonNull(var10001);
                if (builder.canBuild(var10001::get)) {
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
                iterator = map2.entrySet().iterator();

                while(true) {
                    if (!iterator.hasNext()) {
                        break label42;
                    }

                    entry2 = (Map.Entry)iterator.next();
                    LOGGER.error("Couldn't load advancement {}: {}", entry2.getKey(), entry2.getValue());
                }
            }
        }

        LOGGER.info((String)"Loaded {} advancements", (Object)this.advancements.size());
    }

    public void clear() {
        this.advancements.clear();
        this.roots.clear();
        this.tasks.clear();
        if (this.listener != null) {
            this.listener.onAdvancementsCleared();
        }

    }

    public Iterable<Advancement> getRoots() {
        return this.roots;
    }

    public Collection<Advancement> getAllAdvancements() {
        return this.advancements.values();
    }

    @Nullable
    public Advancement get(ResourceLocation resourceLocation) {
        return (Advancement)this.advancements.get(resourceLocation);
    }

    public void setListener(@Nullable Listener listener) {
        this.listener = listener;
        if (listener != null) {
            Iterator var2 = this.roots.iterator();

            Advancement advancement2;
            while(var2.hasNext()) {
                advancement2 = (Advancement)var2.next();
                listener.onAddAdvancementRoot(advancement2);
            }

            var2 = this.tasks.iterator();

            while(var2.hasNext()) {
                advancement2 = (Advancement)var2.next();
                listener.onAddAdvancementTask(advancement2);
            }
        }

    }

    public interface Listener {
        void onAddAdvancementRoot(Advancement var1);

        void onRemoveAdvancementRoot(Advancement var1);

        void onAddAdvancementTask(Advancement var1);

        void onRemoveAdvancementTask(Advancement var1);

        void onAdvancementsCleared();
    }
}

