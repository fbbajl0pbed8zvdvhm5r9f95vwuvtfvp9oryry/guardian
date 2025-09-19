package net.minecraft.server.dedicated.management.schema;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.server.dedicated.management.UriUtil;
import net.minecraft.server.dedicated.management.dispatch.GameRuleRpcDispatcher;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;

public record RpcSchema(
    Optional<URI> reference, Optional<String> type, Optional<RpcSchema> items, Optional<Map<String, RpcSchema>> properties, Optional<List<String>> enumValues
) {
    public static final Codec<RpcSchema> CODEC = Codec.recursive(
        "Schema",
        codec -> RecordCodecBuilder.create(
            instance -> instance.group(
                    UriUtil.URI_CODEC.optionalFieldOf("$ref").forGetter(RpcSchema::reference),
                    Codec.STRING.optionalFieldOf("type").forGetter(RpcSchema::type),
                    codec.optionalFieldOf("items").forGetter(RpcSchema::items),
                    Codec.unboundedMap(Codec.STRING, codec).optionalFieldOf("properties").forGetter(RpcSchema::properties),
                    Codec.STRING.listOf().optionalFieldOf("enum").forGetter(RpcSchema::enumValues)
                )
                .apply(instance, RpcSchema::new)
        )
    );
    private static final List<RpcSchemaEntry> REGISTERED_SCHEMAS = new ArrayList<>();
    public static final RpcSchema BOOLEAN = ofLiteral("boolean");
    public static final RpcSchema INTEGER = ofLiteral("integer");
    public static final RpcSchema NUMBER = ofLiteral("number");
    public static final RpcSchema STRING = ofLiteral("string");
    public static final RpcSchema PLAYER_ID = STRING;
    public static final RpcSchemaEntry DIFFICULTY = registerEntry("difficulty", ofEnum(Difficulty::values));
    public static final RpcSchemaEntry GAME_MODE = registerEntry("game_type", ofEnum(GameMode::values));
    public static final RpcSchemaEntry PLAYER = registerEntry("player", ofObject().withProperty("id", PLAYER_ID).withProperty("name", STRING));
    public static final RpcSchemaEntry VERSION = registerEntry("version", ofObject().withProperty("name", STRING).withProperty("protocol", INTEGER));
    public static final RpcSchemaEntry SERVER_STATE = registerEntry(
        "server_state", ofObject().withProperty("started", BOOLEAN).withProperty("players", PLAYER.ref().asArray()).withProperty("version", VERSION.ref())
    );
    public static final RpcSchema GAME_RULE_TYPE = ofEnum(GameRuleRpcDispatcher.GameRuleType::values);
    public static final RpcSchemaEntry TYPED_GAME_RULE = registerEntry(
        "typed_game_rule", ofObject().withProperty("key", STRING).withProperty("value", STRING).withProperty("type", GAME_RULE_TYPE)
    );
    public static final RpcSchemaEntry UNTYPED_GAME_RULE = registerEntry(
        "untyped_game_rule", ofObject().withProperty("key", STRING).withProperty("value", STRING)
    );
    public static final RpcSchemaEntry MESSAGE = registerEntry(
        "message", ofObject().withProperty("literal", STRING).withProperty("translatable", STRING).withProperty("translatableParams", STRING.asArray())
    );
    public static final RpcSchemaEntry SYSTEM_MESSAGE = registerEntry(
        "system_message",
        ofObject().withProperty("message", MESSAGE.ref()).withProperty("overlay", BOOLEAN).withProperty("receivingPlayers", PLAYER.ref().asArray())
    );
    public static final RpcSchemaEntry KICK_PLAYER = registerEntry(
        "kick_player", ofObject().withProperty("message", MESSAGE.ref()).withProperty("players", PLAYER.ref().asArray())
    );
    public static final RpcSchemaEntry OPERATOR = registerEntry(
        "operator", ofObject().withProperty("player", PLAYER.ref()).withProperty("bypassesPlayerLimit", BOOLEAN).withProperty("permissionLevel", INTEGER)
    );
    public static final RpcSchemaEntry INCOMING_IP_BAN = registerEntry(
        "incoming_ip_ban",
        ofObject()
            .withProperty("player", PLAYER.ref())
            .withProperty("ip", STRING)
            .withProperty("reason", STRING)
            .withProperty("source", STRING)
            .withProperty("expires", STRING)
    );
    public static final RpcSchemaEntry IP_BAN = registerEntry(
        "ip_ban", ofObject().withProperty("ip", STRING).withProperty("reason", STRING).withProperty("source", STRING).withProperty("expires", STRING)
    );
    public static final RpcSchemaEntry USER_BAN = registerEntry(
        "user_ban",
        ofObject().withProperty("player", PLAYER.ref()).withProperty("reason", STRING).withProperty("source", STRING).withProperty("expires", STRING)
    );

    private static RpcSchemaEntry registerEntry(String reference, RpcSchema schema) {
        RpcSchemaEntry rpcSchemaEntry = new RpcSchemaEntry(reference, UriUtil.createSchemasUri(reference), schema);
        REGISTERED_SCHEMAS.add(rpcSchemaEntry);
        return rpcSchemaEntry;
    }

    public static List<RpcSchemaEntry> getRegisteredSchemas() {
        return REGISTERED_SCHEMAS;
    }

    public static RpcSchema ofReference(URI reference) {
        return new RpcSchema(Optional.of(reference), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
    }

    public static RpcSchema ofLiteral(String literal) {
        return new RpcSchema(Optional.empty(), Optional.of(literal), Optional.empty(), Optional.empty(), Optional.empty());
    }

    public static <E extends Enum<E> & StringIdentifiable> RpcSchema ofEnum(Supplier<E[]> values) {
        List<String> list = Stream.<Enum>of((Enum[])values.get()).map(value -> ((StringIdentifiable)value).asString()).toList();
        return ofList(list);
    }

    public static RpcSchema ofList(List<String> values) {
        return new RpcSchema(Optional.empty(), Optional.of("string"), Optional.empty(), Optional.empty(), Optional.of(values));
    }

    public static RpcSchema ofArray(RpcSchema rpcSchema) {
        return new RpcSchema(Optional.empty(), Optional.of("array"), Optional.of(rpcSchema), Optional.empty(), Optional.empty());
    }

    public static RpcSchema ofObject() {
        return new RpcSchema(Optional.empty(), Optional.of("object"), Optional.empty(), Optional.empty(), Optional.empty());
    }

    public static RpcSchema ofObjectWithProperties(Map<String, RpcSchema> itemSchemaMap) {
        return new RpcSchema(Optional.empty(), Optional.of("object"), Optional.empty(), Optional.of(itemSchemaMap), Optional.empty());
    }

    public RpcSchema withProperty(String reference, RpcSchema rpcSchema) {
        HashMap<String, RpcSchema> hashMap = new HashMap<>();
        this.properties.ifPresent(hashMap::putAll);
        hashMap.put(reference, rpcSchema);
        return ofObjectWithProperties(hashMap);
    }

    public RpcSchema asArray() {
        return ofArray(this);
    }
}

