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
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.CommandStorage;

public class StorageDataAccessor implements DataAccessor {
    private static final SuggestionProvider<CommandSourceStack> SUGGEST_STORAGE = (commandContext, suggestionsBuilder) -> {
        return SharedSuggestionProvider.suggestResource(getGlobalTags(commandContext).keys(), suggestionsBuilder);
    };
    public static final Function<String, DataCommands.DataProvider> PROVIDER = (string) -> {
        return new DataCommands.DataProvider() {
            public DataAccessor access(CommandContext<CommandSourceStack> commandContext) {
                return new StorageDataAccessor(StorageDataAccessor.getGlobalTags(commandContext), ResourceLocationArgument.getId(commandContext, string));
            }

            public ArgumentBuilder<CommandSourceStack, ?> wrap(ArgumentBuilder<CommandSourceStack, ?> argumentBuilder, Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> function) {
                return argumentBuilder.then(Commands.literal("storage").then((ArgumentBuilder)function.apply(Commands.argument(string, ResourceLocationArgument.id()).suggests(StorageDataAccessor.SUGGEST_STORAGE))));
            }
        };
    };
    private final CommandStorage storage;
    private final ResourceLocation id;

    private static CommandStorage getGlobalTags(CommandContext<CommandSourceStack> commandContext) {
        return ((CommandSourceStack)commandContext.getSource()).getServer().getCommandStorage();
    }

    private StorageDataAccessor(CommandStorage commandStorage, ResourceLocation resourceLocation) {
        this.storage = commandStorage;
        this.id = resourceLocation;
    }

    public void setData(CompoundTag compoundTag) {
        this.storage.set(this.id, compoundTag);
    }

    public CompoundTag getData() {
        return this.storage.get(this.id);
    }

    public Component getModifiedSuccess() {
        return new TranslatableComponent("commands.data.storage.modified", new Object[]{this.id});
    }

    public Component getPrintSuccess(Tag tag) {
        return new TranslatableComponent("commands.data.storage.query", new Object[]{this.id, NbtUtils.toPrettyComponent(tag)});
    }

    public Component getPrintSuccess(NbtPathArgument.NbtPath nbtPath, double d, int i) {
        return new TranslatableComponent("commands.data.storage.get", new Object[]{nbtPath, this.id, String.format(Locale.ROOT, "%.2f", d), i});
    }
}

