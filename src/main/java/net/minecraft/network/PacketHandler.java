package net.minecraft.network;

import net.minecraft.network.packet.AddEntityPacket;
import net.minecraft.network.packet.AddExperienceOrbPacket;
import net.minecraft.network.packet.AddGlobalEntityPacket;
import net.minecraft.network.packet.AddMobPacket;
import net.minecraft.network.packet.AddPaintingPacket;
import net.minecraft.network.packet.AddPlayerPacket;
import net.minecraft.network.packet.AttachEntityPacket;
import net.minecraft.network.packet.BlockEntityUpdatePacket;
import net.minecraft.network.packet.BlockEventPacket;
import net.minecraft.network.packet.BlockMiningProgressPacket;
import net.minecraft.network.packet.BlockUpdatePacket;
import net.minecraft.network.packet.BlocksUpdatePacket;
import net.minecraft.network.packet.ChatMessagePacket;
import net.minecraft.network.packet.ClientReplyPacket;
import net.minecraft.network.packet.ClientSettingsPacket;
import net.minecraft.network.packet.ClientStatusPacket;
import net.minecraft.network.packet.CloseInventoryMenuPacket;
import net.minecraft.network.packet.CommandSuggestionsPacket;
import net.minecraft.network.packet.CreativeMenuSlotPacket;
import net.minecraft.network.packet.CustomPayloadPacket;
import net.minecraft.network.packet.DisconnectPacket;
import net.minecraft.network.packet.EntityAnimationPacket;
import net.minecraft.network.packet.EntityAttributesPacket;
import net.minecraft.network.packet.EntityDataPacket;
import net.minecraft.network.packet.EntityEquipmentPacket;
import net.minecraft.network.packet.EntityEventPacket;
import net.minecraft.network.packet.EntityHeadAnglesPacket;
import net.minecraft.network.packet.EntityMovePacket;
import net.minecraft.network.packet.EntityPickupPacket;
import net.minecraft.network.packet.EntityRemoveStatusEffectPacket;
import net.minecraft.network.packet.EntityStatusEffectPacket;
import net.minecraft.network.packet.EntityTeleportPacket;
import net.minecraft.network.packet.EntityVelocityPacket;
import net.minecraft.network.packet.ExplosionPacket;
import net.minecraft.network.packet.GameEventPacket;
import net.minecraft.network.packet.HandshakePacket;
import net.minecraft.network.packet.InventoryMenuClickSlotPacket;
import net.minecraft.network.packet.InventoryMenuConfirmPacket;
import net.minecraft.network.packet.InventoryMenuContentPacket;
import net.minecraft.network.packet.InventoryMenuDataPacket;
import net.minecraft.network.packet.InventoryMenuSlotContentPacket;
import net.minecraft.network.packet.KeepAlivePacket;
import net.minecraft.network.packet.KeyPacket;
import net.minecraft.network.packet.LoginPacket;
import net.minecraft.network.packet.MapDataPacket;
import net.minecraft.network.packet.MenuClickButtonPacket;
import net.minecraft.network.packet.OpenInventoryMenuPacket;
import net.minecraft.network.packet.OpenSignEditorPacket;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.ParticlePacket;
import net.minecraft.network.packet.PingHostPacket;
import net.minecraft.network.packet.PlayerAbilitiesPacket;
import net.minecraft.network.packet.PlayerHandActionPacket;
import net.minecraft.network.packet.PlayerHealthPacket;
import net.minecraft.network.packet.PlayerInfoPacket;
import net.minecraft.network.packet.PlayerInputPacket;
import net.minecraft.network.packet.PlayerInteractEntityPacket;
import net.minecraft.network.packet.PlayerMovePacket;
import net.minecraft.network.packet.PlayerMovementActionPacket;
import net.minecraft.network.packet.PlayerRespawnPacket;
import net.minecraft.network.packet.PlayerSleepPacket;
import net.minecraft.network.packet.PlayerUsePacket;
import net.minecraft.network.packet.PlayerXpPacket;
import net.minecraft.network.packet.RemoveEntitiesPacket;
import net.minecraft.network.packet.ScoreboardDisplayPacket;
import net.minecraft.network.packet.ScoreboardObjectivePacket;
import net.minecraft.network.packet.ScoreboardScorePacket;
import net.minecraft.network.packet.SelectSlotPacket;
import net.minecraft.network.packet.SignUpdatePacket;
import net.minecraft.network.packet.SoundEventPacket;
import net.minecraft.network.packet.SpawnPointPacket;
import net.minecraft.network.packet.StatsPacket;
import net.minecraft.network.packet.TeamPacket;
import net.minecraft.network.packet.WorldChunkPacket;
import net.minecraft.network.packet.WorldChunksPacket;
import net.minecraft.network.packet.WorldEventPacket;
import net.minecraft.network.packet.WorldTimePacket;

public abstract class PacketHandler {
    public abstract boolean isServer();

    public void handleWorldChunk(WorldChunkPacket var1) {
    }

    public void handleUnknownPacket(Packet var1) {
    }

    public void onDisconnect(String var1, Object[] var2) {
    }

    public void handleDisconnect(DisconnectPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleLogin(LoginPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handlePlayerMove(PlayerMovePacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleBlocksUpdate(BlocksUpdatePacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handlePlayerHandAction(PlayerHandActionPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleBlockUpdate(BlockUpdatePacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleAddPlayer(AddPlayerPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleEntityMove(EntityMovePacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleEntityTeleport(EntityTeleportPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handlePlayerUse(PlayerUsePacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleSelectSlot(SelectSlotPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleRemoveEntities(RemoveEntitiesPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleEntityPickup(EntityPickupPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleChatMessage(ChatMessagePacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleAddEntity(AddEntityPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleEntityAnimation(EntityAnimationPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handlePlayerMovementAction(PlayerMovementActionPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleHandshake(HandshakePacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleKey(KeyPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleClientReply(ClientReplyPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleAddMob(AddMobPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleWorldTime(WorldTimePacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleSpawnPoint(SpawnPointPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleEntityVelocity(EntityVelocityPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleEntityData(EntityDataPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleAttachEntity(AttachEntityPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleInteractEntity(PlayerInteractEntityPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleEntityEvent(EntityEventPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handlePlayerHealth(PlayerHealthPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handlePlayerRespawn(PlayerRespawnPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleExplosion(ExplosionPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleOpenInventoryMenu(OpenInventoryMenuPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleCloseInventoryMenu(CloseInventoryMenuPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleInventoryMenuClickSlot(InventoryMenuClickSlotPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleInventoryMenuSlotContent(InventoryMenuSlotContentPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleInventoryMenuContent(InventoryMenuContentPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleSignBlockEntityUpdate(SignUpdatePacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleInventoryMenuData(InventoryMenuDataPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleEntityEquipment(EntityEquipmentPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleInventoryMenuConfirm(InventoryMenuConfirmPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleAddPainting(AddPaintingPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleBlockEvent(BlockEventPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleStats(StatsPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handlePlayerSleep(PlayerSleepPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handlePlayerInput(PlayerInputPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleGameEvent(GameEventPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleAddGlobalEntity(AddGlobalEntityPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleMapData(MapDataPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleWorldEvent(WorldEventPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handlePingHost(PingHostPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleEntityStatusEffect(EntityStatusEffectPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleEntityRemoveStatusEffect(EntityRemoveStatusEffectPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handlePlayerInfo(PlayerInfoPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleKeepAlive(KeepAlivePacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handlePlayerXp(PlayerXpPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleCreativeMenuSlot(CreativeMenuSlotPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleAddExperienceOrb(AddExperienceOrbPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleMenuClickButton(MenuClickButtonPacket var1) {
    }

    public void handleCustomPayload(CustomPayloadPacket var1) {
    }

    public void handleEntityHeadAngles(EntityHeadAnglesPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleBlockEntityUpdate(BlockEntityUpdatePacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handlePlayerAbilities(PlayerAbilitiesPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleCommandSuggestions(CommandSuggestionsPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleClientSettings(ClientSettingsPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleSoundEvent(SoundEventPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleBlockMiningProgress(BlockMiningProgressPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleClientStatus(ClientStatusPacket var1) {
    }

    public void handleWorldChunks(WorldChunksPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public boolean canRunOffMainThread() {
        return false;
    }

    public void handleScoreboardObjective(ScoreboardObjectivePacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleScoreboardScore(ScoreboardScorePacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleScoreboardDisplay(ScoreboardDisplayPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleTeam(TeamPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleParticle(ParticlePacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleEntityAttributes(EntityAttributesPacket var1) {
        this.handleUnknownPacket(var1);
    }

    public void handleOpenSignEditor(OpenSignEditorPacket var1) {
    }

    public boolean isDisconnected() {
        return false;
    }
}

