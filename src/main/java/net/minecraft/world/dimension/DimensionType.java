package net.minecraft.world.dimension;

import java.io.File;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.IdRegistry;

public class DimensionType {
    private static final IdRegistry<Identifier, DimensionType> REGISTRY = new IdRegistry<>();
    public static final DimensionType OVERWORLD = register("overworld", new DimensionType(1, "", "", OverworldDimension::new));
    public static final DimensionType NETHER = register("the_nether", new DimensionType(0, "_nether", "DIM-1", NetherDimension::new));
    public static final DimensionType THE_END = register("the_end", new DimensionType(2, "_end", "DIM1", TheEndDimension::new));
    private final int id;
    private final String key;
    private final String suffix;
    private final Supplier<? extends Dimension> factory;

    private static DimensionType register(String string, DimensionType dimensionType) {
        REGISTRY.register(dimensionType.id, new Identifier(string), dimensionType);
        return dimensionType;
    }

    protected DimensionType(int i, String string, String string2, Supplier<? extends Dimension> supplier) {
        this.id = i;
        this.key = string;
        this.suffix = string2;
        this.factory = supplier;
    }

    public static Iterable<DimensionType> getAll() {
        return REGISTRY;
    }

    public int getId() {
        return this.id + -1;
    }

    public String getKey() {
        return this.key;
    }

    public File getDir(File file) {
        return this.suffix.isEmpty() ? file : new File(file, this.suffix);
    }

    public Dimension create() {
        return this.factory.get();
    }

    @Override
    public String toString() {
        return getKey(this).toString();
    }

    @Nullable
    public static DimensionType byId(int i) {
        return REGISTRY.get(i - -1);
    }

    @Nullable
    public static DimensionType byKey(Identifier identifier) {
        return REGISTRY.get(identifier);
    }

    @Nullable
    public static Identifier getKey(DimensionType dimensionType) {
        return REGISTRY.getKey(dimensionType);
    }
}

