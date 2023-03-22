package net.minecraft.world.level.block.entity;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.network.FilteredText;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

public class SignBlockEntity extends BlockEntity {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_TEXT_LINE_WIDTH = 90;
    private static final int TEXT_LINE_HEIGHT = 10;
    @Nullable
    private UUID playerWhoMayEdit;
    private SignText frontText;
    private SignText backText;
    private boolean isWaxed;

    public SignBlockEntity(BlockPos blockPos, BlockState blockState) {
        this(BlockEntityType.SIGN, blockPos, blockState);
    }

    public SignBlockEntity(BlockEntityType blockEntityType, BlockPos blockPos, BlockState blockState) {
        super(blockEntityType, blockPos, blockState);
        this.frontText = this.createDefaultSignText();
        this.backText = this.createDefaultSignText();
    }

    protected SignText createDefaultSignText() {
        return new SignText();
    }

    public boolean isFacingFrontText(Player player) {
        Block var3 = this.getBlockState().getBlock();
        if (var3 instanceof SignBlock signBlock) {
            double d = player.getX() - ((double)this.getBlockPos().getX() + 0.5);
            double e = player.getZ() - ((double)this.getBlockPos().getZ() + 0.5);
            float f = signBlock.getYRotationDegrees(this.getBlockState());
            float g = (float)(Mth.atan2(e, d) * 57.2957763671875) - 90.0F;
            return Mth.degreesDifferenceAbs(f, g) <= 90.0F;
        } else {
            return false;
        }
    }

    public SignText getTextFacingPlayer(Player player) {
        return this.getText(this.isFacingFrontText(player));
    }

    public SignText getText(boolean bl) {
        return bl ? this.frontText : this.backText;
    }

    public SignText getFrontText() {
        return this.frontText;
    }

    public SignText getBackText() {
        return this.backText;
    }

    public int getTextLineHeight() {
        return 10;
    }

    public int getMaxTextLineWidth() {
        return 90;
    }

    protected void saveAdditional(CompoundTag compoundTag) {
        super.saveAdditional(compoundTag);
        DataResult var10000 = SignText.DIRECT_CODEC.encodeStart(NbtOps.INSTANCE, this.frontText);
        Logger var10001 = LOGGER;
        Objects.requireNonNull(var10001);
        var10000.resultOrPartial(var10001::error).ifPresent((tag) -> {
            compoundTag.put("front_text", tag);
        });
        var10000 = SignText.DIRECT_CODEC.encodeStart(NbtOps.INSTANCE, this.backText);
        var10001 = LOGGER;
        Objects.requireNonNull(var10001);
        var10000.resultOrPartial(var10001::error).ifPresent((tag) -> {
            compoundTag.put("back_text", tag);
        });
        compoundTag.putBoolean("is_waxed", this.isWaxed);
    }

    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        DataResult var10000;
        Logger var10001;
        if (compoundTag.contains("front_text")) {
            var10000 = SignText.DIRECT_CODEC.parse(NbtOps.INSTANCE, compoundTag.getCompound("front_text"));
            var10001 = LOGGER;
            Objects.requireNonNull(var10001);
            var10000.resultOrPartial(var10001::error).ifPresent((signText) -> {
                this.frontText = signText;
            });
        }

        if (compoundTag.contains("back_text")) {
            var10000 = SignText.DIRECT_CODEC.parse(NbtOps.INSTANCE, compoundTag.getCompound("back_text"));
            var10001 = LOGGER;
            Objects.requireNonNull(var10001);
            var10000.resultOrPartial(var10001::error).ifPresent((signText) -> {
                this.backText = signText;
            });
        }

        this.isWaxed = compoundTag.getBoolean("is_waxed");
    }

    public void updateSignText(Player player, boolean bl, List<FilteredText> list) {
        if (!this.isWaxed() && player.getUUID().equals(this.getPlayerWhoMayEdit())) {
            this.updateText((signText) -> {
                return this.setMessages(player, list, signText);
            }, bl);
        } else {
            LOGGER.warn((String)"Player {} just tried to change non-editable sign", (Object)player.getName().getString());
        }
    }

    public boolean updateText(UnaryOperator<SignText> unaryOperator, boolean bl) {
        SignText signText = this.getText(bl);
        return this.setText((SignText)unaryOperator.apply(signText), bl);
    }

    private SignText setMessages(Player player, List<FilteredText> list, SignText signText) {
        for(int i = 0; i < list.size(); ++i) {
            FilteredText filteredText = (FilteredText)list.get(i);
            Style style = signText.getMessage(i, player.isTextFilteringEnabled()).getStyle();
            if (player.isTextFilteringEnabled()) {
                signText = signText.setMessage(i, Component.literal(filteredText.filteredOrEmpty()).setStyle(style));
            } else {
                signText = signText.setMessage(i, Component.literal(filteredText.raw()).setStyle(style), Component.literal(filteredText.filteredOrEmpty()).setStyle(style));
            }
        }

        return signText;
    }

    public boolean setText(SignText signText, boolean bl) {
        return bl ? this.setFrontText(signText) : this.setBackText(signText);
    }

    private boolean setBackText(SignText signText) {
        if (signText != this.backText) {
            this.backText = signText;
            this.markUpdated();
            return true;
        } else {
            return false;
        }
    }

    private boolean setFrontText(SignText signText) {
        if (signText != this.frontText) {
            this.frontText = signText;
            this.markUpdated();
            return true;
        } else {
            return false;
        }
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }

    public boolean onlyOpCanSetNbt() {
        return true;
    }

    public void setAllowedPlayerEditor(@Nullable UUID uUID) {
        this.playerWhoMayEdit = uUID;
    }

    @Nullable
    public UUID getPlayerWhoMayEdit() {
        return this.playerWhoMayEdit;
    }

    private void markUpdated() {
        this.setChanged();
        this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
    }

    public boolean isWaxed() {
        return this.isWaxed;
    }

    public boolean setWaxed(boolean bl) {
        if (this.isWaxed != bl) {
            this.isWaxed = bl;
            this.markUpdated();
            return true;
        } else {
            return false;
        }
    }

    public boolean playerIsTooFarAwayToEdit(UUID uUID) {
        Player player = this.level.getPlayerByUUID(uUID);
        return player == null || player.distanceToSqr((double)this.getBlockPos().getX(), (double)this.getBlockPos().getY(), (double)this.getBlockPos().getZ()) > 64.0;
    }

    public static void tick(Level level, BlockPos blockPos, BlockState blockState, SignBlockEntity signBlockEntity) {
        UUID uUID = signBlockEntity.getPlayerWhoMayEdit();
        if (uUID != null) {
            signBlockEntity.clearInvalidPlayerWhoMayEdit(signBlockEntity, level, uUID);
        }

    }

    private void clearInvalidPlayerWhoMayEdit(SignBlockEntity signBlockEntity, Level level, UUID uUID) {
        if (signBlockEntity.playerIsTooFarAwayToEdit(uUID)) {
            signBlockEntity.setAllowedPlayerEditor((UUID)null);
        }

    }
}

