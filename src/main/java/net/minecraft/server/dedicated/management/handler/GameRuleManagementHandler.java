package net.minecraft.server.dedicated.management.handler;

import java.util.Map.Entry;
import java.util.stream.Stream;
import net.minecraft.server.dedicated.management.dispatch.GameRuleRpcDispatcher;
import net.minecraft.server.dedicated.management.network.ManagementConnectionId;
import net.minecraft.world.GameRules;

public interface GameRuleManagementHandler {
    GameRuleRpcDispatcher.TypedRule updateRule(GameRuleRpcDispatcher.UntypedRule untypedRule, ManagementConnectionId remote);

    <T extends GameRules.Rule<T>> T getRule(GameRules.Key<T> key);

    GameRuleRpcDispatcher.TypedRule toTypedRule(String name, GameRules.Rule<?> gameRule);

    Stream<Entry<GameRules.Key<?>, GameRules.Type<?>>> getRules();
}

