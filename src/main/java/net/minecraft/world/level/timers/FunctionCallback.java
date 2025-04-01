package net.minecraft.world.level.timers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerFunctionManager;
import net.minecraft.server.TheGame;

public record FunctionCallback(ResourceLocation functionId) implements TimerCallback<TheGame> {
    public static final MapCodec<FunctionCallback> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(ResourceLocation.CODEC.fieldOf("Name").forGetter(FunctionCallback::functionId)).apply(instance, FunctionCallback::new)
    );

    public void handle(TheGame theGame, TimerQueue<TheGame> timerQueue, long l) {
        ServerFunctionManager serverFunctionManager = theGame.getFunctions();
        serverFunctionManager.get(this.functionId)
            .ifPresent(
                commandFunction -> serverFunctionManager.execute(
                    (CommandFunction<CommandSourceStack>)commandFunction, serverFunctionManager.getGameLoopSender()
                )
            );
    }

    @Override
    public MapCodec<FunctionCallback> codec() {
        return CODEC;
    }
}

