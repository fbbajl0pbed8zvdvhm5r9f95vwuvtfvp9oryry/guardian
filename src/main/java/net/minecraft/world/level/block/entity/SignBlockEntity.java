package net.minecraft.world.level.block.entity;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class SignBlockEntity extends BlockEntity {
    private final Component[] messages = new Component[]{TextComponent.EMPTY, TextComponent.EMPTY, TextComponent.EMPTY, TextComponent.EMPTY};
    private boolean isEditable = true;
    private Player playerWhoMayEdit;
    private final FormattedCharSequence[] renderMessages = new FormattedCharSequence[4];
    private DyeColor color = DyeColor.BLACK;

    public SignBlockEntity() {
        super(BlockEntityType.SIGN);
    }

    @Override
    public CompoundTag save(CompoundTag compound) {
        super.save(compound);

        for (int i = 0; i < 4; i++) {
            String string = Component.Serializer.toJson(this.messages[i]);
            compound.putString("Text" + (i + 1), string);
        }

        compound.putString("Color", this.color.getName());
        return compound;
    }

    @Override
    public void load(BlockState blockState, CompoundTag compoundTag) {
        this.isEditable = false;
        super.load(blockState, compoundTag);
        this.color = DyeColor.byName(compoundTag.getString("Color"), DyeColor.BLACK);

        for (int i = 0; i < 4; i++) {
            String string = compoundTag.getString("Text" + (i + 1));
            Component component = Component.Serializer.fromJson(string.isEmpty() ? "\"\"" : string);
            if (this.level instanceof ServerLevel) {
                try {
                    this.messages[i] = ComponentUtils.updateForEntity(this.createCommandSourceStack(null), component, null, 0);
                } catch (CommandSyntaxException commandSyntaxException) {
                    this.messages[i] = component;
                }
            } else {
                this.messages[i] = component;
            }

            this.renderMessages[i] = null;
        }
    }

    @Environment(EnvType.CLIENT)
    public Component getMessage(int i) {
        return this.messages[i];
    }

    public void setMessage(int line, Component signText) {
        this.messages[line] = signText;
        this.renderMessages[line] = null;
    }

    /**
     * Retrieves packet to send to the client whenever this Tile Entity is resynced via World.notifyBlockUpdate. For modded TE's, this packet comes back to you clientside in {@link #onDataPacket}
     */
    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return new ClientboundBlockEntityDataPacket(this.worldPosition, 9, this.getUpdateTag());
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public FormattedCharSequence getRenderMessage(int i, Function<Component, FormattedCharSequence> function) {
        if (this.renderMessages[i] == null && this.messages[i] != null) {
            this.renderMessages[i] = function.apply(this.messages[i]);
        }

        return this.renderMessages[i];
    }

    /**
     * Get an NBT compound to sync to the client with SPacketChunkData, used for initial loading of the chunk or when many blocks change at once. This compound comes back to you clientside in {@link handleUpdateTag}
     */
    @Override
    public CompoundTag getUpdateTag() {
        return this.save(new CompoundTag());
    }

    /**
     * Checks if players can use this tile entity to access operator (permission level 2) commands either directly or indirectly, such as give or setblock. A similar method exists for entities at {@link net.minecraft.entity.Entity#ignoreItemEntityData()}.<p>For example, {@link net.minecraft.tileentity.TileEntitySign#onlyOpsCanSetNbt() signs} (player right-clicking) and {@link net.minecraft.tileentity.TileEntityCommandBlock#onlyOpsCanSetNbt() command blocks} are considered accessible.</p>@return true if this block entity offers ways for unauthorized players to use restricted commands
     */
    @Override
    public boolean onlyOpCanSetNbt() {
        return true;
    }

    public boolean isEditable() {
        return this.isEditable;
    }

    public void setAllowedPlayerEditor(Player player) {
        this.playerWhoMayEdit = player;
    }

    /**
     * Sets the sign's isEditable flag to the specified parameter.
     */
    @Environment(EnvType.CLIENT)
    public void setEditable(boolean isEditable) {
        this.isEditable = isEditable;
        if (!isEditable) {
            this.playerWhoMayEdit = null;
        }
    }

    public Player getPlayerWhoMayEdit() {
        return this.playerWhoMayEdit;
    }

    public boolean executeClickCommands(Player player) {
        for (Component component : this.messages) {
            Style style = component == null ? null : component.getStyle();
            if (style != null && style.getClickEvent() != null) {
                ClickEvent clickEvent = style.getClickEvent();
                if (clickEvent.getAction() == ClickEvent.Action.RUN_COMMAND) {
                    player.getServer().getCommands().performCommand(this.createCommandSourceStack((ServerPlayer)player), clickEvent.getValue());
                }
            }
        }

        return true;
    }

    public CommandSourceStack createCommandSourceStack(@Nullable ServerPlayer player) {
        String string = player == null ? "Sign" : player.getName().getString();
        Component component = player == null ? new TextComponent("Sign") : player.getDisplayName();
        return new CommandSourceStack(
            CommandSource.NULL, Vec3.atCenterOf(this.worldPosition), Vec2.ZERO, (ServerLevel)this.level, 2, string, component, this.level.getServer(), player
        );
    }

    public DyeColor getColor() {
        return this.color;
    }

    public boolean setColor(DyeColor color) {
        if (color != this.getColor()) {
            this.color = color;
            this.setChanged();
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
            return true;
        } else {
            return false;
        }
    }
}

