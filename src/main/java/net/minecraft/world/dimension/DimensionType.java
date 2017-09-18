package net.minecraft.world.dimension;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

public enum DimensionType {
    OVERWORLD(0, "overworld", "", OverworldDimension.class),
    NETHER(-1, "the_nether", "_nether", TheNetherDimension.class),
    THE_END(1, "the_end", "_end", TheEndDimension.class);

    private final int id;
    private final String name;
    private final String suffix;
    private final Class<? extends Dimension> dimensionClass;

    DimensionType(int i, String string, String string2, Class<? extends Dimension> class_) {
        this.id = i;
        this.name = string;
        this.suffix = string2;
        this.dimensionClass = class_;
    }

    public int getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public String getSuffix() {
        return this.suffix;
    }

    public Dimension create() {
        try {
            Constructor<? extends Dimension> constructor = this.dimensionClass.getConstructor();
            return constructor.newInstance();
        } catch (NoSuchMethodException noSuchMethodException) {
            throw new Error("Could not create new dimension", noSuchMethodException);
        } catch (InvocationTargetException invocationTargetException) {
            throw new Error("Could not create new dimension", invocationTargetException);
        } catch (InstantiationException instantiationException) {
            throw new Error("Could not create new dimension", instantiationException);
        } catch (IllegalAccessException illegalAccessException) {
            throw new Error("Could not create new dimension", illegalAccessException);
        }
    }

    public static DimensionType fromId(int id) {
        for (DimensionType dimensionType : values()) {
            if (dimensionType.getId() == id) {
                return dimensionType;
            }
        }

        throw new IllegalArgumentException("Invalid dimension id " + id);
    }

    public static DimensionType fromName(String name) {
        for (DimensionType dimensionType : values()) {
            if (dimensionType.getName().equals(name)) {
                return dimensionType;
            }
        }

        throw new IllegalArgumentException("Invalid dimension " + name);
    }
}

