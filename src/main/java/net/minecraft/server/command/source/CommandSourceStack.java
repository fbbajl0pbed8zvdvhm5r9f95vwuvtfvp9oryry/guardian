package net.minecraft.server.command.source;

import com.google.common.collect.Lists;
import com.mojang.brigadier.ResultConsumer;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import java.util.function.BinaryOperator;
import javax.annotation.Nullable;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.command.argument.AnchorArgument;
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class CommandSourceStack implements SuggestionProvider {
    public static final SimpleCommandExceptionType NOT_PLAYER_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("permissions.requires.player"));
    public static final SimpleCommandExceptionType NOT_ENTITY_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("permissions.requires.entity"));
    private final CommandSource source;
    private final Vec3d pos;
    private final ServerWorld world;
    private final Integer permissions;
    private final String name;
    private final Text displayName;
    private final MinecraftServer server;
    private final boolean silent;
    @Nullable
    private final Entity entity;
    private final ResultConsumer<CommandSourceStack> callback;
    private final AnchorArgument.Anchor anchor;
    private final Vec2f rotation;

    public CommandSourceStack(
        CommandSource commandSource,
        Vec3d vec3d,
        Vec2f vec2f,
        ServerWorld serverWorld,
        Integer integer,
        String string,
        Text text,
        MinecraftServer minecraftServer,
        @Nullable Entity entity
    ) {
        this(
            commandSource,
            vec3d,
            vec2f,
            serverWorld,
            integer,
            string,
            text,
            minecraftServer,
            entity,
            false,
            (commandContext, bl, i) -> {},
            AnchorArgument.Anchor.FEET
        );
    }

    protected CommandSourceStack(
        CommandSource commandSource,
        Vec3d vec3d,
        Vec2f vec2f,
        ServerWorld serverWorld,
        Integer integer,
        String string,
        Text text,
        MinecraftServer minecraftServer,
        @Nullable Entity entity,
        boolean bl,
        ResultConsumer<CommandSourceStack> resultConsumer,
        AnchorArgument.Anchor anchor
    ) {
        this.source = commandSource;
        this.pos = vec3d;
        this.world = serverWorld;
        this.silent = bl;
        this.entity = entity;
        this.permissions = integer;
        this.name = string;
        this.displayName = text;
        this.server = minecraftServer;
        this.callback = resultConsumer;
        this.anchor = anchor;
        this.rotation = vec2f;
    }

    public CommandSourceStack withEntity(Entity entity) {
        return this.entity == entity
            ? this
            : new CommandSourceStack(
                this.source,
                this.pos,
                this.rotation,
                this.world,
                this.permissions,
                entity.getName().getString(),
                entity.getDisplayName(),
                this.server,
                entity,
                this.silent,
                this.callback,
                this.anchor
            );
    }

    public CommandSourceStack withPos(Vec3d vec3d) {
        return this.pos.equals(vec3d)
            ? this
            : new CommandSourceStack(
                this.source,
                vec3d,
                this.rotation,
                this.world,
                this.permissions,
                this.name,
                this.displayName,
                this.server,
                this.entity,
                this.silent,
                this.callback,
                this.anchor
            );
    }

    public CommandSourceStack withRotation(Vec2f vec2f) {
        return this.rotation.equals(vec2f)
            ? this
            : new CommandSourceStack(
                this.source,
                this.pos,
                vec2f,
                this.world,
                this.permissions,
                this.name,
                this.displayName,
                this.server,
                this.entity,
                this.silent,
                this.callback,
                this.anchor
            );
    }

    public CommandSourceStack withCallback(ResultConsumer<CommandSourceStack> resultConsumer) {
        return this.callback.equals(resultConsumer)
            ? this
            : new CommandSourceStack(
                this.source,
                this.pos,
                this.rotation,
                this.world,
                this.permissions,
                this.name,
                this.displayName,
                this.server,
                this.entity,
                this.silent,
                resultConsumer,
                this.anchor
            );
    }

    public CommandSourceStack withCallback(ResultConsumer<CommandSourceStack> resultConsumer, BinaryOperator<ResultConsumer<CommandSourceStack>> binaryOperator) {
        ResultConsumer<CommandSourceStack> resultConsumer2 = binaryOperator.apply(this.callback, resultConsumer);
        return this.withCallback(resultConsumer2);
    }

    public CommandSourceStack silent() {
        return this.silent
            ? this
            : new CommandSourceStack(
                this.source,
                this.pos,
                this.rotation,
                this.world,
                this.permissions,
                this.name,
                this.displayName,
                this.server,
                this.entity,
                true,
                this.callback,
                this.anchor
            );
    }

    public CommandSourceStack withPermissions(int i) {
        return i == this.permissions
            ? this
            : new CommandSourceStack(
                this.source,
                this.pos,
                this.rotation,
                this.world,
                i,
                this.name,
                this.displayName,
                this.server,
                this.entity,
                this.silent,
                this.callback,
                this.anchor
            );
    }

    public CommandSourceStack withMaxPermissions(int i) {
        return i <= this.permissions
            ? this
            : new CommandSourceStack(
                this.source,
                this.pos,
                this.rotation,
                this.world,
                i,
                this.name,
                this.displayName,
                this.server,
                this.entity,
                this.silent,
                this.callback,
                this.anchor
            );
    }

    public CommandSourceStack withAnchor(AnchorArgument.Anchor anchor) {
        return anchor == this.anchor
            ? this
            : new CommandSourceStack(
                this.source,
                this.pos,
                this.rotation,
                this.world,
                this.permissions,
                this.name,
                this.displayName,
                this.server,
                this.entity,
                this.silent,
                this.callback,
                anchor
            );
    }

    public CommandSourceStack withWorld(ServerWorld serverWorld) {
        return serverWorld == this.world
            ? this
            : new CommandSourceStack(
                this.source,
                this.pos,
                this.rotation,
                serverWorld,
                this.permissions,
                this.name,
                this.displayName,
                this.server,
                this.entity,
                this.silent,
                this.callback,
                this.anchor
            );
    }

    public CommandSourceStack withFacing(Entity entity, AnchorArgument.Anchor anchor) throws CommandSyntaxException {
        return this.withFacing(anchor.apply(entity));
    }

    public CommandSourceStack withFacing(Vec3d vec3d) throws CommandSyntaxException {
        Vec3d vec3d2 = this.anchor.apply(this);
        double d = vec3d.x - vec3d2.x;
        double e = vec3d.y - vec3d2.y;
        double f = vec3d.z - vec3d2.z;
        double g = MathHelper.sqrt(d * d + f * f);
        float h = MathHelper.wrapDegrees((float)(-(MathHelper.fastAtan2(e, g) * 180.0F / (float)Math.PI)));
        float i = MathHelper.wrapDegrees((float)(MathHelper.fastAtan2(f, d) * 180.0F / (float)Math.PI) - 90.0F);
        return this.withRotation(new Vec2f(h, i));
    }

    public Text getDisplayName() {
        return this.displayName;
    }

    public String getName() {
        return this.name;
    }

    public boolean hasPermissions(int i) {
        return this.permissions >= i;
    }

    public Vec3d getPos() {
        return this.pos;
    }

    public ServerWorld getWorld() {
        return this.world;
    }

    @Nullable
    public Entity getEntity() {
        return this.entity;
    }

    public Entity getEntityOrThrow() throws CommandSyntaxException {
        if (this.entity == null) {
            throw NOT_ENTITY_EXCEPTION.create();
        } else {
            return this.entity;
        }
    }

    public ServerPlayerEntity getPlayerOrThrow() throws CommandSyntaxException {
        if (!(this.entity instanceof ServerPlayerEntity)) {
            throw NOT_PLAYER_EXCEPTION.create();
        } else {
            return (ServerPlayerEntity)this.entity;
        }
    }

    public Vec2f getRotation() {
        return this.rotation;
    }

    public MinecraftServer getServer() {
        return this.server;
    }

    public AnchorArgument.Anchor getAnchor() {
        return this.anchor;
    }

    public void sendSuccess(Text text, boolean bl) {
        if (this.source.sendCommandSuccess() && !this.silent) {
            this.source.sendMessage(text);
        }

        if (bl && this.source.sendCommandSuccessToOps() && !this.silent) {
            this.broadcastToOps(text);
        }
    }

    private void broadcastToOps(Text text) {
        Text text2 = new TranslatableText("chat.type.admin", this.getDisplayName(), text);
        text2.getStyle().setColor(Formatting.GRAY);
        text2.getStyle().setItalic(true);
        if (this.server.getGameRules().getBoolean("sendCommandFeedback")) {
            for (ServerPlayerEntity serverPlayerEntity : this.server.getPlayerManager().getAll()) {
                if (serverPlayerEntity != this.source && this.server.getPlayerManager().isOp(serverPlayerEntity.getGameProfile())) {
                    serverPlayerEntity.sendMessage(text2);
                }
            }
        }

        if (this.source != this.server && this.server.getGameRules().getBoolean("logAdminCommands")) {
            this.server.sendMessage(text2);
        }
    }

    public void sendFailure(Text text) {
        if (this.source.sendCommandFailure() && !this.silent) {
            Text text2 = new LiteralText("").append(text);
            text2.getStyle().setColor(Formatting.RED);
            this.source.sendMessage(text2);
        }
    }

    public void onCommandComplete(CommandContext<CommandSourceStack> commandContext, boolean bl, int i) {
        if (this.callback != null) {
            this.callback.onCommandComplete(commandContext, bl, i);
        }
    }

    @Override
    public Collection<String> getPlayerNames() {
        return Lists.newArrayList(this.server.getPlayerNames());
    }

    @Override
    public Collection<String> getTeams() {
        return this.server.getScoreboard().getTeamNames();
    }

    @Override
    public Collection<Identifier> getAvailableSounds() {
        return SoundEvent.REGISTRY.entrySet();
    }

    @Override
    public Collection<Identifier> getAvailableRecipes() {
        return this.server.getCraftingManager().getLocations();
    }

    @Override
    public CompletableFuture<Suggestions> suggest(CommandContext<SuggestionProvider> commandContext, SuggestionsBuilder suggestionsBuilder) {
        return null;
    }

    @Override
    public Collection<SuggestionProvider.Coordinate> getCoordinates(boolean bl) {
        return Collections.singleton(SuggestionProvider.Coordinate.DEFAULT_GLOBAL);
    }
}

