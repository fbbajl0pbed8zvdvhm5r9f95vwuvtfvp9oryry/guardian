package net.minecraft.world.level.block.entity;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class SignBlockEntity extends BlockEntity {
    private final Component[] messages;
    private boolean isEditable;
    private Player playerWhoMayEdit;
    private final FormattedCharSequence[] renderMessages;
    private DyeColor color;

    public SignBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityType.SIGN, blockPos, blockState);
        this.messages = new Component[]{TextComponent.EMPTY, TextComponent.EMPTY, TextComponent.EMPTY, TextComponent.EMPTY};
        this.isEditable = true;
        this.renderMessages = new FormattedCharSequence[4];
        this.color = DyeColor.BLACK;
    }

    public CompoundTag save(CompoundTag compoundTag) {
        super.save(compoundTag);

        for(int i = 0; i < 4; ++i) {
            String string = Component.Serializer.toJson(this.messages[i]);
            compoundTag.putString("Text" + (i + 1), string);
        }

        compoundTag.putString("Color", this.color.getName());
        return compoundTag;
    }

    public void load(CompoundTag compoundTag) {
        this.isEditable = false;
        super.load(compoundTag);
        this.color = DyeColor.byName(compoundTag.getString("Color"), DyeColor.BLACK);

        for(int i = 0; i < 4; ++i) {
            String string = compoundTag.getString("Text" + (i + 1));
            Component component = this.deserializeTextSafe(string);
            if (this.level instanceof ServerLevel) {
                try {
                    this.messages[i] = ComponentUtils.updateForEntity(this.createCommandSourceStack((ServerPlayer)null), component, (Entity)null, 0);
                } catch (CommandSyntaxException var6) {
                    this.messages[i] = component;
                }
            } else {
                this.messages[i] = component;
            }

            this.renderMessages[i] = null;
        }

    }

    private Component deserializeTextSafe(String string) {
        try {
            Component component = Component.Serializer.fromJson(string);
            if (component != null) {
                return component;
            }
        } catch (Exception var3) {
        }

        return TextComponent.EMPTY;
    }

    @Environment(EnvType.CLIENT)
    public Component getMessage(int i) {
        return this.messages[i];
    }

    public void setMessage(int i, Component component) {
        this.messages[i] = component;
        this.renderMessages[i] = null;
    }

    @Nullable
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return new ClientboundBlockEntityDataPacket(this.worldPosition, 9, this.getUpdateTag());
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public FormattedCharSequence getRenderMessage(int i, Function<Component, FormattedCharSequence> function) {
        if (this.renderMessages[i] == null && this.messages[i] != null) {
            this.renderMessages[i] = (FormattedCharSequence)function.apply(this.messages[i]);
        }

        return this.renderMessages[i];
    }

    public CompoundTag getUpdateTag() {
        return this.save(new CompoundTag());
    }

    public boolean onlyOpCanSetNbt() {
        return true;
    }

    public boolean isEditable() {
        return this.isEditable;
    }

    public void setAllowedPlayerEditor(Player player) {
        this.playerWhoMayEdit = player;
    }

    @Environment(EnvType.CLIENT)
    public void setEditable(boolean bl) {
        this.isEditable = bl;
        if (!bl) {
            this.playerWhoMayEdit = null;
        }

    }

    public Player getPlayerWhoMayEdit() {
        return this.playerWhoMayEdit;
    }

    public boolean executeClickCommands(Player player) {
        Component[] var2 = this.messages;
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            Component component = var2[var4];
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

    public CommandSourceStack createCommandSourceStack(@Nullable ServerPlayer serverPlayer) {
        String string = serverPlayer == null ? "Sign" : serverPlayer.getName().getString();
        Component component = serverPlayer == null ? new TextComponent("Sign") : serverPlayer.getDisplayName();
        return new CommandSourceStack(CommandSource.NULL, Vec3.atCenterOf(this.worldPosition), Vec2.ZERO, (ServerLevel)this.level, 2, string, (Component)component, this.level.getServer(), serverPlayer);
    }

    public DyeColor getColor() {
        return this.color;
    }

    public boolean setColor(DyeColor dyeColor) {
        if (dyeColor != this.getColor()) {
            this.color = dyeColor;
            this.setChanged();
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
            return true;
        } else {
            return false;
        }
    }
}

