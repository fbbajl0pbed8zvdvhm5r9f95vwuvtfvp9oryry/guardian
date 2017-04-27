package net.minecraft.world.dimension;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

public enum DimensionType {
    OVERWORLD(0, "overworld", "", OverworldDimension.class),
    NETHER(-1, "the_nether", "_nether", NetherDimension.class),
    THE_END(1, "the_end", "_end", TheEndDimension.class);

    private final int id;
    private final String key;
    private final String suffix;
    private final Class<? extends Dimension> type;

    DimensionType(int i, String string, String string2, Class<? extends Dimension> class_) {
        this.id = i;
        this.key = string;
        this.suffix = string2;
        this.type = class_;
    }

    public int getId() {
        return this.id;
    }

    public String getKey() {
        return this.key;
    }

    public String getSuffix() {
        return this.suffix;
    }

    public Dimension create() {
        try {
            Constructor<? extends Dimension> constructor = this.type.getConstructor();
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

    public static DimensionType byId(int i) {
        for (DimensionType dimensionType : values()) {
            if (dimensionType.getId() == i) {
                return dimensionType;
            }
        }

        throw new IllegalArgumentException("Invalid dimension id " + i);
    }

    public static DimensionType byKey(String string) {
        for (DimensionType dimensionType : values()) {
            if (dimensionType.getKey().equals(string)) {
                return dimensionType;
            }
        }

        throw new IllegalArgumentException("Invalid dimension " + string);
    }
}

