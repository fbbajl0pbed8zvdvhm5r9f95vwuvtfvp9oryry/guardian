package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.datafixers.util.Pair;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.loot.LootContextParameterSet;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.LootTables;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_0320371 implements DataProvider {
    private static final Logger f_6366812 = LogManager.getLogger();
    private static final Gson f_7689926 = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private final DataGenerator f_1634143;
    private final List<Pair<Supplier<Consumer<BiConsumer<Identifier, LootTable.C_7790605>>>, LootContextParameterSet>> f_3875730 = ImmutableList.of(
        Pair.of(C_5692491::new, C_8477337.f_7143492),
        Pair.of(C_8601446::new, C_8477337.f_7167505),
        Pair.of(C_0401891::new, C_8477337.f_0647671),
        Pair.of(C_2823217::new, C_8477337.f_6098315),
        Pair.of(C_5804592::new, C_8477337.f_5333490)
    );

    public C_0320371(DataGenerator dataGenerator) {
        this.f_1634143 = dataGenerator;
    }

    @Override
    public void run(HashCache hashCache) {
        Path path = this.f_1634143.getOutput();
        Map<Identifier, LootTable> map = Maps.newHashMap();
        this.f_3875730.forEach(pair -> pair.getFirst().get().accept((identifierx, c_7790605) -> {
            if (map.put(identifierx, c_7790605.m_5693964(pair.getSecond()).m_7935385()) != null) {
                throw new IllegalStateException("Duplicate loot table " + identifierx);
            }
        }));
        C_1059317 c_1059317 = new C_1059317();

        for (Identifier identifier : Sets.difference(BuiltInLootTables.m_6517397(), map.keySet())) {
            c_1059317.m_8785516("Missing built-in table: " + identifier);
        }

        map.forEach((identifierx, lootTable) -> LootTables.m_2999234(c_1059317, identifierx, lootTable, map::get));
        Multimap<String, String> multimap = c_1059317.m_2133341();
        if (!multimap.isEmpty()) {
            multimap.forEach((string, string2) -> f_6366812.warn("Found validation problem in " + string + ": " + string2));
            throw new IllegalStateException("Failed to validate loot tables, see logs");
        }

        map.forEach((identifierx, lootTable) -> {
            Path path2 = m_6912083(path, identifierx);

            try {
                DataProvider.m_3404755(f_7689926, hashCache, LootTables.m_5582025(lootTable), path2);
            } catch (IOException iOException) {
                f_6366812.error("Couldn't save loot table {}", path2, iOException);
            }
        });
    }

    private static Path m_6912083(Path path, Identifier identifier) {
        return path.resolve("data/" + identifier.getNamespace() + "/loot_tables/" + identifier.getPath() + ".json");
    }

    @Override
    public String getName() {
        return "LootTables";
    }
}

