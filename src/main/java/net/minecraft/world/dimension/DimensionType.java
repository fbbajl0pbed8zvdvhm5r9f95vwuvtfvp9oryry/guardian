package net.minecraft.world.dimension;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.io.File;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_32694969;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;

public class DimensionType implements C_32694969 {
    public static final DimensionType OVERWORLD = register("overworld", new DimensionType(1, "", "", OverworldDimension::new, true));
    public static final DimensionType NETHER = register("the_nether", new DimensionType(0, "_nether", "DIM-1", NetherDimension::new, false));
    public static final DimensionType THE_END = register("the_end", new DimensionType(2, "_end", "DIM1", TheEndDimension::new, false));
    private final int id;
    private final String key;
    private final String suffix;
    private final BiFunction<World, DimensionType, ? extends Dimension> factory;
    private final boolean f_13545564;

    private static DimensionType register(String string, DimensionType dimensionType) {
        return Registry.register(Registry.DIMENSION_TYPE, dimensionType.id, string, dimensionType);
    }

    protected DimensionType(int i, String string, String string2, BiFunction<World, DimensionType, ? extends Dimension> biFunction, boolean bl) {
        this.id = i;
        this.key = string;
        this.suffix = string2;
        this.factory = biFunction;
        this.f_13545564 = bl;
    }

    public static DimensionType m_28506284(Dynamic<?> dynamic) {
        return Registry.DIMENSION_TYPE.getOrDefault(new Identifier(dynamic.asString("")));
    }

    public static Iterable<DimensionType> getAll() {
        return Registry.DIMENSION_TYPE;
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

    public Dimension create(World world) {
        return this.factory.apply(world, this);
    }

    @Override
    public String toString() {
        return getKey(this).toString();
    }

    @Nullable
    public static DimensionType byId(int i) {
        return Registry.DIMENSION_TYPE.get(i - -1);
    }

    @Nullable
    public static DimensionType byKey(Identifier identifier) {
        return Registry.DIMENSION_TYPE.getOrDefault(identifier);
    }

    @Nullable
    public static Identifier getKey(DimensionType dimensionType) {
        return Registry.DIMENSION_TYPE.getKey(dimensionType);
    }

    public boolean m_89598815() {
        return this.f_13545564;
    }

    @Override
    public <T> T m_66868116(DynamicOps<T> dynamicOps) {
        return dynamicOps.createString(Registry.DIMENSION_TYPE.getKey(this).toString());
    }
}

