package net.minecraft.server.players;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Dynamic;
import io.netty.buffer.Unpooled;
import java.io.File;
import java.net.SocketAddress;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundChangeDifficultyPacket;
import net.minecraft.network.protocol.game.ClientboundChatPacket;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderPacket;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheRadiusPacket;
import net.minecraft.network.protocol.game.ClientboundSetDefaultSpawnPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetExperiencePacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateTagsPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.DemoMode;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.BorderChangeListener;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.PlayerDataStorage;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class PlayerList {
    public static final File USERBANLIST_FILE = new File("banned-players.json");
    public static final File IPBANLIST_FILE = new File("banned-ips.json");
    public static final File OPLIST_FILE = new File("ops.json");
    public static final File WHITELIST_FILE = new File("whitelist.json");
    private static final Logger LOGGER = LogManager.getLogger();
    private static final SimpleDateFormat BAN_DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd 'at' HH:mm:ss z");
    private final MinecraftServer server;
    private final List<ServerPlayer> players = Lists.newArrayList();
    /**
     * A map containing the key-value pairs for UUIDs and their EntityPlayerMP objects.
     */
    private final Map<UUID, ServerPlayer> playersByUUID = Maps.newHashMap();
    private final UserBanList bans = new UserBanList(USERBANLIST_FILE);
    private final IpBanList ipBans = new IpBanList(IPBANLIST_FILE);
    private final ServerOpList ops = new ServerOpList(OPLIST_FILE);
    private final UserWhiteList whitelist = new UserWhiteList(WHITELIST_FILE);
    private final Map<UUID, ServerStatsCounter> stats = Maps.newHashMap();
    private final Map<UUID, PlayerAdvancements> advancements = Maps.newHashMap();
    private final PlayerDataStorage playerIo;
    private boolean doWhiteList;
    private final RegistryAccess.RegistryHolder registryHolder;
    protected final int maxPlayers;
    private int viewDistance;
    private GameType overrideGameMode;
    private boolean allowCheatsForAllPlayers;
    private int sendAllPlayerInfoIn;

    public PlayerList(MinecraftServer server, RegistryAccess.RegistryHolder registryHolder, PlayerDataStorage playerIo, int maxPlayers) {
        this.server = server;
        this.registryHolder = registryHolder;
        this.maxPlayers = maxPlayers;
        this.playerIo = playerIo;
    }

    public void placeNewPlayer(Connection netManager, ServerPlayer player) {
        GameProfile gameProfile = player.getGameProfile();
        GameProfileCache gameProfileCache = this.server.getProfileCache();
        GameProfile gameProfile2 = gameProfileCache.get(gameProfile.getId());
        String string = gameProfile2 == null ? gameProfile.getName() : gameProfile2.getName();
        gameProfileCache.add(gameProfile);
        CompoundTag compoundTag = this.load(player);
        ResourceKey<Level> resourceKey = compoundTag != null
            ? DimensionType.parseLegacy(new Dynamic<>(NbtOps.INSTANCE, compoundTag.get("Dimension"))).resultOrPartial(LOGGER::error).orElse(Level.OVERWORLD)
            : Level.OVERWORLD;
        ServerLevel serverLevel = this.server.getLevel(resourceKey);
        ServerLevel serverLevel2;
        if (serverLevel == null) {
            LOGGER.warn("Unknown respawn dimension {}, defaulting to overworld", resourceKey);
            serverLevel2 = this.server.overworld();
        } else {
            serverLevel2 = serverLevel;
        }

        player.setLevel(serverLevel2);
        player.gameMode.setLevel((ServerLevel)player.level);
        String string2 = "local";
        if (netManager.getRemoteAddress() != null) {
            string2 = netManager.getRemoteAddress().toString();
        }

        LOGGER.info(
            "{}[{}] logged in with entity id {} at ({}, {}, {})",
            player.getName().getString(),
            string2,
            player.getId(),
            player.getX(),
            player.getY(),
            player.getZ()
        );
        LevelData levelData = serverLevel2.getLevelData();
        this.updatePlayerGameMode(player, null, serverLevel2);
        ServerGamePacketListenerImpl serverGamePacketListenerImpl = new ServerGamePacketListenerImpl(this.server, netManager, player);
        GameRules gameRules = serverLevel2.getGameRules();
        boolean bl = gameRules.getBoolean(GameRules.RULE_DO_IMMEDIATE_RESPAWN);
        boolean bl2 = gameRules.getBoolean(GameRules.RULE_REDUCEDDEBUGINFO);
        serverGamePacketListenerImpl.send(
            new ClientboundLoginPacket(
                player.getId(),
                player.gameMode.getGameModeForPlayer(),
                player.gameMode.getPreviousGameModeForPlayer(),
                BiomeManager.obfuscateSeed(serverLevel2.getSeed()),
                levelData.isHardcore(),
                this.server.levelKeys(),
                this.registryHolder,
                serverLevel2.dimensionType(),
                serverLevel2.dimension(),
                this.getMaxPlayers(),
                this.viewDistance,
                bl2,
                !bl,
                serverLevel2.isDebug(),
                serverLevel2.isFlat()
            )
        );
        serverGamePacketListenerImpl.send(
            new ClientboundCustomPayloadPacket(
                ClientboundCustomPayloadPacket.BRAND, new FriendlyByteBuf(Unpooled.buffer()).writeUtf(this.getServer().getServerModName())
            )
        );
        serverGamePacketListenerImpl.send(new ClientboundChangeDifficultyPacket(levelData.getDifficulty(), levelData.isDifficultyLocked()));
        serverGamePacketListenerImpl.send(new ClientboundPlayerAbilitiesPacket(player.abilities));
        serverGamePacketListenerImpl.send(new ClientboundSetCarriedItemPacket(player.inventory.selected));
        serverGamePacketListenerImpl.send(new ClientboundUpdateRecipesPacket(this.server.getRecipeManager().getRecipes()));
        serverGamePacketListenerImpl.send(new ClientboundUpdateTagsPacket(this.server.getTags()));
        this.sendPlayerPermissionLevel(player);
        player.getStats().markAllDirty();
        player.getRecipeBook().sendInitialRecipeBook(player);
        this.updateEntireScoreboard(serverLevel2.getScoreboard(), player);
        this.server.invalidateStatus();
        MutableComponent mutableComponent;
        if (player.getGameProfile().getName().equalsIgnoreCase(string)) {
            mutableComponent = new TranslatableComponent("multiplayer.player.joined", player.getDisplayName());
        } else {
            mutableComponent = new TranslatableComponent("multiplayer.player.joined.renamed", player.getDisplayName(), string);
        }

        this.broadcastMessage(mutableComponent.withStyle(ChatFormatting.YELLOW), ChatType.SYSTEM, Util.NIL_UUID);
        serverGamePacketListenerImpl.teleport(player.getX(), player.getY(), player.getZ(), player.yRot, player.xRot);
        this.players.add(player);
        this.playersByUUID.put(player.getUUID(), player);
        this.broadcastAll(new ClientboundPlayerInfoPacket(ClientboundPlayerInfoPacket.Action.ADD_PLAYER, player));

        for (int i = 0; i < this.players.size(); i++) {
            player.connection.send(new ClientboundPlayerInfoPacket(ClientboundPlayerInfoPacket.Action.ADD_PLAYER, this.players.get(i)));
        }

        serverLevel2.addNewPlayer(player);
        this.server.getCustomBossEvents().onPlayerConnect(player);
        this.sendLevelInfo(player, serverLevel2);
        if (!this.server.getResourcePack().isEmpty()) {
            player.sendTexturePack(this.server.getResourcePack(), this.server.getResourcePackHash());
        }

        for (MobEffectInstance mobEffectInstance : player.getActiveEffects()) {
            serverGamePacketListenerImpl.send(new ClientboundUpdateMobEffectPacket(player.getId(), mobEffectInstance));
        }

        if (compoundTag != null && compoundTag.contains("RootVehicle", 10)) {
            CompoundTag compoundTag2 = compoundTag.getCompound("RootVehicle");
            Entity entity = EntityType.loadEntityRecursive(
                compoundTag2.getCompound("Entity"), serverLevel2, entityx -> !serverLevel2.addWithUUID(entityx) ? null : entityx
            );
            if (entity != null) {
                UUID uUID;
                if (compoundTag2.hasUUID("Attach")) {
                    uUID = compoundTag2.getUUID("Attach");
                } else {
                    uUID = null;
                }

                if (entity.getUUID().equals(uUID)) {
                    player.startRiding(entity, true);
                } else {
                    for (Entity entity2 : entity.getIndirectPassengers()) {
                        if (entity2.getUUID().equals(uUID)) {
                            player.startRiding(entity2, true);
                            break;
                        }
                    }
                }

                if (!player.isPassenger()) {
                    LOGGER.warn("Couldn't reattach entity to player");
                    serverLevel2.despawn(entity);

                    for (Entity entity3 : entity.getIndirectPassengers()) {
                        serverLevel2.despawn(entity3);
                    }
                }
            }
        }

        player.initMenu();
    }

    protected void updateEntireScoreboard(ServerScoreboard scoreboard, ServerPlayer player) {
        Set<Objective> set = Sets.newHashSet();

        for (PlayerTeam playerTeam : scoreboard.getPlayerTeams()) {
            player.connection.send(new ClientboundSetPlayerTeamPacket(playerTeam, 0));
        }

        for (int i = 0; i < 19; i++) {
            Objective objective = scoreboard.getDisplayObjective(i);
            if (objective != null && !set.contains(objective)) {
                for (Packet<?> packet : scoreboard.getStartTrackingPackets(objective)) {
                    player.connection.send(packet);
                }

                set.add(objective);
            }
        }
    }

    public void setLevel(ServerLevel serverLevel) {
        serverLevel.getWorldBorder().addListener(new BorderChangeListener() {
            @Override
            public void onBorderSizeSet(WorldBorder border, double newSize) {
                PlayerList.this.broadcastAll(new ClientboundSetBorderPacket(border, ClientboundSetBorderPacket.Type.SET_SIZE));
            }

            @Override
            public void onBorderSizeLerping(WorldBorder border, double oldSize, double newSize, long time) {
                PlayerList.this.broadcastAll(new ClientboundSetBorderPacket(border, ClientboundSetBorderPacket.Type.LERP_SIZE));
            }

            @Override
            public void onBorderCenterSet(WorldBorder border, double x, double z) {
                PlayerList.this.broadcastAll(new ClientboundSetBorderPacket(border, ClientboundSetBorderPacket.Type.SET_CENTER));
            }

            @Override
            public void onBorderSetWarningTime(WorldBorder border, int newTime) {
                PlayerList.this.broadcastAll(new ClientboundSetBorderPacket(border, ClientboundSetBorderPacket.Type.SET_WARNING_TIME));
            }

            @Override
            public void onBorderSetWarningBlocks(WorldBorder border, int newDistance) {
                PlayerList.this.broadcastAll(new ClientboundSetBorderPacket(border, ClientboundSetBorderPacket.Type.SET_WARNING_BLOCKS));
            }

            @Override
            public void onBorderSetDamagePerBlock(WorldBorder border, double newAmount) {
            }

            @Override
            public void onBorderSetDamageSafeZOne(WorldBorder border, double newSize) {
            }
        });
    }

    /**
     * called during player login. reads the player information from disk.
     */
    @Nullable
    public CompoundTag load(ServerPlayer player) {
        CompoundTag compoundTag = this.server.getWorldData().getLoadedPlayerTag();
        CompoundTag compoundTag2;
        if (player.getName().getString().equals(this.server.getSingleplayerName()) && compoundTag != null) {
            compoundTag2 = compoundTag;
            player.load(compoundTag2);
            LOGGER.debug("loading single player");
        } else {
            compoundTag2 = this.playerIo.load(player);
        }

        return compoundTag2;
    }

    /**
     * also stores the NBTTags if this is an intergratedPlayerList
     */
    protected void save(ServerPlayer player) {
        this.playerIo.save(player);
        ServerStatsCounter serverStatsCounter = this.stats.get(player.getUUID());
        if (serverStatsCounter != null) {
            serverStatsCounter.save();
        }

        PlayerAdvancements playerAdvancements = this.advancements.get(player.getUUID());
        if (playerAdvancements != null) {
            playerAdvancements.save();
        }
    }

    /**
     * Called when a player disconnects from the game. Writes player data to disk and removes them from the world.
     */
    public void remove(ServerPlayer player) {
        ServerLevel serverLevel = player.getLevel();
        player.awardStat(Stats.LEAVE_GAME);
        this.save(player);
        if (player.isPassenger()) {
            Entity entity = player.getRootVehicle();
            if (entity.hasOnePlayerPassenger()) {
                LOGGER.debug("Removing player mount");
                player.stopRiding();
                serverLevel.despawn(entity);
                entity.removed = true;

                for (Entity entity2 : entity.getIndirectPassengers()) {
                    serverLevel.despawn(entity2);
                    entity2.removed = true;
                }

                serverLevel.getChunk(player.xChunk, player.zChunk).markUnsaved();
            }
        }

        player.unRide();
        serverLevel.removePlayerImmediately(player);
        player.getAdvancements().stopListening();
        this.players.remove(player);
        this.server.getCustomBossEvents().onPlayerDisconnect(player);
        UUID uUID = player.getUUID();
        ServerPlayer serverPlayer = this.playersByUUID.get(uUID);
        if (serverPlayer == player) {
            this.playersByUUID.remove(uUID);
            this.stats.remove(uUID);
            this.advancements.remove(uUID);
        }

        this.broadcastAll(new ClientboundPlayerInfoPacket(ClientboundPlayerInfoPacket.Action.REMOVE_PLAYER, player));
    }

    @Nullable
    public Component canPlayerLogin(SocketAddress address, GameProfile profile) {
        if (this.bans.isBanned(profile)) {
            UserBanListEntry userBanListEntry = this.bans.get(profile);
            MutableComponent mutableComponent = new TranslatableComponent("multiplayer.disconnect.banned.reason", userBanListEntry.getReason());
            if (userBanListEntry.getExpires() != null) {
                mutableComponent.append(
                    new TranslatableComponent("multiplayer.disconnect.banned.expiration", BAN_DATE_FORMAT.format(userBanListEntry.getExpires()))
                );
            }

            return mutableComponent;
        } else {
            if (!this.isWhiteListed(profile)) {
                return new TranslatableComponent("multiplayer.disconnect.not_whitelisted");
            }

            if (this.ipBans.isBanned(address)) {
                IpBanListEntry ipBanListEntry = this.ipBans.get(address);
                MutableComponent mutableComponent2 = new TranslatableComponent("multiplayer.disconnect.banned_ip.reason", ipBanListEntry.getReason());
                if (ipBanListEntry.getExpires() != null) {
                    mutableComponent2.append(
                        new TranslatableComponent("multiplayer.disconnect.banned_ip.expiration", BAN_DATE_FORMAT.format(ipBanListEntry.getExpires()))
                    );
                }

                return mutableComponent2;
            } else {
                return this.players.size() >= this.maxPlayers && !this.canBypassPlayerLimit(profile)
                    ? new TranslatableComponent("multiplayer.disconnect.server_full")
                    : null;
            }
        }
    }

    /**
     * also checks for multiple logins across servers
     */
    public ServerPlayer getPlayerForLogin(GameProfile profile) {
        UUID uUID = Player.createPlayerUUID(profile);
        List<ServerPlayer> list = Lists.newArrayList();

        for (int i = 0; i < this.players.size(); i++) {
            ServerPlayer serverPlayer = this.players.get(i);
            if (serverPlayer.getUUID().equals(uUID)) {
                list.add(serverPlayer);
            }
        }

        ServerPlayer serverPlayer2 = this.playersByUUID.get(profile.getId());
        if (serverPlayer2 != null && !list.contains(serverPlayer2)) {
            list.add(serverPlayer2);
        }

        for (ServerPlayer serverPlayer3 : list) {
            serverPlayer3.connection.disconnect(new TranslatableComponent("multiplayer.disconnect.duplicate_login"));
        }

        ServerLevel serverLevel = this.server.overworld();
        ServerPlayerGameMode serverPlayerGameMode;
        if (this.server.isDemo()) {
            serverPlayerGameMode = new DemoMode(serverLevel);
        } else {
            serverPlayerGameMode = new ServerPlayerGameMode(serverLevel);
        }

        return new ServerPlayer(this.server, serverLevel, profile, serverPlayerGameMode);
    }

    public ServerPlayer respawn(ServerPlayer serverPlayer, boolean bl) {
        this.players.remove(serverPlayer);
        serverPlayer.getLevel().removePlayerImmediately(serverPlayer);
        BlockPos blockPos = serverPlayer.getRespawnPosition();
        float f = serverPlayer.getRespawnAngle();
        boolean bl2 = serverPlayer.isRespawnForced();
        ServerLevel serverLevel = this.server.getLevel(serverPlayer.getRespawnDimension());
        Optional<Vec3> optional;
        if (serverLevel != null && blockPos != null) {
            optional = Player.findRespawnPositionAndUseSpawnBlock(serverLevel, blockPos, f, bl2, bl);
        } else {
            optional = Optional.empty();
        }

        ServerLevel serverLevel2 = serverLevel != null && optional.isPresent() ? serverLevel : this.server.overworld();
        ServerPlayerGameMode serverPlayerGameMode;
        if (this.server.isDemo()) {
            serverPlayerGameMode = new DemoMode(serverLevel2);
        } else {
            serverPlayerGameMode = new ServerPlayerGameMode(serverLevel2);
        }

        ServerPlayer serverPlayer2 = new ServerPlayer(this.server, serverLevel2, serverPlayer.getGameProfile(), serverPlayerGameMode);
        serverPlayer2.connection = serverPlayer.connection;
        serverPlayer2.restoreFrom(serverPlayer, bl);
        serverPlayer2.setId(serverPlayer.getId());
        serverPlayer2.setMainArm(serverPlayer.getMainArm());

        for (String string : serverPlayer.getTags()) {
            serverPlayer2.addTag(string);
        }

        this.updatePlayerGameMode(serverPlayer2, serverPlayer, serverLevel2);
        boolean bl3 = false;
        if (optional.isPresent()) {
            BlockState blockState = serverLevel2.getBlockState(blockPos);
            boolean bl4 = blockState.is(Blocks.RESPAWN_ANCHOR);
            Vec3 vec3 = optional.get();
            float h;
            if (!blockState.is(BlockTags.BEDS) && !bl4) {
                h = f;
            } else {
                Vec3 vec32 = Vec3.atBottomCenterOf(blockPos).subtract(vec3).normalize();
                h = (float)Mth.wrapDegrees(Mth.atan2(vec32.z, vec32.x) * 180.0F / (float)Math.PI - 90.0);
            }

            serverPlayer2.moveTo(vec3.x, vec3.y, vec3.z, h, 0.0F);
            serverPlayer2.setRespawnPosition(serverLevel2.dimension(), blockPos, f, bl2, false);
            bl3 = !bl && bl4;
        } else if (blockPos != null) {
            serverPlayer2.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.NO_RESPAWN_BLOCK_AVAILABLE, 0.0F));
        }

        while (!serverLevel2.noCollision(serverPlayer2) && serverPlayer2.getY() < 256.0) {
            serverPlayer2.setPos(serverPlayer2.getX(), serverPlayer2.getY() + 1.0, serverPlayer2.getZ());
        }

        LevelData levelData = serverPlayer2.level.getLevelData();
        serverPlayer2.connection
            .send(
                new ClientboundRespawnPacket(
                    serverPlayer2.level.dimensionType(),
                    serverPlayer2.level.dimension(),
                    BiomeManager.obfuscateSeed(serverPlayer2.getLevel().getSeed()),
                    serverPlayer2.gameMode.getGameModeForPlayer(),
                    serverPlayer2.gameMode.getPreviousGameModeForPlayer(),
                    serverPlayer2.getLevel().isDebug(),
                    serverPlayer2.getLevel().isFlat(),
                    bl
                )
            );
        serverPlayer2.connection.teleport(serverPlayer2.getX(), serverPlayer2.getY(), serverPlayer2.getZ(), serverPlayer2.yRot, serverPlayer2.xRot);
        serverPlayer2.connection.send(new ClientboundSetDefaultSpawnPositionPacket(serverLevel2.getSharedSpawnPos(), serverLevel2.getSharedSpawnAngle()));
        serverPlayer2.connection.send(new ClientboundChangeDifficultyPacket(levelData.getDifficulty(), levelData.isDifficultyLocked()));
        serverPlayer2.connection
            .send(new ClientboundSetExperiencePacket(serverPlayer2.experienceProgress, serverPlayer2.totalExperience, serverPlayer2.experienceLevel));
        this.sendLevelInfo(serverPlayer2, serverLevel2);
        this.sendPlayerPermissionLevel(serverPlayer2);
        serverLevel2.addRespawnedPlayer(serverPlayer2);
        this.players.add(serverPlayer2);
        this.playersByUUID.put(serverPlayer2.getUUID(), serverPlayer2);
        serverPlayer2.initMenu();
        serverPlayer2.setHealth(serverPlayer2.getHealth());
        if (bl3) {
            serverPlayer2.connection
                .send(
                    new ClientboundSoundPacket(
                        SoundEvents.RESPAWN_ANCHOR_DEPLETE, SoundSource.BLOCKS, blockPos.getX(), blockPos.getY(), blockPos.getZ(), 1.0F, 1.0F
                    )
                );
        }

        return serverPlayer2;
    }

    public void sendPlayerPermissionLevel(ServerPlayer player) {
        GameProfile gameProfile = player.getGameProfile();
        int i = this.server.getProfilePermissions(gameProfile);
        this.sendPlayerPermissionLevel(player, i);
    }

    /**
     * self explanitory
     */
    public void tick() {
        if (++this.sendAllPlayerInfoIn > 600) {
            this.broadcastAll(new ClientboundPlayerInfoPacket(ClientboundPlayerInfoPacket.Action.UPDATE_LATENCY, this.players));
            this.sendAllPlayerInfoIn = 0;
        }
    }

    public void broadcastAll(Packet<?> packet) {
        for (int i = 0; i < this.players.size(); i++) {
            this.players.get(i).connection.send(packet);
        }
    }

    public void broadcastAll(Packet<?> packet, ResourceKey<Level> resourceKey) {
        for (int i = 0; i < this.players.size(); i++) {
            ServerPlayer serverPlayer = this.players.get(i);
            if (serverPlayer.level.dimension() == resourceKey) {
                serverPlayer.connection.send(packet);
            }
        }
    }

    public void broadcastToTeam(Player player, Component message) {
        Team team = player.getTeam();
        if (team != null) {
            for (String string : team.getPlayers()) {
                ServerPlayer serverPlayer = this.getPlayerByName(string);
                if (serverPlayer != null && serverPlayer != player) {
                    serverPlayer.sendMessage(message, player.getUUID());
                }
            }
        }
    }

    public void broadcastToAllExceptTeam(Player player, Component message) {
        Team team = player.getTeam();
        if (team == null) {
            this.broadcastMessage(message, ChatType.SYSTEM, player.getUUID());
        } else {
            for (int i = 0; i < this.players.size(); i++) {
                ServerPlayer serverPlayer = this.players.get(i);
                if (serverPlayer.getTeam() != team) {
                    serverPlayer.sendMessage(message, player.getUUID());
                }
            }
        }
    }

    /**
     * Returns an array of the usernames of all the connected players.
     */
    public String[] getPlayerNamesArray() {
        String[] strings = new String[this.players.size()];

        for (int i = 0; i < this.players.size(); i++) {
            strings[i] = this.players.get(i).getGameProfile().getName();
        }

        return strings;
    }

    public UserBanList getBans() {
        return this.bans;
    }

    public IpBanList getIpBans() {
        return this.ipBans;
    }

    public void op(GameProfile profile) {
        this.ops.add(new ServerOpListEntry(profile, this.server.getOperatorUserPermissionLevel(), this.ops.canBypassPlayerLimit(profile)));
        ServerPlayer serverPlayer = this.getPlayer(profile.getId());
        if (serverPlayer != null) {
            this.sendPlayerPermissionLevel(serverPlayer);
        }
    }

    public void deop(GameProfile profile) {
        this.ops.remove(profile);
        ServerPlayer serverPlayer = this.getPlayer(profile.getId());
        if (serverPlayer != null) {
            this.sendPlayerPermissionLevel(serverPlayer);
        }
    }

    private void sendPlayerPermissionLevel(ServerPlayer player, int permLevel) {
        if (player.connection != null) {
            byte b;
            if (permLevel <= 0) {
                b = 24;
            } else if (permLevel >= 4) {
                b = 28;
            } else {
                b = (byte)(24 + permLevel);
            }

            player.connection.send(new ClientboundEntityEventPacket(player, b));
        }

        this.server.getCommands().sendCommands(player);
    }

    public boolean isWhiteListed(GameProfile profile) {
        return !this.doWhiteList || this.ops.contains(profile) || this.whitelist.contains(profile);
    }

    public boolean isOp(GameProfile profile) {
        return this.ops.contains(profile)
            || this.server.isSingleplayerOwner(profile) && this.server.getWorldData().getAllowCommands()
            || this.allowCheatsForAllPlayers;
    }

    @Nullable
    public ServerPlayer getPlayerByName(String username) {
        for (ServerPlayer serverPlayer : this.players) {
            if (serverPlayer.getGameProfile().getName().equalsIgnoreCase(username)) {
                return serverPlayer;
            }
        }

        return null;
    }

    /**
     * params: srcPlayer,x,y,z,r,dimension. The packet is not sent to the srcPlayer, but all other players within the search radius
     */
    public void broadcast(@Nullable Player except, double x, double y, double z, double radius, ResourceKey<Level> dimension, Packet<?> packet) {
        for (int i = 0; i < this.players.size(); i++) {
            ServerPlayer serverPlayer = this.players.get(i);
            if (serverPlayer != except && serverPlayer.level.dimension() == dimension) {
                double d = x - serverPlayer.getX();
                double e = y - serverPlayer.getY();
                double f = z - serverPlayer.getZ();
                if (d * d + e * e + f * f < radius * radius) {
                    serverPlayer.connection.send(packet);
                }
            }
        }
    }

    /**
     * Saves all of the players' current states.
     */
    public void saveAll() {
        for (int i = 0; i < this.players.size(); i++) {
            this.save(this.players.get(i));
        }
    }

    public UserWhiteList getWhiteList() {
        return this.whitelist;
    }

    public String[] getWhiteListNames() {
        return this.whitelist.getUserList();
    }

    public ServerOpList getOps() {
        return this.ops;
    }

    public String[] getOpNames() {
        return this.ops.getUserList();
    }

    public void reloadWhiteList() {
    }

    /**
     * Updates the time and weather for the given player to those of the given world
     */
    public void sendLevelInfo(ServerPlayer player, ServerLevel level) {
        WorldBorder worldBorder = this.server.overworld().getWorldBorder();
        player.connection.send(new ClientboundSetBorderPacket(worldBorder, ClientboundSetBorderPacket.Type.INITIALIZE));
        player.connection.send(new ClientboundSetTimePacket(level.getGameTime(), level.getDayTime(), level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)));
        player.connection.send(new ClientboundSetDefaultSpawnPositionPacket(level.getSharedSpawnPos(), level.getSharedSpawnAngle()));
        if (level.isRaining()) {
            player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.START_RAINING, 0.0F));
            player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, level.getRainLevel(1.0F)));
            player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, level.getThunderLevel(1.0F)));
        }
    }

    /**
     * sends the players inventory to himself
     */
    public void sendAllPlayerInfo(ServerPlayer player) {
        player.refreshContainer(player.inventoryMenu);
        player.resetSentInfo();
        player.connection.send(new ClientboundSetCarriedItemPacket(player.inventory.selected));
    }

    /**
     * Returns the number of players currently on the server.
     */
    public int getPlayerCount() {
        return this.players.size();
    }

    /**
     * Returns the maximum number of players allowed on the server.
     */
    public int getMaxPlayers() {
        return this.maxPlayers;
    }

    public boolean isUsingWhitelist() {
        return this.doWhiteList;
    }

    public void setUsingWhiteList(boolean whitelistEnabled) {
        this.doWhiteList = whitelistEnabled;
    }

    public List<ServerPlayer> getPlayersWithAddress(String address) {
        List<ServerPlayer> list = Lists.newArrayList();

        for (ServerPlayer serverPlayer : this.players) {
            if (serverPlayer.getIpAddress().equals(address)) {
                list.add(serverPlayer);
            }
        }

        return list;
    }

    /**
     * Gets the view distance, in chunks.
     */
    public int getViewDistance() {
        return this.viewDistance;
    }

    public MinecraftServer getServer() {
        return this.server;
    }

    /**
     * On integrated servers, returns the host's player data to be written to level.dat.
     */
    public CompoundTag getSingleplayerData() {
        return null;
    }

    @Environment(EnvType.CLIENT)
    public void setOverrideGameMode(GameType gameType) {
        this.overrideGameMode = gameType;
    }

    private void updatePlayerGameMode(ServerPlayer serverPlayer, @Nullable ServerPlayer serverPlayer2, ServerLevel serverLevel) {
        if (serverPlayer2 != null) {
            serverPlayer.gameMode.setGameModeForPlayer(serverPlayer2.gameMode.getGameModeForPlayer(), serverPlayer2.gameMode.getPreviousGameModeForPlayer());
        } else if (this.overrideGameMode != null) {
            serverPlayer.gameMode.setGameModeForPlayer(this.overrideGameMode, GameType.NOT_SET);
        }

        serverPlayer.gameMode.updateGameMode(serverLevel.getServer().getWorldData().getGameType());
    }

    /**
     * Kicks everyone with "Server closed" as reason.
     */
    public void removeAll() {
        for (int i = 0; i < this.players.size(); i++) {
            this.players.get(i).connection.disconnect(new TranslatableComponent("multiplayer.disconnect.server_shutdown"));
        }
    }

    /**
     * Sets whether all players are allowed to use commands (cheats) on the server.
     */
    @Environment(EnvType.CLIENT)
    public void setAllowCheatsForAllPlayers(boolean bl) {
        this.allowCheatsForAllPlayers = bl;
    }

    public void broadcastMessage(Component component, ChatType chatType, UUID uUID) {
        this.server.sendMessage(component, uUID);
        this.broadcastAll(new ClientboundChatPacket(component, chatType, uUID));
    }

    public ServerStatsCounter getPlayerStats(Player player) {
        UUID uUID = player.getUUID();
        ServerStatsCounter serverStatsCounter = uUID == null ? null : this.stats.get(uUID);
        if (serverStatsCounter == null) {
            File file = this.server.getWorldPath(LevelResource.PLAYER_STATS_DIR).toFile();
            File file2 = new File(file, uUID + ".json");
            if (!file2.exists()) {
                File file3 = new File(file, player.getName().getString() + ".json");
                if (file3.exists() && file3.isFile()) {
                    file3.renameTo(file2);
                }
            }

            serverStatsCounter = new ServerStatsCounter(this.server, file2);
            this.stats.put(uUID, serverStatsCounter);
        }

        return serverStatsCounter;
    }

    public PlayerAdvancements getPlayerAdvancements(ServerPlayer serverPlayer) {
        UUID uUID = serverPlayer.getUUID();
        PlayerAdvancements playerAdvancements = this.advancements.get(uUID);
        if (playerAdvancements == null) {
            File file = this.server.getWorldPath(LevelResource.PLAYER_ADVANCEMENTS_DIR).toFile();
            File file2 = new File(file, uUID + ".json");
            playerAdvancements = new PlayerAdvancements(this.server.getFixerUpper(), this, this.server.getAdvancements(), file2, serverPlayer);
            this.advancements.put(uUID, playerAdvancements);
        }

        playerAdvancements.setPlayer(serverPlayer);
        return playerAdvancements;
    }

    public void setViewDistance(int viewDistance) {
        this.viewDistance = viewDistance;
        this.broadcastAll(new ClientboundSetChunkCacheRadiusPacket(viewDistance));

        for (ServerLevel serverLevel : this.server.getAllLevels()) {
            if (serverLevel != null) {
                serverLevel.getChunkSource().setViewDistance(viewDistance);
            }
        }
    }

    public List<ServerPlayer> getPlayers() {
        return this.players;
    }

    /**
     * Get's the EntityPlayerMP object representing the player with the UUID.
     */
    @Nullable
    public ServerPlayer getPlayer(UUID playerUUID) {
        return this.playersByUUID.get(playerUUID);
    }

    public boolean canBypassPlayerLimit(GameProfile profile) {
        return false;
    }

    public void reloadResources() {
        for (PlayerAdvancements playerAdvancements : this.advancements.values()) {
            playerAdvancements.reload(this.server.getAdvancements());
        }

        this.broadcastAll(new ClientboundUpdateTagsPacket(this.server.getTags()));
        ClientboundUpdateRecipesPacket clientboundUpdateRecipesPacket = new ClientboundUpdateRecipesPacket(this.server.getRecipeManager().getRecipes());

        for (ServerPlayer serverPlayer : this.players) {
            serverPlayer.connection.send(clientboundUpdateRecipesPacket);
            serverPlayer.getRecipeBook().sendInitialRecipeBook(serverPlayer);
        }
    }

    public boolean isAllowCheatsForAllPlayers() {
        return this.allowCheatsForAllPlayers;
    }
}

