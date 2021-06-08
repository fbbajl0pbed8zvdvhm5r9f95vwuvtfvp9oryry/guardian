package net.minecraft.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.ResultConsumer;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BinaryOperator;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class CommandSourceStack implements SharedSuggestionProvider {
    public static final SimpleCommandExceptionType ERROR_NOT_PLAYER = new SimpleCommandExceptionType(new TranslatableComponent("permissions.requires.player"));
    public static final SimpleCommandExceptionType ERROR_NOT_ENTITY = new SimpleCommandExceptionType(new TranslatableComponent("permissions.requires.entity"));
    private final CommandSource source;
    private final Vec3 worldPosition;
    private final ServerLevel level;
    private final int permissionLevel;
    private final String textName;
    private final Component displayName;
    private final MinecraftServer server;
    private final boolean silent;
    @Nullable
    private final Entity entity;
    private final ResultConsumer<CommandSourceStack> consumer;
    private final EntityAnchorArgument.Anchor anchor;
    private final Vec2 rotation;

    public CommandSourceStack(
        CommandSource commandSource,
        Vec3 vec3,
        Vec2 vec2,
        ServerLevel serverLevel,
        int i,
        String string,
        Component component,
        MinecraftServer minecraftServer,
        @Nullable Entity entity
    ) {
        this(
            commandSource,
            vec3,
            vec2,
            serverLevel,
            i,
            string,
            component,
            minecraftServer,
            entity,
            false,
            (commandContext, bl, ix) -> {},
            EntityAnchorArgument.Anchor.FEET
        );
    }

    protected CommandSourceStack(
        CommandSource commandSource,
        Vec3 vec3,
        Vec2 vec2,
        ServerLevel serverLevel,
        int i,
        String string,
        Component component,
        MinecraftServer minecraftServer,
        @Nullable Entity entity,
        boolean bl,
        ResultConsumer<CommandSourceStack> resultConsumer,
        EntityAnchorArgument.Anchor anchor
    ) {
        this.source = commandSource;
        this.worldPosition = vec3;
        this.level = serverLevel;
        this.silent = bl;
        this.entity = entity;
        this.permissionLevel = i;
        this.textName = string;
        this.displayName = component;
        this.server = minecraftServer;
        this.consumer = resultConsumer;
        this.anchor = anchor;
        this.rotation = vec2;
    }

    public CommandSourceStack withSource(CommandSource commandSource) {
        return this.source == commandSource
            ? this
            : new CommandSourceStack(
                commandSource,
                this.worldPosition,
                this.rotation,
                this.level,
                this.permissionLevel,
                this.textName,
                this.displayName,
                this.server,
                this.entity,
                this.silent,
                this.consumer,
                this.anchor
            );
    }

    public CommandSourceStack withEntity(Entity entity) {
        return this.entity == entity
            ? this
            : new CommandSourceStack(
                this.source,
                this.worldPosition,
                this.rotation,
                this.level,
                this.permissionLevel,
                entity.getName().getString(),
                entity.getDisplayName(),
                this.server,
                entity,
                this.silent,
                this.consumer,
                this.anchor
            );
    }

    public CommandSourceStack withPosition(Vec3 pos) {
        return this.worldPosition.equals(pos)
            ? this
            : new CommandSourceStack(
                this.source,
                pos,
                this.rotation,
                this.level,
                this.permissionLevel,
                this.textName,
                this.displayName,
                this.server,
                this.entity,
                this.silent,
                this.consumer,
                this.anchor
            );
    }

    public CommandSourceStack withRotation(Vec2 pitchYaw) {
        return this.rotation.equals(pitchYaw)
            ? this
            : new CommandSourceStack(
                this.source,
                this.worldPosition,
                pitchYaw,
                this.level,
                this.permissionLevel,
                this.textName,
                this.displayName,
                this.server,
                this.entity,
                this.silent,
                this.consumer,
                this.anchor
            );
    }

    public CommandSourceStack withCallback(ResultConsumer<CommandSourceStack> resultConsumer) {
        return this.consumer.equals(resultConsumer)
            ? this
            : new CommandSourceStack(
                this.source,
                this.worldPosition,
                this.rotation,
                this.level,
                this.permissionLevel,
                this.textName,
                this.displayName,
                this.server,
                this.entity,
                this.silent,
                resultConsumer,
                this.anchor
            );
    }

    public CommandSourceStack withCallback(
        ResultConsumer<CommandSourceStack> resultConsumer, BinaryOperator<ResultConsumer<CommandSourceStack>> resultConsumerSelector
    ) {
        ResultConsumer<CommandSourceStack> resultConsumer2 = resultConsumerSelector.apply(this.consumer, resultConsumer);
        return this.withCallback(resultConsumer2);
    }

    public CommandSourceStack withSuppressedOutput() {
        return !this.silent && !this.source.alwaysAccepts()
            ? new CommandSourceStack(
                this.source,
                this.worldPosition,
                this.rotation,
                this.level,
                this.permissionLevel,
                this.textName,
                this.displayName,
                this.server,
                this.entity,
                true,
                this.consumer,
                this.anchor
            )
            : this;
    }

    public CommandSourceStack withPermission(int level) {
        return level == this.permissionLevel
            ? this
            : new CommandSourceStack(
                this.source,
                this.worldPosition,
                this.rotation,
                this.level,
                level,
                this.textName,
                this.displayName,
                this.server,
                this.entity,
                this.silent,
                this.consumer,
                this.anchor
            );
    }

    public CommandSourceStack withMaximumPermission(int level) {
        return level <= this.permissionLevel
            ? this
            : new CommandSourceStack(
                this.source,
                this.worldPosition,
                this.rotation,
                this.level,
                level,
                this.textName,
                this.displayName,
                this.server,
                this.entity,
                this.silent,
                this.consumer,
                this.anchor
            );
    }

    public CommandSourceStack withAnchor(EntityAnchorArgument.Anchor entityAnchorType) {
        return entityAnchorType == this.anchor
            ? this
            : new CommandSourceStack(
                this.source,
                this.worldPosition,
                this.rotation,
                this.level,
                this.permissionLevel,
                this.textName,
                this.displayName,
                this.server,
                this.entity,
                this.silent,
                this.consumer,
                entityAnchorType
            );
    }

    public CommandSourceStack withLevel(ServerLevel level) {
        if (level == this.level) {
            return this;
        }

        double d = DimensionType.getTeleportationScale(this.level.dimensionType(), level.dimensionType());
        Vec3 vec3 = new Vec3(this.worldPosition.x * d, this.worldPosition.y, this.worldPosition.z * d);
        return new CommandSourceStack(
            this.source,
            vec3,
            this.rotation,
            level,
            this.permissionLevel,
            this.textName,
            this.displayName,
            this.server,
            this.entity,
            this.silent,
            this.consumer,
            this.anchor
        );
    }

    public CommandSourceStack facing(Entity entity, EntityAnchorArgument.Anchor anchorType) {
        return this.facing(anchorType.apply(entity));
    }

    public CommandSourceStack facing(Vec3 lookPos) {
        Vec3 vec3 = this.anchor.apply(this);
        double d = lookPos.x - vec3.x;
        double e = lookPos.y - vec3.y;
        double f = lookPos.z - vec3.z;
        double g = Math.sqrt(d * d + f * f);
        float h = Mth.wrapDegrees((float)(-(Mth.atan2(e, g) * 180.0F / (float)Math.PI)));
        float i = Mth.wrapDegrees((float)(Mth.atan2(f, d) * 180.0F / (float)Math.PI) - 90.0F);
        return this.withRotation(new Vec2(h, i));
    }

    public Component getDisplayName() {
        return this.displayName;
    }

    public String getTextName() {
        return this.textName;
    }

    @Override
    public boolean hasPermission(int level) {
        return this.permissionLevel >= level;
    }

    public Vec3 getPosition() {
        return this.worldPosition;
    }

    public ServerLevel getLevel() {
        return this.level;
    }

    @Nullable
    public Entity getEntity() {
        return this.entity;
    }

    public Entity getEntityOrException() throws CommandSyntaxException {
        if (this.entity == null) {
            throw ERROR_NOT_ENTITY.create();
        } else {
            return this.entity;
        }
    }

    public ServerPlayer getPlayerOrException() throws CommandSyntaxException {
        if (!(this.entity instanceof ServerPlayer)) {
            throw ERROR_NOT_PLAYER.create();
        } else {
            return (ServerPlayer)this.entity;
        }
    }

    public Vec2 getRotation() {
        return this.rotation;
    }

    public MinecraftServer getServer() {
        return this.server;
    }

    public EntityAnchorArgument.Anchor getAnchor() {
        return this.anchor;
    }

    public void sendSuccess(Component message, boolean allowLogging) {
        if (this.source.acceptsSuccess() && !this.silent) {
            this.source.sendMessage(message, Util.NIL_UUID);
        }

        if (allowLogging && this.source.shouldInformAdmins() && !this.silent) {
            this.broadcastToAdmins(message);
        }
    }

    private void broadcastToAdmins(Component message) {
        Component component = new TranslatableComponent("chat.type.admin", this.getDisplayName(), message)
            .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC);
        if (this.server.getGameRules().getBoolean(GameRules.RULE_SENDCOMMANDFEEDBACK)) {
            for (ServerPlayer serverPlayer : this.server.getPlayerList().getPlayers()) {
                if (serverPlayer != this.source && this.server.getPlayerList().isOp(serverPlayer.getGameProfile())) {
                    serverPlayer.sendMessage(component, Util.NIL_UUID);
                }
            }
        }

        if (this.source != this.server && this.server.getGameRules().getBoolean(GameRules.RULE_LOGADMINCOMMANDS)) {
            this.server.sendMessage(component, Util.NIL_UUID);
        }
    }

    public void sendFailure(Component message) {
        if (this.source.acceptsFailure() && !this.silent) {
            this.source.sendMessage(new TextComponent("").append(message).withStyle(ChatFormatting.RED), Util.NIL_UUID);
        }
    }

    public void onCommandComplete(CommandContext<CommandSourceStack> context, boolean success, int result) {
        if (this.consumer != null) {
            this.consumer.onCommandComplete(context, success, result);
        }
    }

    @Override
    public Collection<String> getOnlinePlayerNames() {
        return Lists.newArrayList(this.server.getPlayerNames());
    }

    @Override
    public Collection<String> getAllTeams() {
        return this.server.getScoreboard().getTeamNames();
    }

    @Override
    public Collection<ResourceLocation> getAvailableSoundEvents() {
        return Registry.SOUND_EVENT.keySet();
    }

    @Override
    public Stream<ResourceLocation> getRecipeNames() {
        return this.server.getRecipeManager().getRecipeIds();
    }

    @Override
    public CompletableFuture<Suggestions> customSuggestion(CommandContext<SharedSuggestionProvider> context, SuggestionsBuilder suggestionsBuilder) {
        return null;
    }

    @Override
    public Set<ResourceKey<Level>> levels() {
        return this.server.levelKeys();
    }

    @Override
    public RegistryAccess registryAccess() {
        return this.server.registryAccess();
    }
}

