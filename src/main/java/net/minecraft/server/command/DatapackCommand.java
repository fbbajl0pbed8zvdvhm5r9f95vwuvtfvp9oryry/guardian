package net.minecraft.server.command;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.List;
import net.minecraft.resource.pack.repository.PackRepository;
import net.minecraft.resource.pack.repository.UnopenedPack;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TextUtils;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.WorldData;
import net.minecraft.world.dimension.DimensionType;

public class DatapackCommand {
    private static final DynamicCommandExceptionType UNKNOWN_DATAPACK_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.datapack.unknown", object)
    );
    private static final DynamicCommandExceptionType FAILED_TO_ENABLE_DATAPACK_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.datapack.enable.failed", object)
    );
    private static final DynamicCommandExceptionType FAILED_TO_DISABLE_DATAPACK_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.datapack.disable.failed", object)
    );
    private static final SuggestionProvider<CommandSourceStack> SELECTED_DATAPACK_SUGGESTIONS = (commandContext, suggestionsBuilder) -> net.minecraft.command.SuggestionProvider.suggestMatching(
        commandContext.getSource().getServer().getDataPackManager().getSelected().stream().map(UnopenedPack::getId).map(StringArgumentType::escapeIfRequired),
        suggestionsBuilder
    );
    private static final SuggestionProvider<CommandSourceStack> AVAILABLE_DATAPACK_SUGGESTIONS = (commandContext, suggestionsBuilder) -> net.minecraft.command.SuggestionProvider.suggestMatching(
        commandContext.getSource().getServer().getDataPackManager().getUnselected().stream().map(UnopenedPack::getId).map(StringArgumentType::escapeIfRequired),
        suggestionsBuilder
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("datapack")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.literal("enable")
                        .then(
                            CommandManager.argument("name", StringArgumentType.string())
                                .suggests(AVAILABLE_DATAPACK_SUGGESTIONS)
                                .executes(
                                    commandContext -> executeEnable(
                                        commandContext.getSource(),
                                        getPackContainer(commandContext, "name", true),
                                        (list, unopenedPack) -> unopenedPack.getPosition().insert(list, unopenedPack, unopenedPackx -> unopenedPackx, false)
                                    )
                                )
                                .then(
                                    CommandManager.literal("after")
                                        .then(
                                            CommandManager.argument("existing", StringArgumentType.string())
                                                .suggests(SELECTED_DATAPACK_SUGGESTIONS)
                                                .executes(
                                                    commandContext -> executeEnable(
                                                        commandContext.getSource(),
                                                        getPackContainer(commandContext, "name", true),
                                                        (list, unopenedPack) -> list.add(
                                                            list.indexOf(getPackContainer(commandContext, "existing", false)) + 1, unopenedPack
                                                        )
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("before")
                                        .then(
                                            CommandManager.argument("existing", StringArgumentType.string())
                                                .suggests(SELECTED_DATAPACK_SUGGESTIONS)
                                                .executes(
                                                    commandContext -> executeEnable(
                                                        commandContext.getSource(),
                                                        getPackContainer(commandContext, "name", true),
                                                        (list, unopenedPack) -> list.add(
                                                            list.indexOf(getPackContainer(commandContext, "existing", false)), unopenedPack
                                                        )
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("last")
                                        .executes(
                                            commandContext -> executeEnable(
                                                commandContext.getSource(), getPackContainer(commandContext, "name", true), List::add
                                            )
                                        )
                                )
                                .then(
                                    CommandManager.literal("first")
                                        .executes(
                                            commandContext -> executeEnable(
                                                commandContext.getSource(),
                                                getPackContainer(commandContext, "name", true),
                                                (list, unopenedPack) -> list.add(0, unopenedPack)
                                            )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.literal("disable")
                        .then(
                            CommandManager.argument("name", StringArgumentType.string())
                                .suggests(SELECTED_DATAPACK_SUGGESTIONS)
                                .executes(commandContext -> executeDisable(commandContext.getSource(), getPackContainer(commandContext, "name", false)))
                        )
                )
                .then(
                    CommandManager.literal("list")
                        .executes(commandContext -> executeList(commandContext.getSource()))
                        .then(CommandManager.literal("available").executes(commandContext -> executeListAvailable(commandContext.getSource())))
                        .then(CommandManager.literal("enabled").executes(commandContext -> executeListEnabled(commandContext.getSource())))
                )
        );
    }

    private static int executeEnable(CommandSourceStack commandSourceStack, UnopenedPack unopenedPack, DatapackCommand.Inserter inserter) throws CommandSyntaxException {
        PackRepository<UnopenedPack> packRepository = commandSourceStack.getServer().getDataPackManager();
        List<UnopenedPack> list = Lists.newArrayList(packRepository.getSelected());
        inserter.apply(list, unopenedPack);
        packRepository.select(list);
        WorldData worldData = commandSourceStack.getServer().getWorld(DimensionType.OVERWORLD).getData();
        worldData.getEnabledDataPacks().clear();
        packRepository.getSelected().forEach(unopenedPackx -> worldData.getEnabledDataPacks().add(unopenedPackx.getId()));
        worldData.getDisabledDataPacks().remove(unopenedPack.getId());
        commandSourceStack.sendSuccess(new TranslatableText("commands.datapack.enable.success", unopenedPack.getFormattedId(true)), true);
        commandSourceStack.getServer().reloadResources();
        return packRepository.getSelected().size();
    }

    private static int executeDisable(CommandSourceStack commandSourceStack, UnopenedPack unopenedPack) {
        PackRepository<UnopenedPack> packRepository = commandSourceStack.getServer().getDataPackManager();
        List<UnopenedPack> list = Lists.newArrayList(packRepository.getSelected());
        list.remove(unopenedPack);
        packRepository.select(list);
        WorldData worldData = commandSourceStack.getServer().getWorld(DimensionType.OVERWORLD).getData();
        worldData.getEnabledDataPacks().clear();
        packRepository.getSelected().forEach(unopenedPackx -> worldData.getEnabledDataPacks().add(unopenedPackx.getId()));
        worldData.getDisabledDataPacks().add(unopenedPack.getId());
        commandSourceStack.sendSuccess(new TranslatableText("commands.datapack.disable.success", unopenedPack.getFormattedId(true)), true);
        commandSourceStack.getServer().reloadResources();
        return packRepository.getSelected().size();
    }

    private static int executeList(CommandSourceStack commandSourceStack) {
        return executeListEnabled(commandSourceStack) + executeListAvailable(commandSourceStack);
    }

    private static int executeListAvailable(CommandSourceStack commandSourceStack) {
        PackRepository<UnopenedPack> packRepository = commandSourceStack.getServer().getDataPackManager();
        if (packRepository.getUnselected().isEmpty()) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.datapack.list.available.none"), false);
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText(
                    "commands.datapack.list.available.success",
                    packRepository.getUnselected().size(),
                    TextUtils.join(packRepository.getUnselected(), unopenedPack -> unopenedPack.getFormattedId(false))
                ),
                false
            );
        }

        return packRepository.getUnselected().size();
    }

    private static int executeListEnabled(CommandSourceStack commandSourceStack) {
        PackRepository<UnopenedPack> packRepository = commandSourceStack.getServer().getDataPackManager();
        if (packRepository.getSelected().isEmpty()) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.datapack.list.enabled.none"), false);
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText(
                    "commands.datapack.list.enabled.success",
                    packRepository.getSelected().size(),
                    TextUtils.join(packRepository.getSelected(), unopenedPack -> unopenedPack.getFormattedId(true))
                ),
                false
            );
        }

        return packRepository.getSelected().size();
    }

    private static UnopenedPack getPackContainer(CommandContext<CommandSourceStack> commandContext, String string, boolean bl) throws CommandSyntaxException {
        String string2 = StringArgumentType.getString(commandContext, string);
        PackRepository<UnopenedPack> packRepository = commandContext.getSource().getServer().getDataPackManager();
        UnopenedPack unopenedPack = packRepository.getPack(string2);
        if (unopenedPack == null) {
            throw UNKNOWN_DATAPACK_EXCEPTION.create(string2);
        } else {
            boolean bl2 = packRepository.getSelected().contains(unopenedPack);
            if (bl && bl2) {
                throw FAILED_TO_ENABLE_DATAPACK_EXCEPTION.create(string2);
            } else if (!bl && !bl2) {
                throw FAILED_TO_DISABLE_DATAPACK_EXCEPTION.create(string2);
            } else {
                return unopenedPack;
            }
        }
    }

    interface Inserter {
        void apply(List<UnopenedPack> list, UnopenedPack unopenedPack) throws CommandSyntaxException;
    }
}

