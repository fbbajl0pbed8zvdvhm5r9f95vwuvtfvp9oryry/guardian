package net.minecraft.server.dedicated.management.schema;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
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
    Optional<URI> reference,
    Optional<String> type,
    Optional<RpcItemSchema> items,
    Optional<Map<String, RpcItemSchema>> properties,
    Optional<List<String>> enumValues
) {
    public static final MapCodec<RpcSchema> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                UriUtil.URI_CODEC.optionalFieldOf("$ref").forGetter(RpcSchema::reference),
                Codec.STRING.optionalFieldOf("type").forGetter(RpcSchema::type),
                RpcItemSchema.CODEC.codec().optionalFieldOf("items").forGetter(RpcSchema::items),
                Codec.unboundedMap(Codec.STRING, RpcItemSchema.CODEC.codec()).optionalFieldOf("properties").forGetter(RpcSchema::properties),
                Codec.STRING.listOf().optionalFieldOf("enum").forGetter(RpcSchema::enumValues)
            )
            .apply(instance, RpcSchema::new)
    );
    private static final List<RpcSchemaEntry> REGISTERED_SCHEMAS = new ArrayList<>();
    public static final RpcSchema BOOLEAN = ofLiteral("boolean");
    public static final RpcSchema INTEGER = ofLiteral("integer");
    public static final RpcSchema NUMBER = ofLiteral("number");
    public static final RpcSchema STRING = ofLiteral("string");
    public static final RpcSchema PLAYER_ID = STRING;
    public static final RpcSchema PLAYER_IDS = PLAYER_ID.asArray();
    public static final RpcSchemaEntry DIFFICULTY = registerEntry("difficulty", ofEnum(Difficulty::values));
    public static final RpcSchemaEntry GAME_MODE = registerEntry("game_type", ofEnum(GameMode::values));
    public static final RpcSchemaEntry PLAYER = registerEntry(
        "player", ofObject().withProperty("id", PLAYER_ID.toItemSchema()).withProperty("name", STRING.toItemSchema())
    );
    public static final RpcSchemaEntry VERSION = registerEntry(
        "version", ofObject().withProperty("name", STRING.toItemSchema()).withProperty("protocol", INTEGER.toItemSchema())
    );
    public static final RpcSchemaEntry SERVER_STATE = registerEntry(
        "server_state",
        ofObject()
            .withProperty("started", BOOLEAN.toItemSchema())
            .withProperty("players", PLAYER.ref().asArray().toItemSchema())
            .withProperty("version", VERSION.ref().toItemSchema())
    );
    public static final RpcSchema GAME_RULE_TYPE = ofEnum(GameRuleRpcDispatcher.GameRuleType::values);
    public static final RpcSchemaEntry TYPED_GAME_RULE = registerEntry(
        "typed_game_rule",
        ofObject()
            .withProperty("key", RpcItemSchema.ofType("string"))
            .withProperty("value", STRING.toItemSchema())
            .withProperty("type", GAME_RULE_TYPE.toItemSchema())
    );
    public static final RpcSchemaEntry UNTYPED_GAME_RULE = registerEntry(
        "untyped_game_rule", ofObject().withProperty("key", RpcItemSchema.ofType("string")).withProperty("value", STRING.toItemSchema())
    );
    public static final RpcSchemaEntry MESSAGE = registerEntry(
        "message",
        ofObject()
            .withProperty("literal", STRING.toItemSchema())
            .withProperty("translatable", STRING.toItemSchema())
            .withProperty("translatableParams", STRING.asArray().toItemSchema())
    );
    public static final RpcSchemaEntry SYSTEM_MESSAGE = registerEntry(
        "system_message",
        ofObject()
            .withProperty("message", MESSAGE.ref().toItemSchema())
            .withProperty("overlay", BOOLEAN.toItemSchema())
            .withProperty("receivingPlayers", PLAYER.ref().asArray().toItemSchema())
    );
    public static final RpcSchemaEntry KICK_PLAYER = registerEntry(
        "kick_player", ofObject().withProperty("message", MESSAGE.ref().toItemSchema()).withProperty("players", PLAYER.ref().asArray().toItemSchema())
    );
    public static final RpcSchemaEntry OPERATOR = registerEntry(
        "operator",
        ofObject()
            .withProperty("player", PLAYER.ref().toItemSchema())
            .withProperty("bypassesPlayerLimit", BOOLEAN.toItemSchema())
            .withProperty("permissionLevel", INTEGER.toItemSchema())
    );
    public static final RpcSchemaEntry INCOMING_IP_BAN = registerEntry(
        "incoming_ip_ban",
        ofObject()
            .withProperty("player", PLAYER.ref().toItemSchema())
            .withProperty("ip", STRING.toItemSchema())
            .withProperty("reason", STRING.toItemSchema())
            .withProperty("source", STRING.toItemSchema())
            .withProperty("expires", STRING.toItemSchema())
    );
    public static final RpcSchemaEntry IP_BAN = registerEntry(
        "ip_ban",
        ofObject()
            .withProperty("ip", STRING.toItemSchema())
            .withProperty("reason", STRING.toItemSchema())
            .withProperty("source", STRING.toItemSchema())
            .withProperty("expires", STRING.toItemSchema())
    );
    public static final RpcSchemaEntry USER_BAN = registerEntry(
        "user_ban",
        ofObject()
            .withProperty("player", PLAYER.ref().toItemSchema())
            .withProperty("reason", STRING.toItemSchema())
            .withProperty("source", STRING.toItemSchema())
            .withProperty("expires", STRING.toItemSchema())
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

    public static RpcSchema ofArray(RpcItemSchema itemSchema) {
        return new RpcSchema(Optional.empty(), Optional.of("array"), Optional.of(itemSchema), Optional.empty(), Optional.empty());
    }

    public static RpcSchema ofObject() {
        return new RpcSchema(Optional.empty(), Optional.of("object"), Optional.empty(), Optional.empty(), Optional.empty());
    }

    public static RpcSchema ofObjectWithProperties(Map<String, RpcItemSchema> itemSchemaMap) {
        return new RpcSchema(Optional.empty(), Optional.of("object"), Optional.empty(), Optional.of(itemSchemaMap), Optional.empty());
    }

    public RpcSchema withProperty(String reference, RpcItemSchema schema) {
        HashMap<String, RpcItemSchema> hashMap = new HashMap<>();
        this.properties.ifPresent(hashMap::putAll);
        hashMap.put(reference, schema);
        return ofObjectWithProperties(hashMap);
    }

    public RpcSchema asArray() {
        return ofArray(this.toItemSchema());
    }

    public RpcItemSchema toItemSchema() {
        if (!this.items.isPresent() || !this.items.get().reference().isPresent() && !this.items.get().type().isPresent()) {
            return this.enumValues.isPresent()
                ? new RpcItemSchema(this.reference, this.type, Optional.empty(), this.enumValues)
                : new RpcItemSchema(this.reference, this.type, Optional.empty(), Optional.empty());
        } else {
            return new RpcItemSchema(
                this.reference,
                this.type,
                Optional.of(new RpcSchemaTypeReference(this.items.get().reference(), this.items.get().type(), Optional.empty())),
                Optional.empty()
            );
        }
    }
}

