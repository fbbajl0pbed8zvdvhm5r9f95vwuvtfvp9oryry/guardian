package net.minecraft.server.network.handler;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.handler.PacketHandler;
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
import net.minecraft.unmapped.C_06708326;
import net.minecraft.unmapped.C_42092314;
import net.minecraft.unmapped.C_83417865;

public interface ServerPlayPacketHandler extends PacketHandler {
    void handleArmSwing(ArmSwingC2SPacket armSwingC2SPacket);

    void handleChatMessage(ChatMessageC2SPacket chatMessageC2SPacket);

    void handleClientStatus(ClientStatusC2SPacket clientStatusC2SPacket);

    void handleClientSettings(ClientSettingsC2SPacket clientSettingsC2SPacket);

    void handleInventoryMenuConfirm(InventoryMenuConfirmC2SPacket inventoryMenuConfirmC2SPacket);

    void handleMenuClickButton(MenuClickButtonC2SPacket menuClickButtonC2SPacket);

    void handleInventoryMenuClickSlot(InventoryMenuClickSlotC2SPacket inventoryMenuClickSlotC2SPacket);

    void handlePlaceRecipe(PlaceRecipeC2SPacket placeRecipeC2SPacket);

    void handleCloseInventoryMenu(CloseInventoryMenuC2SPacket closeInventoryMenuC2SPacket);

    void handleCustomPayload(CustomPayloadC2SPacket customPayloadC2SPacket);

    void handleInteractEntity(PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket);

    void handleKeepAlive(KeepAliveC2SPacket keepAliveC2SPacket);

    void handlePlayerMove(PlayerMoveC2SPacket playerMoveC2SPacket);

    void handlePlayerAbilities(PlayerAbilitiesC2SPacket playerAbilitiesC2SPacket);

    void handlePlayerHandAction(PlayerHandActionC2SPacket playerHandActionC2SPacket);

    void handlePlayerMovementAction(PlayerMovementActionC2SPacket playerMovementActionC2SPacket);

    void handlePlayerInput(PlayerInputC2SPacket playerInputC2SPacket);

    void handleSelectSlot(SelectSlotC2SPacket selectSlotC2SPacket);

    void handleCreativeMenuSlot(CreativeMenuSlotC2SPacket creativeMenuSlotC2SPacket);

    void handleSignUpdate(SignUpdateC2SPacket signUpdateC2SPacket);

    void handlePlayerUseBlock(PlayerUseBlockC2SPacket playerUseBlockC2SPacket);

    void handlePlayerUseItem(PlayerUseItemC2SPacket playerUseItemC2SPacket);

    void handlePlayerSpectate(PlayerSpectateC2SPacket playerSpectateC2SPacket);

    void handleResourcePackResponse(ResourcePackC2SPacket resourcePackC2SPacket);

    void handleBoatPaddle(BoatPaddleC2SPacket boatPaddleC2SPacket);

    void handleVehicleMove(VehicleMoveC2SPacket vehicleMoveC2SPacket);

    void handleAcceptTeleport(AcceptTeleportC2SPacket acceptTeleportC2SPacket);

    void handleRecipeBookUpdate(RecipeBookUpdateC2SPacket recipeBookUpdateC2SPacket);

    void handleSeenAdvancements(SeenAdvancementsC2SPacket seenAdvancementsC2SPacket);

    void handleCommandSuggestions(CommandSuggestionsC2SPacket commandSuggestionsC2SPacket);

    void handleCommandBlock(CommandBlockC2SPacket commandBlockC2SPacket);

    void handleCommandBlockMinecart(CommandBlockMinecartC2SPacket commandBlockMinecartC2SPacket);

    void handlePickItem(PickItemC2SPacket pickItemC2SPacket);

    void handleRenameItem(RenameItemC2SPacket renameItemC2SPacket);

    void handleBeacon(BeaconC2SPacket beaconC2SPacket);

    void handleStructureBlock(StructureBlockC2SPacket structureBlockC2SPacket);

    void handleSelectTrade(SelectTradeC2SPacket selectTradeC2SPacket);

    void handleEditBook(EditBookC2SPacket editBookC2SPacket);

    void handleQueryEntityNbt(QueryEntityNbtC2SPacket queryEntityNbtC2SPacket);

    void handleQueryBlockEntityNbt(QueryBlockEntityNbtC2SPacket queryBlockEntityNbtC2SPacket);

    @Environment(EnvType.CLIENT)
    void m_43067844(C_83417865 c_83417865);

    void m_18154206(C_42092314 c_42092314);

    void m_20002956(C_06708326 c_06708326);
}

