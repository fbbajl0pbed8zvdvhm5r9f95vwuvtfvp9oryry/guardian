package net.minecraft.server.command;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.advancement.criterion.NbtPredicate;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.NbtPathArgument;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class EntityDataAccess implements DataAccess {
    private static final SimpleCommandExceptionType INVALID_ENTITY_DATA_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.data.entity.invalid")
    );
    public static final Function<String, DataCommand.DataSource> SOURCE = string -> new DataCommand.DataSource() {
        @Override
        public DataAccess get(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException {
            return new EntityDataAccess(EntityArgument.getEntity(commandContext, string));
        }

        @Override
        public ArgumentBuilder<CommandSourceStack, ?> wrap(
            ArgumentBuilder<CommandSourceStack, ?> argumentBuilder,
            Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> function
        ) {
            return argumentBuilder.then(
                CommandManager.literal("entity")
                    .then((ArgumentBuilder<CommandSourceStack, ?>)function.apply(CommandManager.argument(string, EntityArgument.entity())))
            );
        }
    };
    private final Entity entity;

    public EntityDataAccess(Entity entity) {
        this.entity = entity;
    }

    @Override
    public void setData(NbtCompound nbtCompound) throws CommandSyntaxException {
        if (this.entity instanceof PlayerEntity) {
            throw INVALID_ENTITY_DATA_EXCEPTION.create();
        }

        UUID uUID = this.entity.getUuid();
        this.entity.readNbt(nbtCompound);
        this.entity.setUuid(uUID);
    }

    @Override
    public NbtCompound getData() {
        return NbtPredicate.getNbtForComparison(this.entity);
    }

    @Override
    public Text getSuccessForModified() {
        return new TranslatableText("commands.data.entity.modified", this.entity.getDisplayName());
    }

    @Override
    public Text getSuccessForPrint(NbtElement nbtElement) {
        return new TranslatableText("commands.data.entity.query", this.entity.getDisplayName(), nbtElement.getDisplayText());
    }

    @Override
    public Text getSuccessForPrint(NbtPathArgument.NbtPath nbtPath, double d, int i) {
        return new TranslatableText("commands.data.entity.get", nbtPath, this.entity.getDisplayName(), String.format(Locale.ROOT, "%.2f", d), i);
    }
}

