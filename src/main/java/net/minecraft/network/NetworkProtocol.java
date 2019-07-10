package net.minecraft.network;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.login.HelloC2SPacket;
import net.minecraft.network.packet.c2s.login.KeyC2SPacket;
import net.minecraft.network.packet.c2s.play.AcceptTeleportC2SPacket;
import net.minecraft.network.packet.c2s.play.ArmSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.BeaconC2SPacket;
import net.minecraft.network.packet.c2s.play.BoatPaddleC2SPacket;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientSettingsC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseInventoryMenuC2SPacket;
import net.minecraft.network.packet.c2s.play.CommandBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.CommandBlockMinecartC2SPacket;
import net.minecraft.network.packet.c2s.play.CommandSuggestionsC2SPacket;
import net.minecraft.network.packet.c2s.play.CreativeMenuSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.play.EditBookC2SPacket;
import net.minecraft.network.packet.c2s.play.InventoryMenuClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.InventoryMenuConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.MenuClickButtonC2SPacket;
import net.minecraft.network.packet.c2s.play.PickItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlaceRecipeC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerAbilitiesC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerSpectateC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerUseBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerUseItemC2SPacket;
import net.minecraft.network.packet.c2s.play.QueryBlockEntityNbtC2SPacket;
import net.minecraft.network.packet.c2s.play.QueryEntityNbtC2SPacket;
import net.minecraft.network.packet.c2s.play.RecipeBookUpdateC2SPacket;
import net.minecraft.network.packet.c2s.play.RenameItemC2SPacket;
import net.minecraft.network.packet.c2s.play.ResourcePackC2SPacket;
import net.minecraft.network.packet.c2s.play.SeenAdvancementsC2SPacket;
import net.minecraft.network.packet.c2s.play.SelectSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.SelectTradeC2SPacket;
import net.minecraft.network.packet.c2s.play.SignUpdateC2SPacket;
import net.minecraft.network.packet.c2s.play.StructureBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.network.packet.c2s.query.PingC2SPacket;
import net.minecraft.network.packet.c2s.query.ServerStatusC2SPacket;
import net.minecraft.network.packet.s2c.login.CompressionThresholdS2CPacket;
import net.minecraft.network.packet.s2c.login.HelloS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginFailS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginSuccessS2CPacket;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.AddExperienceOrbS2CPacket;
import net.minecraft.network.packet.s2c.play.AddGlobalEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.AddMobS2CPacket;
import net.minecraft.network.packet.s2c.play.AddPaintingS2CPacket;
import net.minecraft.network.packet.s2c.play.AddPlayerS2CPacket;
import net.minecraft.network.packet.s2c.play.AttachEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockEventS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockMiningProgressS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlocksUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BossEventS2CPacket;
import net.minecraft.network.packet.s2c.play.CameraS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.CloseInventoryMenuS2CPacket;
import net.minecraft.network.packet.s2c.play.CommandSuggestionsS2CPacket;
import net.minecraft.network.packet.s2c.play.CommandsS2CPacket;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import net.minecraft.network.packet.s2c.play.CustomSoundEventS2CPacket;
import net.minecraft.network.packet.s2c.play.DifficultyS2CPacket;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttributesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityDataS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityHeadAnglesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPassengersS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPickupS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityRemoveStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTeleportS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.ForgetWorldChunkS2CPacket;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuConfirmS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuContentS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuDataS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuSlotContentS2CPacket;
import net.minecraft.network.packet.s2c.play.ItemCooldownS2CPacket;
import net.minecraft.network.packet.s2c.play.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.LoginS2CPacket;
import net.minecraft.network.packet.s2c.play.LookAtS2CPacket;
import net.minecraft.network.packet.s2c.play.MapDataS2CPacket;
import net.minecraft.network.packet.s2c.play.NbtQueryS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenInventoryMenuS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenSignEditorS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaceRecipeS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerCombatS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerHealthS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerXpS2CPacket;
import net.minecraft.network.packet.s2c.play.RecipeS2CPacket;
import net.minecraft.network.packet.s2c.play.RecipesS2CPacket;
import net.minecraft.network.packet.s2c.play.RemoveEntitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.ResourcePackS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardDisplayS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardObjectiveS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardScoreS2CPacket;
import net.minecraft.network.packet.s2c.play.SelectAdvancementsTabS2CPacket;
import net.minecraft.network.packet.s2c.play.SelectSlotS2CPacket;
import net.minecraft.network.packet.s2c.play.SoundEventS2CPacket;
import net.minecraft.network.packet.s2c.play.SpawnPointS2CPacket;
import net.minecraft.network.packet.s2c.play.StatsS2CPacket;
import net.minecraft.network.packet.s2c.play.StopSoundS2CPacket;
import net.minecraft.network.packet.s2c.play.TabListS2CPacket;
import net.minecraft.network.packet.s2c.play.TagsS2CPacket;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.network.packet.s2c.play.TitlesS2CPacket;
import net.minecraft.network.packet.s2c.play.UpdateAdvancementsS2CPacket;
import net.minecraft.network.packet.s2c.play.VehicleMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldBorderS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldChunkS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeS2CPacket;
import net.minecraft.network.packet.s2c.query.PingS2CPacket;
import net.minecraft.network.packet.s2c.query.ServerStatusS2CPacket;
import net.minecraft.unmapped.C_03940885;
import net.minecraft.unmapped.C_06708326;
import net.minecraft.unmapped.C_08834914;
import net.minecraft.unmapped.C_20420733;
import net.minecraft.unmapped.C_24077952;
import net.minecraft.unmapped.C_36919255;
import net.minecraft.unmapped.C_42092314;
import net.minecraft.unmapped.C_58202347;
import net.minecraft.unmapped.C_64420968;
import net.minecraft.unmapped.C_83417865;
import net.minecraft.unmapped.C_95129113;
import org.apache.logging.log4j.LogManager;

public enum NetworkProtocol {
    HANDSHAKE(-1) {
        {
            this.register(PacketFlow.SERVERBOUND, HandshakeC2SPacket.class);
        }
    },
    PLAY(0) {
        {
            this.register(PacketFlow.CLIENTBOUND, AddEntityS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, AddExperienceOrbS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, AddGlobalEntityS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, AddMobS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, AddPaintingS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, AddPlayerS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, EntityAnimationS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, StatsS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, BlockMiningProgressS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, BlockEntityUpdateS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, BlockEventS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, BlockUpdateS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, BossEventS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, DifficultyS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, ChatMessageS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, BlocksUpdateS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, CommandSuggestionsS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, CommandsS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, InventoryMenuConfirmS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, CloseInventoryMenuS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, InventoryMenuContentS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, InventoryMenuDataS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, InventoryMenuSlotContentS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, ItemCooldownS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, CustomPayloadS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, CustomSoundEventS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, DisconnectS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, EntityEventS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, ExplosionS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, ForgetWorldChunkS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, GameEventS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, OpenInventoryMenuS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, KeepAliveS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, WorldChunkS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, WorldEventS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, ParticleS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, C_08834914.class);
            this.register(PacketFlow.CLIENTBOUND, LoginS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, MapDataS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, C_24077952.class);
            this.register(PacketFlow.CLIENTBOUND, EntityMoveS2CPacket.Position.class);
            this.register(PacketFlow.CLIENTBOUND, EntityMoveS2CPacket.PositionAndAngles.class);
            this.register(PacketFlow.CLIENTBOUND, EntityMoveS2CPacket.Angles.class);
            this.register(PacketFlow.CLIENTBOUND, EntityMoveS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, VehicleMoveS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, C_95129113.class);
            this.register(PacketFlow.CLIENTBOUND, C_64420968.class);
            this.register(PacketFlow.CLIENTBOUND, OpenSignEditorS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, PlaceRecipeS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, PlayerAbilitiesS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, PlayerCombatS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, PlayerInfoS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, LookAtS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, PlayerMoveS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, RecipeS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, RemoveEntitiesS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, EntityRemoveStatusEffectS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, ResourcePackS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, PlayerRespawnS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, EntityHeadAnglesS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, SelectAdvancementsTabS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, WorldBorderS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, CameraS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, SelectSlotS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, C_20420733.class);
            this.register(PacketFlow.CLIENTBOUND, C_03940885.class);
            this.register(PacketFlow.CLIENTBOUND, ScoreboardDisplayS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, EntityDataS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, AttachEntityS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, EntityVelocityS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, EntityEquipmentS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, PlayerXpS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, PlayerHealthS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, ScoreboardObjectiveS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, EntityPassengersS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, TeamS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, ScoreboardScoreS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, SpawnPointS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, WorldTimeS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, TitlesS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, C_58202347.class);
            this.register(PacketFlow.CLIENTBOUND, SoundEventS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, StopSoundS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, TabListS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, NbtQueryS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, EntityPickupS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, EntityTeleportS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, UpdateAdvancementsS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, EntityAttributesS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, EntityStatusEffectS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, RecipesS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, TagsS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, C_36919255.class);
            this.register(PacketFlow.SERVERBOUND, AcceptTeleportC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, QueryBlockEntityNbtC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, C_42092314.class);
            this.register(PacketFlow.SERVERBOUND, ChatMessageC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, ClientStatusC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, ClientSettingsC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, CommandSuggestionsC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, InventoryMenuConfirmC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, MenuClickButtonC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, InventoryMenuClickSlotC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, CloseInventoryMenuC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, CustomPayloadC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, EditBookC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, QueryEntityNbtC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, PlayerInteractEntityC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, KeepAliveC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, C_06708326.class);
            this.register(PacketFlow.SERVERBOUND, PlayerMoveC2SPacket.Position.class);
            this.register(PacketFlow.SERVERBOUND, PlayerMoveC2SPacket.PositionAndAngles.class);
            this.register(PacketFlow.SERVERBOUND, PlayerMoveC2SPacket.Angles.class);
            this.register(PacketFlow.SERVERBOUND, PlayerMoveC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, VehicleMoveC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, BoatPaddleC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, PickItemC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, PlaceRecipeC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, PlayerAbilitiesC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, PlayerHandActionC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, PlayerMovementActionC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, PlayerInputC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, RecipeBookUpdateC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, RenameItemC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, ResourcePackC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, SeenAdvancementsC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, SelectTradeC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, BeaconC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, SelectSlotC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, CommandBlockC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, CommandBlockMinecartC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, CreativeMenuSlotC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, C_83417865.class);
            this.register(PacketFlow.SERVERBOUND, StructureBlockC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, SignUpdateC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, ArmSwingC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, PlayerSpectateC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, PlayerUseBlockC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, PlayerUseItemC2SPacket.class);
        }
    },
    STATUS(1) {
        {
            this.register(PacketFlow.SERVERBOUND, ServerStatusC2SPacket.class);
            this.register(PacketFlow.CLIENTBOUND, ServerStatusS2CPacket.class);
            this.register(PacketFlow.SERVERBOUND, PingC2SPacket.class);
            this.register(PacketFlow.CLIENTBOUND, PingS2CPacket.class);
        }
    },
    LOGIN(2) {
        {
            this.register(PacketFlow.CLIENTBOUND, LoginFailS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, HelloS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, LoginSuccessS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, CompressionThresholdS2CPacket.class);
            this.register(PacketFlow.CLIENTBOUND, net.minecraft.network.packet.s2c.login.CustomPayloadS2CPacket.class);
            this.register(PacketFlow.SERVERBOUND, HelloC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, KeyC2SPacket.class);
            this.register(PacketFlow.SERVERBOUND, net.minecraft.network.packet.c2s.login.CustomPayloadC2SPacket.class);
        }
    };

    private static final NetworkProtocol[] BY_ID = new NetworkProtocol[4];
    private static final Map<Class<? extends Packet<?>>, NetworkProtocol> BY_PACKET = Maps.newHashMap();
    private final int id;
    private final Map<PacketFlow, BiMap<Integer, Class<? extends Packet<?>>>> packets = Maps.newEnumMap(PacketFlow.class);

    NetworkProtocol(int i) {
        this.id = i;
    }

    protected NetworkProtocol register(PacketFlow packetFlow, Class<? extends Packet<?>> class_) {
        BiMap<Integer, Class<? extends Packet<?>>> biMap = this.packets.get(packetFlow);
        if (biMap == null) {
            biMap = HashBiMap.create();
            this.packets.put(packetFlow, biMap);
        }

        if (biMap.containsValue(class_)) {
            String string = packetFlow + " packet " + class_ + " is already known to ID " + biMap.inverse().get(class_);
            LogManager.getLogger().fatal(string);
            throw new IllegalArgumentException(string);
        } else {
            biMap.put(biMap.size(), class_);
            return this;
        }
    }

    public Integer getPacketId(PacketFlow packetFlow, Packet<?> packet) throws Exception {
        return this.packets.get(packetFlow).inverse().get(packet.getClass());
    }

    @Nullable
    public Packet<?> createPacket(PacketFlow packetFlow, int i) throws IllegalAccessException, InstantiationException {
        Class<? extends Packet<?>> class_ = this.packets.get(packetFlow).get(i);
        return (Packet<?>)(class_ == null ? null : class_.newInstance());
    }

    public int getId() {
        return this.id;
    }

    public static NetworkProtocol byId(int i) {
        return i >= -1 && i <= 2 ? BY_ID[i - -1] : null;
    }

    public static NetworkProtocol byPacket(Packet<?> packet) {
        return BY_PACKET.get(packet.getClass());
    }

    static {
        for (NetworkProtocol networkProtocol : values()) {
            int i = networkProtocol.getId();
            if (i < -1 || i > 2) {
                throw new Error("Invalid protocol ID " + Integer.toString(i));
            }

            BY_ID[i - -1] = networkProtocol;

            for (PacketFlow packetFlow : networkProtocol.packets.keySet()) {
                for (Class<? extends Packet<?>> class_ : networkProtocol.packets.get(packetFlow).values()) {
                    if (BY_PACKET.containsKey(class_) && BY_PACKET.get(class_) != networkProtocol) {
                        throw new Error(
                            "Packet " + class_ + " is already assigned to protocol " + BY_PACKET.get(class_) + " - can't reassign to " + networkProtocol
                        );
                    }

                    try {
                        class_.newInstance();
                    } catch (Throwable throwable) {
                        throw new Error("Packet " + class_ + " fails instantiation checks! " + class_);
                    }

                    BY_PACKET.put(class_, networkProtocol);
                }
            }
        }
    }
}

