package net.minecraft.server.jsonrpc.internalapi;

import java.util.Optional;
import java.util.Map.Entry;
import java.util.stream.Stream;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.jsonrpc.JsonRpcLogger;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.jsonrpc.methods.GameRulesService;
import net.minecraft.server.jsonrpc.methods.InvalidParameterJsonRpcException;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.GameRules;

public class MinecraftGameRuleService {
    private final DedicatedServer server;
    private final JsonRpcLogger jsonrpcLogger;

    public MinecraftGameRuleService(DedicatedServer dedicatedServer, JsonRpcLogger jsonRpcLogger) {
        this.server = dedicatedServer;
        this.jsonrpcLogger = jsonRpcLogger;
    }

    public GameRulesService.TypedRule updateGameRule(GameRulesService.UntypedRule untypedRule, ClientInfo clientInfo) {
        GameRules.Value<?> value = this.getRuleValue(untypedRule.key());
        String string = value.serialize();
        if (value instanceof GameRules.BooleanValue booleanValue) {
            booleanValue.set(Boolean.parseBoolean(untypedRule.value()), this.server);
        } else {
            if (!(value instanceof GameRules.IntegerValue integerValue)) {
                throw new InvalidParameterJsonRpcException("Unknown rule type for key: " + untypedRule.key());
            }

            integerValue.set(Integer.parseInt(untypedRule.value()), this.server);
        }

        GameRulesService.TypedRule typedRule = this.getTypedRule(untypedRule.key(), value);
        this.jsonrpcLogger.log(clientInfo, "Game rule '{}' updated from '{}' to '{}'", typedRule.key(), string, typedRule.value());
        this.server.onGameRuleChanged(untypedRule.key(), value);
        return typedRule;
    }

    public <T extends GameRules.Value<T>> T getRule(GameRules.Key<T> key) {
        return this.server.getGameRules().getRule(key);
    }

    public GameRulesService.TypedRule getTypedRule(String string, GameRules.Value<?> value) {
        return switch (value) {
            case GameRules.BooleanValue booleanValue -> new GameRulesService.TypedRule(
                string, String.valueOf(booleanValue.get()), GameRulesService.RuleType.BOOL
            );
            case GameRules.IntegerValue integerValue -> new GameRulesService.TypedRule(
                string, String.valueOf(integerValue.get()), GameRulesService.RuleType.INT
            );
            default -> throw new InvalidParameterJsonRpcException("Unknown rule type");
        };
    }

    public Stream<Entry<GameRules.Key<?>, GameRules.Type<?>>> getAvailableGameRules() {
        FeatureFlagSet featureFlagSet = this.server.getWorldData().getLevelSettings().getDataConfiguration().enabledFeatures();
        return GameRules.availableRules(featureFlagSet);
    }

    private Optional<GameRules.Key<?>> getRuleKey(String string) {
        Stream<Entry<GameRules.Key<?>, GameRules.Type<?>>> stream = this.getAvailableGameRules();
        return stream.filter(entry -> entry.getKey().getId().equals(string)).findFirst().map(Entry::getKey);
    }

    private GameRules.Value<?> getRuleValue(String string) {
        GameRules.Key<?> key = this.getRuleKey(string).orElseThrow(() -> new InvalidParameterJsonRpcException("Game rule '" + string + "' does not exist"));
        return this.server.getGameRules().getRule((GameRules.Key<GameRules.Value<?>>)key);
    }
}

