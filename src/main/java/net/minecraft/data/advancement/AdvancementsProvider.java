package net.minecraft.data.advancement;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.advancement.Advancement;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.resource.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AdvancementsProvider implements DataProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final DataGenerator generator;
    private final List<Consumer<Consumer<Advancement>>> tabs = ImmutableList.of(
        new TheEndAdvancements(), new BreedingAdvancements(), new AdventureAdvancements(), new NetherAdvancements(), new StoryAdvancements()
    );

    public AdvancementsProvider(DataGenerator dataGenerator) {
        this.generator = dataGenerator;
    }

    @Override
    public void run(HashCache hashCache) throws IOException {
        Path path = this.generator.getOutput();
        Set<Identifier> set = Sets.newHashSet();
        Consumer<Advancement> consumer = advancement -> {
            if (!set.add(advancement.getId())) {
                throw new IllegalStateException("Duplicate advancement " + advancement.getId());
            }

            this.save(
                hashCache,
                advancement.builder().toJson(),
                path.resolve("data/" + advancement.getId().getNamespace() + "/advancements/" + advancement.getId().getPath() + ".json")
            );
        };

        for (Consumer<Consumer<Advancement>> consumer2 : this.tabs) {
            consumer2.accept(consumer);
        }
    }

    private void save(HashCache hashCache, JsonObject jsonObject, Path path) {
        try {
            String string = GSON.toJson(jsonObject);
            String string2 = SHA1.hashUnencodedChars(string).toString();
            if (!Objects.equals(hashCache.get(path), string2) || !Files.exists(path)) {
                Files.createDirectories(path.getParent());

                try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path)) {
                    bufferedWriter.write(string);
                }
            }

            hashCache.put(path, string2);
        } catch (IOException iOException) {
            LOGGER.error("Couldn't save advancement {}", path, iOException);
        }
    }

    @Override
    public String getName() {
        return "Advancements";
    }
}

