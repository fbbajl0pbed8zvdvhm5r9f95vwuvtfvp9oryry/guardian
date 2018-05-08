package net.minecraft.server;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.io.File;
import java.net.SocketAddress;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.PlayerAdvancements;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import net.minecraft.network.packet.s2c.play.DifficultyS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.network.packet.s2c.play.LoginS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerXpS2CPacket;
import net.minecraft.network.packet.s2c.play.RecipesS2CPacket;
import net.minecraft.network.packet.s2c.play.SelectSlotS2CPacket;
import net.minecraft.network.packet.s2c.play.SpawnPointS2CPacket;
import net.minecraft.network.packet.s2c.play.TagsS2CPacket;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldBorderS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeS2CPacket;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.network.handler.ServerPlayNetworkHandler;
import net.minecraft.server.scoreboard.ServerScoreboard;
import net.minecraft.server.stat.ServerPlayerStats;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stats;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.MessageType;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameMode;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldData;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.border.WorldBorderListener;
import net.minecraft.world.chunk.storage.AnvilChunkStorage;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.storage.PlayerDataStorage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class PlayerManager {
    public static final File PLAYER_BANS_FILE = new File("banned-players.json");
    public static final File IP_BANS_FILE = new File("banned-ips.json");
    public static final File OPS_FILE = new File("ops.json");
    public static final File WHITELIST_FILE = new File("whitelist.json");
    private static final Logger LOGGER = LogManager.getLogger();
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd 'at' HH:mm:ss z");
    private final MinecraftServer server;
    private final List<ServerPlayerEntity> players = Lists.newArrayList();
    private final Map<UUID, ServerPlayerEntity> playersByUuid = Maps.newHashMap();
    private final PlayerBans bans = new PlayerBans(PLAYER_BANS_FILE);
    private final IpBans ipBans = new IpBans(IP_BANS_FILE);
    private final Ops ops = new Ops(OPS_FILE);
    private final Whitelist whitelist = new Whitelist(WHITELIST_FILE);
    private final Map<UUID, ServerPlayerStats> stats = Maps.newHashMap();
    private final Map<UUID, PlayerAdvancements> advancements = Maps.newHashMap();
    private PlayerDataStorage dataStorage;
    private boolean enforceWhitelist;
    protected int maxPlayerCount;
    private int viewDistance;
    private GameMode defaultGameMode;
    private boolean allowCommands;
    private int pingUpdateTime;

    public PlayerManager(MinecraftServer minecraftServer) {
        this.server = minecraftServer;
        this.getBans().setEnabled(true);
        this.getIpBans().setEnabled(true);
        this.maxPlayerCount = 8;
    }

    public void onLogin(Connection connection, ServerPlayerEntity serverPlayerEntity) {
        GameProfile gameProfile = serverPlayerEntity.getGameProfile();
        GameProfileCache gameProfileCache = this.server.getGameProfileCache();
        GameProfile gameProfile2 = gameProfileCache.get(gameProfile.getId());
        String string = gameProfile2 == null ? gameProfile.getName() : gameProfile2.getName();
        gameProfileCache.add(gameProfile);
        NbtCompound nbtCompound = this.load(serverPlayerEntity);
        serverPlayerEntity.setWorld(this.server.getWorld(serverPlayerEntity.dimension));
        serverPlayerEntity.interactionManager.setWorld((ServerWorld)serverPlayerEntity.world);
        String string2 = "local";
        if (connection.getAddress() != null) {
            string2 = connection.getAddress().toString();
        }

        LOGGER.info(
            "{}[{}] logged in with entity id {} at ({}, {}, {})",
            serverPlayerEntity.getName().getString(),
            string2,
            serverPlayerEntity.getNetworkId(),
            serverPlayerEntity.x,
            serverPlayerEntity.y,
            serverPlayerEntity.z
        );
        ServerWorld serverWorld = this.server.getWorld(serverPlayerEntity.dimension);
        WorldData worldData = serverWorld.getData();
        this.copyGameMode(serverPlayerEntity, null, serverWorld);
        ServerPlayNetworkHandler serverPlayNetworkHandler = new ServerPlayNetworkHandler(this.server, connection, serverPlayerEntity);
        serverPlayNetworkHandler.sendPacket(
            new LoginS2CPacket(
                serverPlayerEntity.getNetworkId(),
                serverPlayerEntity.interactionManager.getGameMode(),
                worldData.isHardcore(),
                serverWorld.dimension.getType().getId(),
                serverWorld.getDifficulty(),
                this.getMaxCount(),
                worldData.getGeneratorType(),
                serverWorld.getGameRules().getBoolean("reducedDebugInfo")
            )
        );
        serverPlayNetworkHandler.sendPacket(
            new CustomPayloadS2CPacket("MC|Brand", new PacketByteBuf(Unpooled.buffer()).writeString(this.getServer().getServerModName()))
        );
        serverPlayNetworkHandler.sendPacket(new DifficultyS2CPacket(worldData.getDifficulty(), worldData.isDifficultyLocked()));
        serverPlayNetworkHandler.sendPacket(new PlayerAbilitiesS2CPacket(serverPlayerEntity.abilities));
        serverPlayNetworkHandler.sendPacket(new SelectSlotS2CPacket(serverPlayerEntity.inventory.selectedSlot));
        serverPlayNetworkHandler.sendPacket(new RecipesS2CPacket(this.server.getCraftingManager().getRecipes()));
        serverPlayNetworkHandler.sendPacket(new TagsS2CPacket(this.server.getTags()));
        this.updatePermissions(serverPlayerEntity);
        serverPlayerEntity.getStats().markAllDirty();
        serverPlayerEntity.getRecipeBook().sendInitRecipes(serverPlayerEntity);
        this.updateScoreboard(serverWorld.getScoreboard(), serverPlayerEntity);
        this.server.forcePlayerSampleUpdate();
        TranslatableText translatableText;
        if (serverPlayerEntity.getGameProfile().getName().equalsIgnoreCase(string)) {
            translatableText = new TranslatableText("multiplayer.player.joined", serverPlayerEntity.getDisplayName());
        } else {
            translatableText = new TranslatableText("multiplayer.player.joined.renamed", serverPlayerEntity.getDisplayName(), string);
        }

        translatableText.getStyle().setColor(Formatting.YELLOW);
        this.sendSystemMessage(translatableText);
        this.add(serverPlayerEntity);
        serverPlayNetworkHandler.teleport(serverPlayerEntity.x, serverPlayerEntity.y, serverPlayerEntity.z, serverPlayerEntity.yaw, serverPlayerEntity.pitch);
        this.sendWorldInfo(serverPlayerEntity, serverWorld);
        if (!this.server.getResourcePackUrl().isEmpty()) {
            serverPlayerEntity.sendResourcePack(this.server.getResourcePackUrl(), this.server.getResourcePackHash());
        }

        for (StatusEffectInstance statusEffectInstance : serverPlayerEntity.getStatusEffects()) {
            serverPlayNetworkHandler.sendPacket(new EntityStatusEffectS2CPacket(serverPlayerEntity.getNetworkId(), statusEffectInstance));
        }

        if (nbtCompound != null && nbtCompound.contains("RootVehicle", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("RootVehicle");
            Entity entity = AnvilChunkStorage.loadEntity(nbtCompound2.getCompound("Entity"), serverWorld, true);
            if (entity != null) {
                UUID uUID = nbtCompound2.getUuid("Attach");
                if (entity.getUuid().equals(uUID)) {
                    serverPlayerEntity.startRiding(entity, true);
                } else {
                    for (Entity entity2 : entity.getAllUniquePassengers()) {
                        if (entity2.getUuid().equals(uUID)) {
                            serverPlayerEntity.startRiding(entity2, true);
                            break;
                        }
                    }
                }

                if (!serverPlayerEntity.isRiding()) {
                    LOGGER.warn("Couldn't reattach entity to player");
                    serverWorld.removeEntityNow(entity);

                    for (Entity entity3 : entity.getAllUniquePassengers()) {
                        serverWorld.removeEntityNow(entity3);
                    }
                }
            }
        }

        serverPlayerEntity.initMenu();
    }

    protected void updateScoreboard(ServerScoreboard serverScoreboard, ServerPlayerEntity serverPlayerEntity) {
        Set<ScoreboardObjective> set = Sets.newHashSet();

        for (Team team : serverScoreboard.getTeams()) {
            serverPlayerEntity.networkHandler.sendPacket(new TeamS2CPacket(team, 0));
        }

        for (int i = 0; i < 19; i++) {
            ScoreboardObjective scoreboardObjective = serverScoreboard.getDisplayObjective(i);
            if (scoreboardObjective != null && !set.contains(scoreboardObjective)) {
                for (Packet<?> packet : serverScoreboard.createStartDisplayingObjectivePackets(scoreboardObjective)) {
                    serverPlayerEntity.networkHandler.sendPacket(packet);
                }

                set.add(scoreboardObjective);
            }
        }
    }

    public void setWorld(ServerWorld[] serverWorlds) {
        this.dataStorage = serverWorlds[0].getStorage().getPlayerDataStorage();
        serverWorlds[0].getWorldBorder().addListener(new WorldBorderListener() {
            @Override
            public void onSizeChanged(WorldBorder worldBorder, double d) {
                PlayerManager.this.sendPacket(new WorldBorderS2CPacket(worldBorder, WorldBorderS2CPacket.Type.SET_SIZE));
            }

            @Override
            public void onSizeChanged(WorldBorder worldBorder, double d, double e, long l) {
                PlayerManager.this.sendPacket(new WorldBorderS2CPacket(worldBorder, WorldBorderS2CPacket.Type.LERP_SIZE));
            }

            @Override
            public void onCenterChanged(WorldBorder worldBorder, double d, double e) {
                PlayerManager.this.sendPacket(new WorldBorderS2CPacket(worldBorder, WorldBorderS2CPacket.Type.SET_CENTER));
            }

            @Override
            public void onWarningTimeChanged(WorldBorder worldBorder, int i) {
                PlayerManager.this.sendPacket(new WorldBorderS2CPacket(worldBorder, WorldBorderS2CPacket.Type.SET_WARNING_TIME));
            }

            @Override
            public void onWarningBlocksChanged(WorldBorder worldBorder, int i) {
                PlayerManager.this.sendPacket(new WorldBorderS2CPacket(worldBorder, WorldBorderS2CPacket.Type.SET_WARNING_BLOCKS));
            }

            @Override
            public void onDamagePerBlockChanged(WorldBorder worldBorder, double d) {
            }

            @Override
            public void onSafeZoneChanged(WorldBorder worldBorder, double d) {
            }
        });
    }

    public void onChangedDimension(ServerPlayerEntity serverPlayerEntity, @Nullable ServerWorld serverWorld) {
        ServerWorld serverWorld2 = serverPlayerEntity.getServerWorld();
        if (serverWorld != null) {
            serverWorld.getChunkMap().removePlayer(serverPlayerEntity);
        }

        serverWorld2.getChunkMap().addPlayer(serverPlayerEntity);
        serverWorld2.getChunkSource().getChunk((int)serverPlayerEntity.x >> 4, (int)serverPlayerEntity.z >> 4);
        if (serverWorld != null) {
            CriterionTriggers.CHANGED_DIMENSION.run(serverPlayerEntity, serverWorld.dimension.getType(), serverWorld2.dimension.getType());
            if (serverWorld.dimension.getType() == DimensionType.NETHER
                && serverPlayerEntity.world.dimension.getType() == DimensionType.OVERWORLD
                && serverPlayerEntity.getEnteredNetherPos() != null) {
                CriterionTriggers.NETHER_TRAVEL.run(serverPlayerEntity, serverPlayerEntity.getEnteredNetherPos());
            }
        }
    }

    public int getViewDistance() {
        return ChunkMap.getViewDistance(this.getChunkViewDistance());
    }

    @Nullable
    public NbtCompound load(ServerPlayerEntity serverPlayerEntity) {
        NbtCompound nbtCompound = this.server.worlds[0].getData().getPlayerData();
        NbtCompound nbtCompound2;
        if (serverPlayerEntity.getName().equals(new LiteralText(this.server.getUsername())) && nbtCompound != null) {
            nbtCompound2 = nbtCompound;
            serverPlayerEntity.readNbt(nbtCompound2);
            LOGGER.debug("loading single player");
        } else {
            nbtCompound2 = this.dataStorage.loadPlayerData(serverPlayerEntity);
        }

        return nbtCompound2;
    }

    protected void save(ServerPlayerEntity serverPlayerEntity) {
        this.dataStorage.savePlayerData(serverPlayerEntity);
        ServerPlayerStats serverPlayerStats = this.stats.get(serverPlayerEntity.getUuid());
        if (serverPlayerStats != null) {
            serverPlayerStats.save();
        }

        PlayerAdvancements playerAdvancements = this.advancements.get(serverPlayerEntity.getUuid());
        if (playerAdvancements != null) {
            playerAdvancements.save();
        }
    }

    public void add(ServerPlayerEntity serverPlayerEntity) {
        this.players.add(serverPlayerEntity);
        this.playersByUuid.put(serverPlayerEntity.getUuid(), serverPlayerEntity);
        this.sendPacket(new PlayerInfoS2CPacket(PlayerInfoS2CPacket.Action.ADD_PLAYER, serverPlayerEntity));
        ServerWorld serverWorld = this.server.getWorld(serverPlayerEntity.dimension);

        for (int i = 0; i < this.players.size(); i++) {
            serverPlayerEntity.networkHandler.sendPacket(new PlayerInfoS2CPacket(PlayerInfoS2CPacket.Action.ADD_PLAYER, this.players.get(i)));
        }

        serverWorld.addEntity(serverPlayerEntity);
        this.onChangedDimension(serverPlayerEntity, null);
        this.server.getCustomBossEvents().onPlayerConnect(serverPlayerEntity);
    }

    public void move(ServerPlayerEntity serverPlayerEntity) {
        serverPlayerEntity.getServerWorld().getChunkMap().movePlayer(serverPlayerEntity);
    }

    public void remove(ServerPlayerEntity serverPlayerEntity) {
        ServerWorld serverWorld = serverPlayerEntity.getServerWorld();
        serverPlayerEntity.incrementStat(Stats.GAMES_LEFT);
        this.save(serverPlayerEntity);
        if (serverPlayerEntity.isRiding()) {
            Entity entity = serverPlayerEntity.getVehicle();
            if (entity.hasPlayerRider()) {
                LOGGER.debug("Removing player mount");
                serverPlayerEntity.stopRiding();
                serverWorld.removeEntityNow(entity);

                for (Entity entity2 : entity.getAllUniquePassengers()) {
                    serverWorld.removeEntityNow(entity2);
                }

                serverWorld.getChunkAt(serverPlayerEntity.chunkX, serverPlayerEntity.chunkZ).markDirty();
            }
        }

        serverWorld.removeEntity(serverPlayerEntity);
        serverWorld.getChunkMap().removePlayer(serverPlayerEntity);
        serverPlayerEntity.getAdvancements().stopListening();
        this.players.remove(serverPlayerEntity);
        this.server.getCustomBossEvents().onPlayerDisconnect(serverPlayerEntity);
        UUID uUID = serverPlayerEntity.getUuid();
        ServerPlayerEntity serverPlayerEntity2 = this.playersByUuid.get(uUID);
        if (serverPlayerEntity2 == serverPlayerEntity) {
            this.playersByUuid.remove(uUID);
            this.stats.remove(uUID);
            this.advancements.remove(uUID);
        }

        this.sendPacket(new PlayerInfoS2CPacket(PlayerInfoS2CPacket.Action.REMOVE_PLAYER, serverPlayerEntity));
    }

    @Nullable
    public Text canLogin(SocketAddress socketAddress, GameProfile gameProfile) {
        if (this.bans.isBanned(gameProfile)) {
            PlayerBanEntry playerBanEntry = this.bans.get(gameProfile);
            Text text = new TranslatableText("multiplayer.disconnect.banned.reason", playerBanEntry.getReason());
            if (playerBanEntry.getExpirationDate() != null) {
                text.append(new TranslatableText("multiplayer.disconnect.banned.expiration", DATE_FORMAT.format(playerBanEntry.getExpirationDate())));
            }

            return text;
        } else {
            if (!this.isWhitelisted(gameProfile)) {
                return new TranslatableText("multiplayer.disconnect.not_whitelisted");
            }

            if (this.ipBans.isBanned(socketAddress)) {
                IpBanEntry ipBanEntry = this.ipBans.get(socketAddress);
                Text text2 = new TranslatableText("multiplayer.disconnect.banned_ip.reason", ipBanEntry.getReason());
                if (ipBanEntry.getExpirationDate() != null) {
                    text2.append(new TranslatableText("multiplayer.disconnect.banned_ip.expiration", DATE_FORMAT.format(ipBanEntry.getExpirationDate())));
                }

                return text2;
            } else {
                return this.players.size() >= this.maxPlayerCount && !this.canBypassPlayerLimit(gameProfile)
                    ? new TranslatableText("multiplayer.disconnect.server_full")
                    : null;
            }
        }
    }

    public ServerPlayerEntity createForLogin(GameProfile gameProfile) {
        UUID uUID = PlayerEntity.getUuid(gameProfile);
        List<ServerPlayerEntity> list = Lists.newArrayList();

        for (int i = 0; i < this.players.size(); i++) {
            ServerPlayerEntity serverPlayerEntity = this.players.get(i);
            if (serverPlayerEntity.getUuid().equals(uUID)) {
                list.add(serverPlayerEntity);
            }
        }

        ServerPlayerEntity serverPlayerEntity2 = this.playersByUuid.get(gameProfile.getId());
        if (serverPlayerEntity2 != null && !list.contains(serverPlayerEntity2)) {
            list.add(serverPlayerEntity2);
        }

        for (ServerPlayerEntity serverPlayerEntity3 : list) {
            serverPlayerEntity3.networkHandler.sendDisconnect(new TranslatableText("multiplayer.disconnect.duplicate_login"));
        }

        ServerPlayerInteractionManager serverPlayerInteractionManager;
        if (this.server.isDemo()) {
            serverPlayerInteractionManager = new DemoServerPlayerInteractionManager(this.server.getWorld(DimensionType.OVERWORLD));
        } else {
            serverPlayerInteractionManager = new ServerPlayerInteractionManager(this.server.getWorld(DimensionType.OVERWORLD));
        }

        return new ServerPlayerEntity(this.server, this.server.getWorld(DimensionType.OVERWORLD), gameProfile, serverPlayerInteractionManager);
    }

    public ServerPlayerEntity respawn(ServerPlayerEntity serverPlayerEntity, int i, boolean bl) {
        serverPlayerEntity.getServerWorld().getEntityMap().onPlayerRespawn(serverPlayerEntity);
        serverPlayerEntity.getServerWorld().getEntityMap().onEntityRemoved(serverPlayerEntity);
        serverPlayerEntity.getServerWorld().getChunkMap().removePlayer(serverPlayerEntity);
        this.players.remove(serverPlayerEntity);
        this.server.getWorld(serverPlayerEntity.dimension).removeEntityNow(serverPlayerEntity);
        BlockPos blockPos = serverPlayerEntity.getSpawnPoint();
        boolean bl2 = serverPlayerEntity.isRespawnForced();
        serverPlayerEntity.dimension = i;
        ServerPlayerInteractionManager serverPlayerInteractionManager;
        if (this.server.isDemo()) {
            serverPlayerInteractionManager = new DemoServerPlayerInteractionManager(this.server.getWorld(serverPlayerEntity.dimension));
        } else {
            serverPlayerInteractionManager = new ServerPlayerInteractionManager(this.server.getWorld(serverPlayerEntity.dimension));
        }

        ServerPlayerEntity serverPlayerEntity2 = new ServerPlayerEntity(
            this.server, this.server.getWorld(serverPlayerEntity.dimension), serverPlayerEntity.getGameProfile(), serverPlayerInteractionManager
        );
        serverPlayerEntity2.networkHandler = serverPlayerEntity.networkHandler;
        serverPlayerEntity2.copyFrom(serverPlayerEntity, bl);
        serverPlayerEntity2.setNetworkId(serverPlayerEntity.getNetworkId());
        serverPlayerEntity2.setMainArm(serverPlayerEntity.getMainArm());

        for (String string : serverPlayerEntity.getCommandTags()) {
            serverPlayerEntity2.addCommandTag(string);
        }

        ServerWorld serverWorld = this.server.getWorld(serverPlayerEntity.dimension);
        this.copyGameMode(serverPlayerEntity2, serverPlayerEntity, serverWorld);
        if (blockPos != null) {
            BlockPos blockPos2 = PlayerEntity.loadSpawnPoint(this.server.getWorld(serverPlayerEntity.dimension), blockPos, bl2);
            if (blockPos2 != null) {
                serverPlayerEntity2.setPositionAndAngles(blockPos2.getX() + 0.5F, blockPos2.getY() + 0.1F, blockPos2.getZ() + 0.5F, 0.0F, 0.0F);
                serverPlayerEntity2.setSpawnPoint(blockPos, bl2);
            } else {
                serverPlayerEntity2.networkHandler.sendPacket(new GameEventS2CPacket(0, 0.0F));
            }
        }

        serverWorld.getChunkSource().getChunk((int)serverPlayerEntity2.x >> 4, (int)serverPlayerEntity2.z >> 4);

        while (!serverWorld.hasNoCollisions(serverPlayerEntity2, serverPlayerEntity2.getShape()) && serverPlayerEntity2.y < 256.0) {
            serverPlayerEntity2.setPosition(serverPlayerEntity2.x, serverPlayerEntity2.y + 1.0, serverPlayerEntity2.z);
        }

        serverPlayerEntity2.networkHandler
            .sendPacket(
                new PlayerRespawnS2CPacket(
                    serverPlayerEntity2.dimension,
                    serverPlayerEntity2.world.getDifficulty(),
                    serverPlayerEntity2.world.getData().getGeneratorType(),
                    serverPlayerEntity2.interactionManager.getGameMode()
                )
            );
        BlockPos blockPos3 = serverWorld.getSpawnPoint();
        serverPlayerEntity2.networkHandler
            .teleport(serverPlayerEntity2.x, serverPlayerEntity2.y, serverPlayerEntity2.z, serverPlayerEntity2.yaw, serverPlayerEntity2.pitch);
        serverPlayerEntity2.networkHandler.sendPacket(new SpawnPointS2CPacket(blockPos3));
        serverPlayerEntity2.networkHandler
            .sendPacket(new PlayerXpS2CPacket(serverPlayerEntity2.xpProgress, serverPlayerEntity2.xp, serverPlayerEntity2.xpLevel));
        this.sendWorldInfo(serverPlayerEntity2, serverWorld);
        this.updatePermissions(serverPlayerEntity2);
        serverWorld.getChunkMap().addPlayer(serverPlayerEntity2);
        serverWorld.addEntity(serverPlayerEntity2);
        this.players.add(serverPlayerEntity2);
        this.playersByUuid.put(serverPlayerEntity2.getUuid(), serverPlayerEntity2);
        serverPlayerEntity2.initMenu();
        serverPlayerEntity2.setHealth(serverPlayerEntity2.getHealth());
        return serverPlayerEntity2;
    }

    public void updatePermissions(ServerPlayerEntity serverPlayerEntity) {
        GameProfile gameProfile = serverPlayerEntity.getGameProfile();
        int i = this.isOp(gameProfile) ? this.ops.getOpPermissionLevel(gameProfile) : 0;
        boolean bl = this.server.isSingleplayer();
        boolean bl2 = bl && this.server.getUsername().equalsIgnoreCase(serverPlayerEntity.getGameProfile().getName());
        int j = bl2 ? 4 : 2;
        i = bl && this.server.worlds[0].getData().allowCommands() ? j : i;
        i = this.allowCommands ? j : i;
        this.updatePermissions(serverPlayerEntity, i);
    }

    public void changeDimension(ServerPlayerEntity serverPlayerEntity, int i) {
        int j = serverPlayerEntity.dimension;
        ServerWorld serverWorld = this.server.getWorld(serverPlayerEntity.dimension);
        serverPlayerEntity.dimension = i;
        ServerWorld serverWorld2 = this.server.getWorld(serverPlayerEntity.dimension);
        serverPlayerEntity.networkHandler
            .sendPacket(
                new PlayerRespawnS2CPacket(
                    serverPlayerEntity.dimension,
                    serverPlayerEntity.world.getDifficulty(),
                    serverPlayerEntity.world.getData().getGeneratorType(),
                    serverPlayerEntity.interactionManager.getGameMode()
                )
            );
        this.updatePermissions(serverPlayerEntity);
        serverWorld.removeEntityNow(serverPlayerEntity);
        serverPlayerEntity.removed = false;
        this.changeDimension(serverPlayerEntity, j, serverWorld, serverWorld2);
        this.onChangedDimension(serverPlayerEntity, serverWorld);
        serverPlayerEntity.networkHandler
            .teleport(serverPlayerEntity.x, serverPlayerEntity.y, serverPlayerEntity.z, serverPlayerEntity.yaw, serverPlayerEntity.pitch);
        serverPlayerEntity.interactionManager.setWorld(serverWorld2);
        serverPlayerEntity.networkHandler.sendPacket(new PlayerAbilitiesS2CPacket(serverPlayerEntity.abilities));
        this.sendWorldInfo(serverPlayerEntity, serverWorld2);
        this.sendPlayerInfo(serverPlayerEntity);

        for (StatusEffectInstance statusEffectInstance : serverPlayerEntity.getStatusEffects()) {
            serverPlayerEntity.networkHandler.sendPacket(new EntityStatusEffectS2CPacket(serverPlayerEntity.getNetworkId(), statusEffectInstance));
        }
    }

    public void changeDimension(Entity entity, int i, ServerWorld serverWorld, ServerWorld serverWorld2) {
        double d = entity.x;
        double e = entity.z;
        double f = 8.0;
        float g = entity.yaw;
        serverWorld.profiler.push("moving");
        if (entity.dimension == -1) {
            d = MathHelper.clamp(d / 8.0, serverWorld2.getWorldBorder().getMinX() + 16.0, serverWorld2.getWorldBorder().getMaxX() - 16.0);
            e = MathHelper.clamp(e / 8.0, serverWorld2.getWorldBorder().getMinZ() + 16.0, serverWorld2.getWorldBorder().getMaxZ() - 16.0);
            entity.setPositionAndAngles(d, entity.y, e, entity.yaw, entity.pitch);
            if (entity.isAlive()) {
                serverWorld.tickEntity(entity, false);
            }
        } else if (entity.dimension == 0) {
            d = MathHelper.clamp(d * 8.0, serverWorld2.getWorldBorder().getMinX() + 16.0, serverWorld2.getWorldBorder().getMaxX() - 16.0);
            e = MathHelper.clamp(e * 8.0, serverWorld2.getWorldBorder().getMinZ() + 16.0, serverWorld2.getWorldBorder().getMaxZ() - 16.0);
            entity.setPositionAndAngles(d, entity.y, e, entity.yaw, entity.pitch);
            if (entity.isAlive()) {
                serverWorld.tickEntity(entity, false);
            }
        } else {
            BlockPos blockPos;
            if (i == 1) {
                blockPos = serverWorld2.getSpawnPoint();
            } else {
                blockPos = serverWorld2.getForcedSpawnPoint();
            }

            d = blockPos.getX();
            entity.y = blockPos.getY();
            e = blockPos.getZ();
            entity.setPositionAndAngles(d, entity.y, e, 90.0F, 0.0F);
            if (entity.isAlive()) {
                serverWorld.tickEntity(entity, false);
            }
        }

        serverWorld.profiler.pop();
        if (i != 1) {
            serverWorld.profiler.push("placing");
            d = MathHelper.clamp((int)d, -29999872, 29999872);
            e = MathHelper.clamp((int)e, -29999872, 29999872);
            if (entity.isAlive()) {
                entity.setPositionAndAngles(d, entity.y, e, entity.yaw, entity.pitch);
                serverWorld2.getPortalForcer().onDimensionChanged(entity, g);
                serverWorld2.addEntity(entity);
                serverWorld2.tickEntity(entity, false);
            }

            serverWorld.profiler.pop();
        }

        entity.setWorld(serverWorld2);
    }

    public void tick() {
        if (++this.pingUpdateTime > 600) {
            this.sendPacket(new PlayerInfoS2CPacket(PlayerInfoS2CPacket.Action.UPDATE_PING, this.players));
            this.pingUpdateTime = 0;
        }
    }

    public void sendPacket(Packet<?> packet) {
        for (int i = 0; i < this.players.size(); i++) {
            this.players.get(i).networkHandler.sendPacket(packet);
        }
    }

    public void sendPacket(Packet<?> packet, int i) {
        for (int j = 0; j < this.players.size(); j++) {
            ServerPlayerEntity serverPlayerEntity = this.players.get(j);
            if (serverPlayerEntity.dimension == i) {
                serverPlayerEntity.networkHandler.sendPacket(packet);
            }
        }
    }

    public void sendMessageToTeamMembers(PlayerEntity playerEntity, Text text) {
        AbstractTeam abstractTeam = playerEntity.getTeam();
        if (abstractTeam != null) {
            for (String string : abstractTeam.getMembers()) {
                ServerPlayerEntity serverPlayerEntity = this.get(string);
                if (serverPlayerEntity != null && serverPlayerEntity != playerEntity) {
                    serverPlayerEntity.sendMessage(text);
                }
            }
        }
    }

    public void sendMessageToNonTeamMembers(PlayerEntity playerEntity, Text text) {
        AbstractTeam abstractTeam = playerEntity.getTeam();
        if (abstractTeam == null) {
            this.sendSystemMessage(text);
        } else {
            for (int i = 0; i < this.players.size(); i++) {
                ServerPlayerEntity serverPlayerEntity = this.players.get(i);
                if (serverPlayerEntity.getTeam() != abstractTeam) {
                    serverPlayerEntity.sendMessage(text);
                }
            }
        }
    }

    public String[] getNames() {
        String[] strings = new String[this.players.size()];

        for (int i = 0; i < this.players.size(); i++) {
            strings[i] = this.players.get(i).getGameProfile().getName();
        }

        return strings;
    }

    public PlayerBans getBans() {
        return this.bans;
    }

    public IpBans getIpBans() {
        return this.ipBans;
    }

    public void addOp(GameProfile gameProfile) {
        int i = this.server.getOpPermissionLevel();
        this.ops.add(new OpEntry(gameProfile, this.server.getOpPermissionLevel(), this.ops.bypassesPlayerLimit(gameProfile)));
        ServerPlayerEntity serverPlayerEntity = this.get(gameProfile.getId());
        if (serverPlayerEntity != null) {
            this.updatePermissions(serverPlayerEntity, i);
        }
    }

    public void removeOp(GameProfile gameProfile) {
        this.ops.remove(gameProfile);
        ServerPlayerEntity serverPlayerEntity = this.get(gameProfile.getId());
        if (serverPlayerEntity != null) {
            this.updatePermissions(serverPlayerEntity, 0);
        }
    }

    private void updatePermissions(ServerPlayerEntity serverPlayerEntity, int i) {
        if (serverPlayerEntity.networkHandler != null) {
            byte b;
            if (i <= 0) {
                b = 24;
            } else if (i >= 4) {
                b = 28;
            } else {
                b = (byte)(24 + i);
            }

            serverPlayerEntity.networkHandler.sendPacket(new EntityEventS2CPacket(serverPlayerEntity, b));
        }

        this.server.getCommandHandler().sendCommands(serverPlayerEntity);
    }

    public boolean isWhitelisted(GameProfile gameProfile) {
        return !this.enforceWhitelist || this.ops.contains(gameProfile) || this.whitelist.contains(gameProfile);
    }

    public boolean isOp(GameProfile gameProfile) {
        return this.ops.contains(gameProfile)
            || this.server.isSingleplayer()
                && this.server.worlds[0].getData().allowCommands()
                && this.server.getUsername().equalsIgnoreCase(gameProfile.getName())
            || this.allowCommands;
    }

    @Nullable
    public ServerPlayerEntity get(String string) {
        for (ServerPlayerEntity serverPlayerEntity : this.players) {
            if (serverPlayerEntity.getGameProfile().getName().equalsIgnoreCase(string)) {
                return serverPlayerEntity;
            }
        }

        return null;
    }

    public void sendPacket(@Nullable PlayerEntity playerEntity, double d, double e, double f, double g, int i, Packet<?> packet) {
        for (int j = 0; j < this.players.size(); j++) {
            ServerPlayerEntity serverPlayerEntity = this.players.get(j);
            if (serverPlayerEntity != playerEntity && serverPlayerEntity.dimension == i) {
                double h = d - serverPlayerEntity.x;
                double k = e - serverPlayerEntity.y;
                double l = f - serverPlayerEntity.z;
                if (h * h + k * k + l * l < g * g) {
                    serverPlayerEntity.networkHandler.sendPacket(packet);
                }
            }
        }
    }

    public void saveAll() {
        for (int i = 0; i < this.players.size(); i++) {
            this.save(this.players.get(i));
        }
    }

    public Whitelist getWhitelist() {
        return this.whitelist;
    }

    public String[] getWhitelistNames() {
        return this.whitelist.getNames();
    }

    public Ops getOps() {
        return this.ops;
    }

    public String[] getOpNames() {
        return this.ops.getNames();
    }

    public void reloadWhitelist() {
    }

    public void sendWorldInfo(ServerPlayerEntity serverPlayerEntity, ServerWorld serverWorld) {
        WorldBorder worldBorder = this.server.worlds[0].getWorldBorder();
        serverPlayerEntity.networkHandler.sendPacket(new WorldBorderS2CPacket(worldBorder, WorldBorderS2CPacket.Type.INITIALIZE));
        serverPlayerEntity.networkHandler
            .sendPacket(new WorldTimeS2CPacket(serverWorld.getTime(), serverWorld.getTimeOfDay(), serverWorld.getGameRules().getBoolean("doDaylightCycle")));
        BlockPos blockPos = serverWorld.getSpawnPoint();
        serverPlayerEntity.networkHandler.sendPacket(new SpawnPointS2CPacket(blockPos));
        if (serverWorld.isRaining()) {
            serverPlayerEntity.networkHandler.sendPacket(new GameEventS2CPacket(1, 0.0F));
            serverPlayerEntity.networkHandler.sendPacket(new GameEventS2CPacket(7, serverWorld.getRain(1.0F)));
            serverPlayerEntity.networkHandler.sendPacket(new GameEventS2CPacket(8, serverWorld.getThunder(1.0F)));
        }
    }

    public void sendPlayerInfo(ServerPlayerEntity serverPlayerEntity) {
        serverPlayerEntity.setMenu(serverPlayerEntity.playerMenu);
        serverPlayerEntity.markHealthDirty();
        serverPlayerEntity.networkHandler.sendPacket(new SelectSlotS2CPacket(serverPlayerEntity.inventory.selectedSlot));
    }

    public int getCount() {
        return this.players.size();
    }

    public int getMaxCount() {
        return this.maxPlayerCount;
    }

    public String[] getSavedIds() {
        return this.server.worlds[0].getStorage().getPlayerDataStorage().getSavedPlayerIds();
    }

    public boolean isWhitelistEnforced() {
        return this.enforceWhitelist;
    }

    public void setEnforceWhitelist(boolean bl) {
        this.enforceWhitelist = bl;
    }

    public List<ServerPlayerEntity> getAtIp(String string) {
        List<ServerPlayerEntity> list = Lists.newArrayList();

        for (ServerPlayerEntity serverPlayerEntity : this.players) {
            if (serverPlayerEntity.getIp().equals(string)) {
                list.add(serverPlayerEntity);
            }
        }

        return list;
    }

    public int getChunkViewDistance() {
        return this.viewDistance;
    }

    public MinecraftServer getServer() {
        return this.server;
    }

    public NbtCompound getSingleplayerData() {
        return null;
    }

    @Environment(EnvType.CLIENT)
    public void setDefaultGameMode(GameMode gameMode) {
        this.defaultGameMode = gameMode;
    }

    private void copyGameMode(ServerPlayerEntity serverPlayerEntity, ServerPlayerEntity serverPlayerEntity2, WorldAccess worldAccess) {
        if (serverPlayerEntity2 != null) {
            serverPlayerEntity.interactionManager.setGameMode(serverPlayerEntity2.interactionManager.getGameMode());
        } else if (this.defaultGameMode != null) {
            serverPlayerEntity.interactionManager.setGameMode(this.defaultGameMode);
        }

        serverPlayerEntity.interactionManager.setGameModeIfNotSet(worldAccess.getData().getDefaultGameMode());
    }

    public void onServerClosed() {
        for (int i = 0; i < this.players.size(); i++) {
            this.players.get(i).networkHandler.sendDisconnect(new TranslatableText("multiplayer.disconnect.server_shutdown"));
        }
    }

    @Environment(EnvType.CLIENT)
    public void setAllowCommands(boolean bl) {
        this.allowCommands = bl;
    }

    public void sendMessage(Text text, boolean bl) {
        this.server.sendMessage(text);
        MessageType messageType = bl ? MessageType.SYSTEM : MessageType.CHAT;
        this.sendPacket(new ChatMessageS2CPacket(text, messageType));
    }

    public void sendSystemMessage(Text text) {
        this.sendMessage(text, true);
    }

    public ServerPlayerStats getStats(PlayerEntity playerEntity) {
        UUID uUID = playerEntity.getUuid();
        ServerPlayerStats serverPlayerStats = uUID == null ? null : this.stats.get(uUID);
        if (serverPlayerStats == null) {
            File file = new File(this.server.getWorld(DimensionType.OVERWORLD).getStorage().getDirectory(), "stats");
            File file2 = new File(file, uUID + ".json");
            if (!file2.exists()) {
                File file3 = new File(file, playerEntity.getName() + ".json");
                if (file3.exists() && file3.isFile()) {
                    file3.renameTo(file2);
                }
            }

            serverPlayerStats = new ServerPlayerStats(this.server, file2);
            this.stats.put(uUID, serverPlayerStats);
        }

        return serverPlayerStats;
    }

    public PlayerAdvancements getAdvancements(ServerPlayerEntity serverPlayerEntity) {
        UUID uUID = serverPlayerEntity.getUuid();
        PlayerAdvancements playerAdvancements = this.advancements.get(uUID);
        if (playerAdvancements == null) {
            File file = new File(this.server.getWorld(DimensionType.OVERWORLD).getStorage().getDirectory(), "advancements");
            File file2 = new File(file, uUID + ".json");
            playerAdvancements = new PlayerAdvancements(this.server, file2, serverPlayerEntity);
            this.advancements.put(uUID, playerAdvancements);
        }

        playerAdvancements.setPlayer(serverPlayerEntity);
        return playerAdvancements;
    }

    public void updateViewDistance(int i) {
        this.viewDistance = i;
        if (this.server.worlds != null) {
            for (ServerWorld serverWorld : this.server.worlds) {
                if (serverWorld != null) {
                    serverWorld.getChunkMap().updateViewDistance(i);
                    serverWorld.getEntityMap().updateViewDistance(i);
                }
            }
        }
    }

    public List<ServerPlayerEntity> getAll() {
        return this.players;
    }

    @Nullable
    public ServerPlayerEntity get(UUID uUID) {
        return this.playersByUuid.get(uUID);
    }

    public boolean canBypassPlayerLimit(GameProfile gameProfile) {
        return false;
    }

    public void reloadResources() {
        for (PlayerAdvancements playerAdvancements : this.advancements.values()) {
            playerAdvancements.reload();
        }

        this.sendPacket(new TagsS2CPacket(this.server.getTags()));
        RecipesS2CPacket recipesS2CPacket = new RecipesS2CPacket(this.server.getCraftingManager().getRecipes());

        for (ServerPlayerEntity serverPlayerEntity : this.players) {
            serverPlayerEntity.networkHandler.sendPacket(recipesS2CPacket);
            serverPlayerEntity.getRecipeBook().sendInitRecipes(serverPlayerEntity);
        }
    }

    public boolean allowCommands() {
        return this.allowCommands;
    }
}

