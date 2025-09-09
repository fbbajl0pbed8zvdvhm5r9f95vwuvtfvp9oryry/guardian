package net.minecraft.server.dedicated.management.dispatch;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.server.dedicated.management.network.ManagementConnectionId;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.world.GameRules;

public class GameRuleRpcDispatcher {
    public static List<GameRuleRpcDispatcher.TypedRule> get(ManagementHandlerDispatcher dispatcher) {
        List<? extends GameRules.Key<?>> list = dispatcher.getGameRuleHandler().getRules().map(Entry::getKey).toList();
        List<GameRuleRpcDispatcher.TypedRule> list2 = new ArrayList<>();

        for (GameRules.Key<?> key : list) {
            GameRules.Rule<?> rule = dispatcher.getGameRuleHandler().getRule((GameRules.Key<GameRules.Rule<?>>)key);
            list2.add(toTypedRule(dispatcher, key.getName(), rule));
        }

        return list2;
    }

    public static GameRuleRpcDispatcher.TypedRule toTypedRule(ManagementHandlerDispatcher dispatcher, String name, GameRules.Rule<?> rule) {
        return dispatcher.getGameRuleHandler().toTypedRule(name, rule);
    }

    public static GameRuleRpcDispatcher.TypedRule updateRule(
        ManagementHandlerDispatcher dispatcher, GameRuleRpcDispatcher.UntypedRule untypedRule, ManagementConnectionId remote
    ) {
        return dispatcher.getGameRuleHandler().updateRule(untypedRule, remote);
    }

    public enum GameRuleType implements StringIdentifiable {
        INT("integer"),
        BOOL("boolean");

        private final String name;

        GameRuleType(final String name) {
            this.name = name;
        }

        @Override
        public String asString() {
            return this.name;
        }
    }

    public record TypedRule(String key, String value, GameRuleRpcDispatcher.GameRuleType type) {
        public static final MapCodec<GameRuleRpcDispatcher.TypedRule> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.STRING.fieldOf("key").forGetter(GameRuleRpcDispatcher.TypedRule::key),
                    Codec.STRING.fieldOf("value").forGetter(GameRuleRpcDispatcher.TypedRule::value),
                    StringIdentifiable.createCodec(GameRuleRpcDispatcher.GameRuleType::values).fieldOf("type").forGetter(GameRuleRpcDispatcher.TypedRule::type)
                )
                .apply(instance, GameRuleRpcDispatcher.TypedRule::new)
        );
    }

    public record UntypedRule(String key, String value) {
        public static final MapCodec<GameRuleRpcDispatcher.UntypedRule> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.STRING.fieldOf("key").forGetter(GameRuleRpcDispatcher.UntypedRule::key),
                    Codec.STRING.fieldOf("value").forGetter(GameRuleRpcDispatcher.UntypedRule::value)
                )
                .apply(instance, GameRuleRpcDispatcher.UntypedRule::new)
        );
    }
}

