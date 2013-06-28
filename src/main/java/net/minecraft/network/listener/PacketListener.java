package net.minecraft.network.listener;

import net.minecraft.network.Packet;
import net.minecraft.network.class_1536;
import net.minecraft.network.class_1539;
import net.minecraft.network.class_1689;
import net.minecraft.network.class_640;
import net.minecraft.network.class_642;
import net.minecraft.network.class_645;
import net.minecraft.network.class_651;
import net.minecraft.network.class_654;
import net.minecraft.network.class_691;
import net.minecraft.network.class_716;
import net.minecraft.network.packet.c2s.HelloC2SPacket;
import net.minecraft.network.packet.c2s.login.LoginKeyC2SPacket;
import net.minecraft.network.packet.c2s.play.ButtonClickC2SPacket;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.CreativeInventoryActionC2SPacket;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.EmptyS2CPacket;
import net.minecraft.network.packet.s2c.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.class_665;
import net.minecraft.network.packet.s2c.login.LoginHelloS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockBreakingProgressS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockEventS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatSuggestionS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkBlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.CloseHandledScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.DestroyEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttachS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttributesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityChangeHeadYawS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPositionChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.ExperienceOrbSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.ItemCollectS2CPacket;
import net.minecraft.network.packet.s2c.play.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.MapUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.PaintingSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSpawnPositionChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.RemoveEntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardDisplayS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardObjectiveUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardPlayerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerPropertyUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.SignUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.StatisticsS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.class_687;

public abstract class PacketListener {
    public abstract boolean method_1846();

    public void onChunkUpdate(ChunkUpdateS2CPacket var1) {
    }

    public void onPacketError(Packet var1) {
    }

    public void onDisconnected(String var1, Object[] var2) {
    }

    public void onDisconnect(DisconnectS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onGameJoin(GameJoinS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onPlayerMove(PlayerMoveC2SPacket var1) {
        this.onPacketError(var1);
    }

    public void onChunkBlockUpdate(ChunkBlockUpdateS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onPlayerAction(PlayerActionC2SPacket var1) {
        this.onPacketError(var1);
    }

    public void onBlockUpdate(BlockUpdateS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onPlayerSpawn(PlayerSpawnS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onEntity(class_691 var1) {
        this.onPacketError(var1);
    }

    public void onEntityPosition(EntityPositionChangeS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onPlayerInteractBlock(PlayerInteractBlockC2SPacket var1) {
        this.onPacketError(var1);
    }

    public void onUpdateSelectedSlot(UpdateSelectedSlotC2SPacket var1) {
        this.onPacketError(var1);
    }

    public void onEntitiesDestroy(DestroyEntityS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onItemPickupAnimation(ItemCollectS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onChatMessage(ChatMessageS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onEntitySpawn(EntitySpawnS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onEntityAnimation(class_645 var1) {
        this.onPacketError(var1);
    }

    public void onClientCommand(ClientCommandC2SPacket var1) {
        this.onPacketError(var1);
    }

    public void onHello(HelloC2SPacket var1) {
        this.onPacketError(var1);
    }

    public void onHello(LoginHelloS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onKey(LoginKeyC2SPacket var1) {
        this.onPacketError(var1);
    }

    public void method_1851(class_642 var1) {
        this.onPacketError(var1);
    }

    public void onWorldTimeUpdate(WorldTimeUpdateS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onPlayerSpawnPosition(PlayerSpawnPositionChangeS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onEntityVelocityUpdate(EntityVelocityChangeS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onEntityTrackerUpdate(EntityTrackerUpdateS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onEntityAttach(EntityAttachS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onPlayerInteractEntity(PlayerInteractEntityC2SPacket var1) {
        this.onPacketError(var1);
    }

    public void onEntityStatus(EntityStatusS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onHealthUpdate(HealthUpdateS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onPlayerRespawn(PlayerRespawnS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onExplosion(ExplosionS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onOpenScreen(OpenScreenS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onCloseHandledScreen(CloseHandledScreenS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onClickSlot(ClickSlotC2SPacket var1) {
        this.onPacketError(var1);
    }

    public void onScreenHandlerSlotUpdate(ScreenHandlerSlotUpdateS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onInventory(InventoryS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onSignUpdate(SignUpdateS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onScreenHandlerPropertyUpdate(ScreenHandlerPropertyUpdateS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onEntityEquipmentUpdate(EntityEquipmentUpdateS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void method_1863(class_654 var1) {
        this.onPacketError(var1);
    }

    public void onPaintingSpawn(PaintingSpawnS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onBlockEvent(BlockEventS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onStatistics(StatisticsS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void method_1873(class_665 var1) {
        this.onPacketError(var1);
    }

    public void onPlayerInput(class_1689 var1) {
        this.onPacketError(var1);
    }

    public void onGameStateChange(GameStateChangeS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onWeatherEntitySpawn(class_640 var1) {
        this.onPacketError(var1);
    }

    public void onMapUpdate(MapUpdateS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onWorldEvent(WorldEventS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void handleEmptyS2CPacket(EmptyS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onEntityStatusEffect(EntityStatusEffectS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onRemoveEntityStatusEffect(RemoveEntityStatusEffectS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onPlayerList(PlayerListS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onKeepAlive(KeepAliveS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onExperienceBarUpdate(class_716 var1) {
        this.onPacketError(var1);
    }

    public void onCreativeInventoryAction(CreativeInventoryActionC2SPacket var1) {
        this.onPacketError(var1);
    }

    public void onExperienceOrbSpawn(ExperienceOrbSpawnS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onButtonClick(ButtonClickC2SPacket var1) {
    }

    public void onCustomPayload(CustomPayloadC2SPacket var1) {
    }

    public void onEntityChangeHeadYaw(EntityChangeHeadYawS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onBlockEntityUpdate(BlockEntityUpdateS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onPlayerAbilities(PlayerAbilitiesS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onChatSuggestions(ChatSuggestionS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void method_1860(class_651 var1) {
        this.onPacketError(var1);
    }

    public void onPlaySound(PlaySoundS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onBlockBreakingProgress(BlockBreakingProgressS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onClientStatus(ClientStatusC2SPacket var1) {
    }

    public void method_1881(class_687 var1) {
        this.onPacketError(var1);
    }

    public boolean method_1918() {
        return false;
    }

    public void onScoreboardObjectiveUpdate(ScoreboardObjectiveUpdateS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onScoreboardPlayerUpdate(ScoreboardPlayerUpdateS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onScoreboardDisplay(ScoreboardDisplayS2CPacket var1) {
        this.onPacketError(var1);
    }

    public void onTeam(class_1539 var1) {
        this.onPacketError(var1);
    }

    public void onParticle(class_1536 var1) {
        this.onPacketError(var1);
    }

    public void onEntityAttributes(EntityAttributesS2CPacket var1) {
        this.onPacketError(var1);
    }
}

