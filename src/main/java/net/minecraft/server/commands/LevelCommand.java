package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.DimensionGenerator;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WorldModifiers;
import net.minecraft.world.level.mines.SpecialMine;
import net.minecraft.world.level.mines.WorldEffect;

public class LevelCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher, CommandBuildContext commandBuildContext) {
        commandDispatcher.register(
            Commands.literal("level")
                .requires(commandSourceStack -> commandSourceStack.hasPermission(2))
                .then(Commands.literal("hub").executes(commandContext -> teleportToHub(commandContext.getSource())))
                .then(
                    Commands.literal("from")
                        .then(Commands.literal("item").executes(commandContext -> fromItem(commandContext.getSource())))
                        .then(Commands.literal("effects").then(effectList(commandBuildContext, 0, 20)))
                        .then(
                            Commands.literal("mine")
                                .then(
                                    Commands.argument("mine", ResourceArgument.resource(commandBuildContext, Registries.SPECIAL_MINE))
                                        .executes(
                                            commandContext -> fromMine(
                                                commandContext.getSource(), ResourceArgument.getResource(commandContext, "mine", Registries.SPECIAL_MINE)
                                            )
                                        )
                                )
                        )
                )
        );
    }

    private static RequiredArgumentBuilder<CommandSourceStack, Holder.Reference<WorldEffect>> effectList(CommandBuildContext commandBuildContext, int i, int j) {
        RequiredArgumentBuilder<CommandSourceStack, Holder.Reference<WorldEffect>> requiredArgumentBuilder = Commands.argument(
                "effect" + i, ResourceArgument.resource(commandBuildContext, Registries.WORLD_EFFECT)
            )
            .executes(commandContext -> fromEffectList(commandContext, i));
        return i == j ? requiredArgumentBuilder : requiredArgumentBuilder.then(effectList(commandBuildContext, i + 1, j));
    }

    private static int fromEffectList(CommandContext<CommandSourceStack> commandContext, int i) throws CommandSyntaxException {
        List<WorldEffect> list = new ArrayList<>();

        for (int j = 0; j <= i; j++) {
            list.add(ResourceArgument.getResource(commandContext, "effect" + j, Registries.WORLD_EFFECT).value());
        }

        return fromEffects(commandContext.getSource(), list);
    }

    private static int fromItem(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        ServerPlayer serverPlayer = commandSourceStack.getPlayerOrException();
        ItemStack itemStack = serverPlayer.getMainHandItem();
        WorldModifiers worldModifiers = itemStack.get(DataComponents.WORLD_MODIFIERS);
        if (worldModifiers == null) {
            throw new SimpleCommandExceptionType(Component.literal("Item bork. Plz fix")).create();
        }

        List<WorldEffect> list = worldModifiers.effects();
        return fromEffects(commandSourceStack, list);
    }

    private static int fromMine(CommandSourceStack commandSourceStack, Holder<SpecialMine> holder) throws CommandSyntaxException {
        List<WorldEffect> list = holder.value().instantiate(commandSourceStack.getLevel());
        return fromEffects(commandSourceStack, list, Optional.of(holder.value()));
    }

    private static int fromEffects(CommandSourceStack commandSourceStack, List<WorldEffect> list) throws CommandSyntaxException {
        return fromEffects(commandSourceStack, list, Optional.empty());
    }

    private static int fromEffects(CommandSourceStack commandSourceStack, List<WorldEffect> list, Optional<SpecialMine> optional) throws CommandSyntaxException {
        DimensionGenerator.GeneratedDimension generatedDimension = DimensionGenerator.generateDimension(commandSourceStack.theGame(), list, optional);
        ResourceLocation resourceLocation = generatedDimension.id().location();
        commandSourceStack.sendSuccess(() -> Component.translatable("commands.level.success", Component.translationArg(resourceLocation)), true);
        generatedDimension.synchronize().run();

        for (ServerPlayer serverPlayer : commandSourceStack.getLevel().players()) {
            serverPlayer.swapInventoryFromHub();
        }

        commandSourceStack.theGame().server().sayGoodbye().thenAcceptAsync(minecraftServer -> {
            ServerLevel serverLevel = minecraftServer.theGame().getLevel(Registries.levelStemToLevel(generatedDimension.id()));
            if (serverLevel != null) {
                serverLevel.teleportAllPlayersToMine(false, Optional.empty());
            }
        }, commandSourceStack.theGame().server());
        return 1;
    }

    private static int teleportToHub(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        commandSourceStack.getLevel().players().forEach(serverPlayer -> serverPlayer.setRevisiting(false));
        commandSourceStack.getLevel().handleMineWin(BlockPos.ZERO);
        return 1;
    }
}

