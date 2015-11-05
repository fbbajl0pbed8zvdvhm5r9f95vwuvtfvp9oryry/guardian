package net.minecraft.world.gen.loot.properties;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.resource.Identifier;

public class LootEntityProperties {
    private static final Map<Identifier, LootEntityProperty.Serializer<?>> SERIALIZERS_BY_ID = Maps.newHashMap();
    private static final Map<Class<? extends LootEntityProperty>, LootEntityProperty.Serializer<?>> SERIALIZERS_BY_TYPE = Maps.newHashMap();

    public static <T extends LootEntityProperty> void registerSerializer(LootEntityProperty.Serializer<? extends T> serializer) {
        Identifier identifier = serializer.getId();
        Class<T> class_ = (Class<T>)serializer.getType();
        if (SERIALIZERS_BY_ID.containsKey(identifier)) {
            throw new IllegalArgumentException("Can't re-register entity property name " + identifier);
        }

        if (SERIALIZERS_BY_TYPE.containsKey(class_)) {
            throw new IllegalArgumentException("Can't re-register entity property class " + class_.getName());
        }

        SERIALIZERS_BY_ID.put(identifier, serializer);
        SERIALIZERS_BY_TYPE.put(class_, serializer);
    }

    public static LootEntityProperty.Serializer<?> getSerializer(Identifier identifier) {
        LootEntityProperty.Serializer<?> serializer = SERIALIZERS_BY_ID.get(identifier);
        if (serializer == null) {
            throw new IllegalArgumentException("Unknown loot entity property '" + identifier + "'");
        } else {
            return serializer;
        }
    }

    public static <T extends LootEntityProperty> LootEntityProperty.Serializer<T> getSerializer(T lootEntityProperty) {
        LootEntityProperty.Serializer<?> serializer = SERIALIZERS_BY_TYPE.get(lootEntityProperty.getClass());
        if (serializer == null) {
            throw new IllegalArgumentException("Unknown loot entity property " + lootEntityProperty);
        } else {
            return (LootEntityProperty.Serializer<T>)serializer;
        }
    }

    static {
        registerSerializer(new OnFireProperty.Serializer());
    }
}

