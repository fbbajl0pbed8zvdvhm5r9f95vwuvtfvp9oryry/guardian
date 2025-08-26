package net.minecraft.server.dedicated.management;

import com.mojang.serialization.Codec;
import net.minecraft.server.dedicated.management.dispatch.GameRuleRpcDispatcher;
import net.minecraft.server.dedicated.management.dispatch.IpBansRpcDispatcher;
import net.minecraft.server.dedicated.management.dispatch.OperatorsRpcDispatcher;
import net.minecraft.server.dedicated.management.dispatch.PlayerBansRpcDispatcher;
import net.minecraft.server.dedicated.management.dispatch.ServerRpcDispatcher;
import net.minecraft.server.dedicated.management.schema.RpcSchema;

public class OutgoingRpcMethods {
    private static final String NOTIFICATION_NAMESPACE = "notification";
    public static final OutgoingRpcMethod.Simple SERVER_STARTED = OutgoingRpcMethod.createSimpleBuilder()
        .description("Server started")
        .buildAndRegister("notification", "server/started");
    public static final OutgoingRpcMethod.Simple SERVER_STOPPING = OutgoingRpcMethod.createSimpleBuilder()
        .description("Server shutting down")
        .buildAndRegister("notification", "server/stopping");
    public static final OutgoingRpcMethod.Simple SERVER_SAVING = OutgoingRpcMethod.createSimpleBuilder()
        .description("Server save started")
        .buildAndRegister("notification", "server/saving");
    public static final OutgoingRpcMethod.Simple SERVER_SAVED = OutgoingRpcMethod.createSimpleBuilder()
        .description("Server save completed")
        .buildAndRegister("notification", "server/saved");
    public static final OutgoingRpcMethod.Notification<RpcPlayer> PLAYER_JOINED = OutgoingRpcMethod.createNotificationBuilder(RpcPlayer.CODEC.codec())
        .requestParameter(new RpcRequestParameter("player", RpcSchema.PLAYER.ref()))
        .description("Player joined")
        .buildAndRegister("notification", "players/joined");
    public static final OutgoingRpcMethod.Notification<RpcPlayer> PLAYER_LEFT = OutgoingRpcMethod.createNotificationBuilder(RpcPlayer.CODEC.codec())
        .requestParameter(new RpcRequestParameter("player", RpcSchema.PLAYER.ref()))
        .description("Player left")
        .buildAndRegister("notification", "players/left");
    public static final OutgoingRpcMethod.Notification<OperatorsRpcDispatcher.RpcEntry> OPERATOR_ADDED = OutgoingRpcMethod.createNotificationBuilder(
            OperatorsRpcDispatcher.RpcEntry.CODEC.codec()
        )
        .requestParameter(new RpcRequestParameter("player", RpcSchema.OPERATOR.ref()))
        .description("Player was oped")
        .buildAndRegister("notification", "operators/added");
    public static final OutgoingRpcMethod.Notification<OperatorsRpcDispatcher.RpcEntry> OPERATOR_REMOVED = OutgoingRpcMethod.createNotificationBuilder(
            OperatorsRpcDispatcher.RpcEntry.CODEC.codec()
        )
        .requestParameter(new RpcRequestParameter("player", RpcSchema.OPERATOR.ref()))
        .description("Player was deoped")
        .buildAndRegister("notification", "operators/removed");
    public static final OutgoingRpcMethod.Notification<RpcPlayer> ALLOWLIST_ADDED = OutgoingRpcMethod.createNotificationBuilder(RpcPlayer.CODEC.codec())
        .requestParameter(new RpcRequestParameter("player", RpcSchema.PLAYER.ref()))
        .description("Player was added to allowlist")
        .buildAndRegister("notification", "allowlist/added");
    public static final OutgoingRpcMethod.Notification<RpcPlayer> ALLOWLIST_REMOVED = OutgoingRpcMethod.createNotificationBuilder(RpcPlayer.CODEC.codec())
        .requestParameter(new RpcRequestParameter("player", RpcSchema.PLAYER.ref()))
        .description("Player was removed from allowlist")
        .buildAndRegister("notification", "allowlist/removed");
    public static final OutgoingRpcMethod.Notification<IpBansRpcDispatcher.IpBanData> IP_BAN_ADDED = OutgoingRpcMethod.createNotificationBuilder(
            IpBansRpcDispatcher.IpBanData.CODEC.codec()
        )
        .requestParameter(new RpcRequestParameter("player", RpcSchema.IP_BAN.ref()))
        .description("Ip was added to ip ban list")
        .buildAndRegister("notification", "ip_bans/added");
    public static final OutgoingRpcMethod.Notification<String> IP_BAN_REMOVED = OutgoingRpcMethod.createNotificationBuilder(Codec.STRING)
        .requestParameter(new RpcRequestParameter("player", RpcSchema.STRING))
        .description("Ip was removed from ip ban list")
        .buildAndRegister("notification", "ip_bans/removed");
    public static final OutgoingRpcMethod.Notification<PlayerBansRpcDispatcher.RpcEntry> BAN_ADDED = OutgoingRpcMethod.createNotificationBuilder(
            PlayerBansRpcDispatcher.RpcEntry.CODEC.codec()
        )
        .requestParameter(new RpcRequestParameter("player", RpcSchema.USER_BAN.ref()))
        .description("Player was added to ban list")
        .buildAndRegister("notification", "bans/added");
    public static final OutgoingRpcMethod.Notification<RpcPlayer> BAN_REMOVED = OutgoingRpcMethod.createNotificationBuilder(RpcPlayer.CODEC.codec())
        .requestParameter(new RpcRequestParameter("player", RpcSchema.PLAYER.ref()))
        .description("Player was removed from ban list")
        .buildAndRegister("notification", "bans/removed");
    public static final OutgoingRpcMethod.Notification<GameRuleRpcDispatcher.TypedRule> GAMERULE_UPDATED = OutgoingRpcMethod.createNotificationBuilder(
            GameRuleRpcDispatcher.TypedRule.CODEC.codec()
        )
        .requestParameter(new RpcRequestParameter("gamerule", RpcSchema.TYPED_GAME_RULE.ref()))
        .description("Gamerule was changed")
        .buildAndRegister("notification", "gamerules/updated");
    public static final OutgoingRpcMethod.Notification<ServerRpcDispatcher.RpcStatus> SERVER_STATUS_HEARTBEAT = OutgoingRpcMethod.createNotificationBuilder(
            ServerRpcDispatcher.RpcStatus.CODEC
        )
        .requestParameter(new RpcRequestParameter("status", RpcSchema.SERVER_STATE.ref()))
        .description("Server status heartbeat")
        .buildAndRegister("notification", "server/status");
}

