package net.minecraft.server.dedicated.management.handler;

import java.util.Optional;
import java.util.Map.Entry;
import java.util.stream.Stream;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;
import net.minecraft.server.dedicated.management.ManagementLogger;
import net.minecraft.server.dedicated.management.RpcException;
import net.minecraft.server.dedicated.management.dispatch.GameRuleRpcDispatcher;
import net.minecraft.server.dedicated.management.network.ManagementConnectionId;
import net.minecraft.world.GameRules;

public class GameRuleManagementHandlerImpl implements GameRuleManagementHandler {
    private final MinecraftDedicatedServer server;
    private final ManagementLogger logger;

    public GameRuleManagementHandlerImpl(MinecraftDedicatedServer server, ManagementLogger logger) {
        this.server = server;
        this.logger = logger;
    }

    @Override
    public GameRuleRpcDispatcher.TypedRule updateRule(GameRuleRpcDispatcher.UntypedRule untypedRule, ManagementConnectionId remote) {
        GameRules.Rule<?> rule = this.getRule(untypedRule.key());
        String string = rule.serialize();
        if (rule instanceof GameRules.BooleanRule booleanRule) {
            booleanRule.set(Boolean.parseBoolean(untypedRule.value()), this.server);
        } else {
            if (!(rule instanceof GameRules.IntRule intRule)) {
                throw new RpcException("Unknown rule type for key: " + untypedRule.key());
            }

            intRule.set(Integer.parseInt(untypedRule.value()), this.server);
        }

        GameRuleRpcDispatcher.TypedRule typedRule = this.toTypedRule(untypedRule.key(), rule);
        this.logger.logAction(remote, "Game rule '{}' updated from '{}' to '{}'", typedRule.key(), string, typedRule.value());
        this.server.onGameRuleUpdated(untypedRule.key(), rule);
        return typedRule;
    }

    @Override
    public <T extends GameRules.Rule<T>> T getRule(GameRules.Key<T> key) {
        return this.server.getGameRules().get(key);
    }

    @Override
    public GameRuleRpcDispatcher.TypedRule toTypedRule(String name, GameRules.Rule<?> gameRule) {
        return switch (gameRule) {
            case GameRules.BooleanRule booleanRule -> new GameRuleRpcDispatcher.TypedRule(
                name, String.valueOf(booleanRule.get()), GameRuleRpcDispatcher.GameRuleType.BOOL
            );
            case GameRules.IntRule intRule -> new GameRuleRpcDispatcher.TypedRule(name, String.valueOf(intRule.get()), GameRuleRpcDispatcher.GameRuleType.INT);
            default -> throw new RpcException("Unknown rule type");
        };
    }

    @Override
    public Stream<Entry<GameRules.Key<?>, GameRules.Type<?>>> getRules() {
        FeatureSet featureSet = this.server.getSaveProperties().getLevelInfo().getDataConfiguration().enabledFeatures();
        return GameRules.streamAllRules(featureSet);
    }

    private Optional<GameRules.Key<?>> getRuleKey(String name) {
        Stream<Entry<GameRules.Key<?>, GameRules.Type<?>>> stream = this.getRules();
        return stream.filter(entry -> entry.getKey().getName().equals(name)).findFirst().map(Entry::getKey);
    }

    private GameRules.Rule<?> getRule(String name) {
        GameRules.Key<?> key = this.getRuleKey(name).orElseThrow(() -> new RpcException("Game rule '" + name + "' does not exist"));
        return this.server.getGameRules().get((GameRules.Key<GameRules.Rule<?>>)key);
    }
}

