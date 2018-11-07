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

public class C_60308303 implements DataProvider {
    private static final Logger f_97535512 = LogManager.getLogger();
    private static final Gson f_52390675 = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private final DataGenerator f_35058443;
    private final List<Pair<Supplier<Consumer<BiConsumer<Identifier, LootTable.C_96647086>>>, LootContextParameterSet>> f_51188073 = ImmutableList.of(
        Pair.of(C_49770954::new, C_70034155.f_13568358),
        Pair.of(C_21311657::new, C_70034155.f_44304498),
        Pair.of(C_89378069::new, C_70034155.f_42410675),
        Pair.of(C_63583284::new, C_70034155.f_02220120),
        Pair.of(C_84442852::new, C_70034155.f_33940570)
    );

    public C_60308303(DataGenerator dataGenerator) {
        this.f_35058443 = dataGenerator;
    }

    @Override
    public void run(HashCache hashCache) {
        Path path = this.f_35058443.getOutput();
        Map<Identifier, LootTable> map = Maps.newHashMap();
        this.f_51188073.forEach(pair -> pair.getFirst().get().accept((identifierx, c_96647086) -> {
            if (map.put(identifierx, c_96647086.m_88411316(pair.getSecond()).m_74891066()) != null) {
                throw new IllegalStateException("Duplicate loot table " + identifierx);
            }
        }));
        C_16997094 c_16997094 = new C_16997094();

        for (Identifier identifier : Sets.difference(BuiltInLootTables.m_06804875(), map.keySet())) {
            c_16997094.m_42554070("Missing built-in table: " + identifier);
        }

        map.forEach((identifierx, lootTable) -> LootTables.m_78452510(c_16997094, identifierx, lootTable, map::get));
        Multimap<String, String> multimap = c_16997094.m_35872246();
        if (!multimap.isEmpty()) {
            multimap.forEach((string, string2) -> f_97535512.warn("Found validation problem in " + string + ": " + string2));
            throw new IllegalStateException("Failed to validate loot tables, see logs");
        }

        map.forEach((identifierx, lootTable) -> {
            Path path2 = m_65879233(path, identifierx);

            try {
                DataProvider.m_28809866(f_52390675, hashCache, LootTables.m_19064268(lootTable), path2);
            } catch (IOException iOException) {
                f_97535512.error("Couldn't save loot table {}", path2, iOException);
            }
        });
    }

    private static Path m_65879233(Path path, Identifier identifier) {
        return path.resolve("data/" + identifier.getNamespace() + "/loot_tables/" + identifier.getPath() + ".json");
    }

    @Override
    public String getName() {
        return "LootTables";
    }
}

