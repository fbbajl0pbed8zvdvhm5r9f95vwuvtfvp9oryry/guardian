package net.minecraft.server.commands.data;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Locale;
import java.util.function.Function;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.CommandStorage;

public class StorageDataAccessor implements DataAccessor {
    private static final SuggestionProvider<CommandSourceStack> SUGGEST_STORAGE = (commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggestResource(
        getGlobalTags(commandContext).keys(), suggestionsBuilder
    );
    public static final Function<String, DataCommands.DataProvider> PROVIDER = string -> new DataCommands.DataProvider() {
        /**
         * Creates an accessor based on the command context. This should only refer to arguments registered in {@link createArgument}.
         */
        @Override
        public DataAccessor access(CommandContext<CommandSourceStack> context) {
            return new StorageDataAccessor(StorageDataAccessor.getGlobalTags(context), ResourceLocationArgument.getId(context, string));
        }

        /**
         * Creates an argument used for accessing data related to this type of thing, including a literal to distinguish from other types.
         */
        @Override
        public ArgumentBuilder<CommandSourceStack, ?> wrap(
            ArgumentBuilder<CommandSourceStack, ?> builder, Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> action
        ) {
            return builder.then(
                Commands.literal("storage")
                    .then(
                        (ArgumentBuilder<CommandSourceStack, ?>)action.apply(
                            Commands.argument(string, ResourceLocationArgument.id()).suggests(StorageDataAccessor.SUGGEST_STORAGE)
                        )
                    )
            );
        }
    };
    private final CommandStorage storage;
    private final ResourceLocation id;

    private static CommandStorage getGlobalTags(CommandContext<CommandSourceStack> commandContext) {
        return commandContext.getSource().getServer().getCommandStorage();
    }

    private StorageDataAccessor(CommandStorage commandStorage, ResourceLocation resourceLocation) {
        this.storage = commandStorage;
        this.id = resourceLocation;
    }

    @Override
    public void setData(CompoundTag other) {
        this.storage.set(this.id, other);
    }

    @Override
    public CompoundTag getData() {
        return this.storage.get(this.id);
    }

    @Override
    public Component getModifiedSuccess() {
        return new TranslatableComponent("commands.data.storage.modified", this.id);
    }

    /**
     * Gets the message used as a result of querying the given NBT (both for /data get and /data get path)
     */
    @Override
    public Component getPrintSuccess(Tag nbt) {
        return new TranslatableComponent("commands.data.storage.query", this.id, nbt.getPrettyDisplay());
    }

    /**
     * Gets the message used as a result of querying the given path with a scale.
     */
    @Override
    public Component getPrintSuccess(NbtPathArgument.NbtPath path, double scale, int value) {
        return new TranslatableComponent("commands.data.storage.get", path, this.id, String.format(Locale.ROOT, "%.2f", scale), value);
    }
}

