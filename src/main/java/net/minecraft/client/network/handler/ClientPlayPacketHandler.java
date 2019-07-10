package net.minecraft.client.network.handler;

import net.minecraft.network.handler.PacketHandler;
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
import net.minecraft.unmapped.C_03940885;
import net.minecraft.unmapped.C_08834914;
import net.minecraft.unmapped.C_20420733;
import net.minecraft.unmapped.C_24077952;
import net.minecraft.unmapped.C_36919255;
import net.minecraft.unmapped.C_58202347;
import net.minecraft.unmapped.C_64420968;
import net.minecraft.unmapped.C_95129113;

public interface ClientPlayPacketHandler extends PacketHandler {
    void handleAddEntity(AddEntityS2CPacket addEntityS2CPacket);

    void handleAddExperienceOrb(AddExperienceOrbS2CPacket addExperienceOrbS2CPacket);

    void handleAddGlobalEntity(AddGlobalEntityS2CPacket addGlobalEntityS2CPacket);

    void handleAddMob(AddMobS2CPacket addMobS2CPacket);

    void handleScoreboardObjective(ScoreboardObjectiveS2CPacket scoreboardObjectiveS2CPacket);

    void handleAddPainting(AddPaintingS2CPacket addPaintingS2CPacket);

    void handleAddPlayer(AddPlayerS2CPacket addPlayerS2CPacket);

    void handleEntityAnimation(EntityAnimationS2CPacket entityAnimationS2CPacket);

    void handleStats(StatsS2CPacket statsS2CPacket);

    void handleRecipe(RecipeS2CPacket recipeS2CPacket);

    void handleBlockMiningProgress(BlockMiningProgressS2CPacket blockMiningProgressS2CPacket);

    void handleOpenSignEditor(OpenSignEditorS2CPacket openSignEditorS2CPacket);

    void handleBlockEntityUpdate(BlockEntityUpdateS2CPacket blockEntityUpdateS2CPacket);

    void handleBlockEvent(BlockEventS2CPacket blockEventS2CPacket);

    void handleBlockUpdate(BlockUpdateS2CPacket blockUpdateS2CPacket);

    void handleChatMessage(ChatMessageS2CPacket chatMessageS2CPacket);

    void handleBlocksUpdate(BlocksUpdateS2CPacket blocksUpdateS2CPacket);

    void handleMapData(MapDataS2CPacket mapDataS2CPacket);

    void handleInventoryMenuConfirm(InventoryMenuConfirmS2CPacket inventoryMenuConfirmS2CPacket);

    void handleCloseInventoryMenu(CloseInventoryMenuS2CPacket closeInventoryMenuS2CPacket);

    void handleInventoryMenuContent(InventoryMenuContentS2CPacket inventoryMenuContentS2CPacket);

    void handleOpenInventoryMenu(OpenInventoryMenuS2CPacket openInventoryMenuS2CPacket);

    void handleInventoryMenuData(InventoryMenuDataS2CPacket inventoryMenuDataS2CPacket);

    void handleInventoryMenuSlotContent(InventoryMenuSlotContentS2CPacket inventoryMenuSlotContentS2CPacket);

    void handleCustomPayload(CustomPayloadS2CPacket customPayloadS2CPacket);

    void handleDisconnect(DisconnectS2CPacket disconnectS2CPacket);

    void handleEntityEvent(EntityEventS2CPacket entityEventS2CPacket);

    void handleAttachEntity(AttachEntityS2CPacket attachEntityS2CPacket);

    void handleEntityPassengers(EntityPassengersS2CPacket entityPassengersS2CPacket);

    void handleExplosion(ExplosionS2CPacket explosionS2CPacket);

    void handleGameEvent(GameEventS2CPacket gameEventS2CPacket);

    void handleKeepAlive(KeepAliveS2CPacket keepAliveS2CPacket);

    void handleWorldChunk(WorldChunkS2CPacket worldChunkS2CPacket);

    void handleForgetWorldChunk(ForgetWorldChunkS2CPacket forgetWorldChunkS2CPacket);

    void handleWorldEvent(WorldEventS2CPacket worldEventS2CPacket);

    void handleLogin(LoginS2CPacket loginS2CPacket);

    void handleEntityMove(EntityMoveS2CPacket entityMoveS2CPacket);

    void handlePlayerMove(PlayerMoveS2CPacket playerMoveS2CPacket);

    void handleParticle(ParticleS2CPacket particleS2CPacket);

    void handlePlayerAbilities(PlayerAbilitiesS2CPacket playerAbilitiesS2CPacket);

    void handlePlayerInfo(PlayerInfoS2CPacket playerInfoS2CPacket);

    void handleRemoveEntities(RemoveEntitiesS2CPacket removeEntitiesS2CPacket);

    void handleEntityRemoveStatusEffect(EntityRemoveStatusEffectS2CPacket entityRemoveStatusEffectS2CPacket);

    void handlePlayerRespawn(PlayerRespawnS2CPacket playerRespawnS2CPacket);

    void handleEntityHeadAngles(EntityHeadAnglesS2CPacket entityHeadAnglesS2CPacket);

    void handleSelectSlot(SelectSlotS2CPacket selectSlotS2CPacket);

    void handleScoreboardDisplay(ScoreboardDisplayS2CPacket scoreboardDisplayS2CPacket);

    void handleEntityData(EntityDataS2CPacket entityDataS2CPacket);

    void handleEntityVelocity(EntityVelocityS2CPacket entityVelocityS2CPacket);

    void handleEntityEquipment(EntityEquipmentS2CPacket entityEquipmentS2CPacket);

    void handlePlayerXp(PlayerXpS2CPacket playerXpS2CPacket);

    void handlePlayerHealth(PlayerHealthS2CPacket playerHealthS2CPacket);

    void handleTeam(TeamS2CPacket teamS2CPacket);

    void handleScoreboardScore(ScoreboardScoreS2CPacket scoreboardScoreS2CPacket);

    void handleSpawnPoint(SpawnPointS2CPacket spawnPointS2CPacket);

    void handleWorldTime(WorldTimeS2CPacket worldTimeS2CPacket);

    void handleSoundEvent(SoundEventS2CPacket soundEventS2CPacket);

    void m_64173721(C_58202347 c_58202347);

    void handleCustomSoundEvent(CustomSoundEventS2CPacket customSoundEventS2CPacket);

    void handleEntityPickup(EntityPickupS2CPacket entityPickupS2CPacket);

    void handleEntityTeleport(EntityTeleportS2CPacket entityTeleportS2CPacket);

    void handleEntityAttributes(EntityAttributesS2CPacket entityAttributesS2CPacket);

    void handleEntityStatusEffect(EntityStatusEffectS2CPacket entityStatusEffectS2CPacket);

    void handleTags(TagsS2CPacket tagsS2CPacket);

    void handlePlayerCombat(PlayerCombatS2CPacket playerCombatS2CPacket);

    void handleDifficulty(DifficultyS2CPacket difficultyS2CPacket);

    void handleCamera(CameraS2CPacket cameraS2CPacket);

    void handleWorldBorder(WorldBorderS2CPacket worldBorderS2CPacket);

    void handleTitles(TitlesS2CPacket titlesS2CPacket);

    void handleTabList(TabListS2CPacket tabListS2CPacket);

    void handleResourcePack(ResourcePackS2CPacket resourcePackS2CPacket);

    void handleBossEvent(BossEventS2CPacket bossEventS2CPacket);

    void handleItemCooldown(ItemCooldownS2CPacket itemCooldownS2CPacket);

    void handleVehicleMove(VehicleMoveS2CPacket vehicleMoveS2CPacket);

    void handleUpdateAdvancements(UpdateAdvancementsS2CPacket updateAdvancementsS2CPacket);

    void handleSelectAdvancementsTab(SelectAdvancementsTabS2CPacket selectAdvancementsTabS2CPacket);

    void handlePlaceRecipe(PlaceRecipeS2CPacket placeRecipeS2CPacket);

    void handleCommands(CommandsS2CPacket commandsS2CPacket);

    void handleStopSound(StopSoundS2CPacket stopSoundS2CPacket);

    void handleCommandSuggestions(CommandSuggestionsS2CPacket commandSuggestionsS2CPacket);

    void handleRecipes(RecipesS2CPacket recipesS2CPacket);

    void handleLookAt(LookAtS2CPacket lookAtS2CPacket);

    void handleNbtQuery(NbtQueryS2CPacket nbtQueryS2CPacket);

    void m_91406371(C_08834914 c_08834914);

    void m_94843379(C_95129113 c_95129113);

    void m_43248827(C_64420968 c_64420968);

    void m_74021905(C_24077952 c_24077952);

    void m_01069069(C_03940885 c_03940885);

    void m_15764923(C_20420733 c_20420733);

    void m_00518293(C_36919255 c_36919255);
}

