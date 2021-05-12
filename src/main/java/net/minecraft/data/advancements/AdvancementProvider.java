package net.minecraft.data.advancements;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AdvancementProvider implements DataProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
    private final DataGenerator generator;
    private final List<Consumer<Consumer<Advancement>>> tabs = ImmutableList.of(new TheEndAdvancements(), new HusbandryAdvancements(), new AdventureAdvancements(), new NetherAdvancements(), new StoryAdvancements());

    public AdvancementProvider(DataGenerator dataGenerator) {
        this.generator = dataGenerator;
    }

    public void run(HashCache hashCache) {
        Path path = this.generator.getOutputFolder();
        Set<ResourceLocation> set = Sets.newHashSet();
        Consumer<Advancement> consumer = (advancement) -> {
            if (!set.add(advancement.getId())) {
                throw new IllegalStateException("Duplicate advancement " + advancement.getId());
            } else {
                Path path2 = createPath(path, advancement);

                try {
                    DataProvider.save(GSON, hashCache, advancement.deconstruct().serializeToJson(), path2);
                } catch (IOException var6) {
                    LOGGER.error((String)"Couldn't save advancement {}", (Object)path2, (Object)var6);
                }

            }
        };
        Iterator var5 = this.tabs.iterator();

        while(var5.hasNext()) {
            Consumer<Consumer<Advancement>> consumer2 = (Consumer)var5.next();
            consumer2.accept(consumer);
        }

    }

    private static Path createPath(Path path, Advancement advancement) {
        String var10001 = advancement.getId().getNamespace();
        return path.resolve("data/" + var10001 + "/advancements/" + advancement.getId().getPath() + ".json");
    }

    public String getName() {
        return "Advancements";
    }
}

