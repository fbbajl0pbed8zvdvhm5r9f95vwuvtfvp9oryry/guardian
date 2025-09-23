package net.minecraft.client.network;

import com.mojang.authlib.GameProfile;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.passive.ParrotEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.item.Items;
import net.minecraft.scoreboard.ReadableScoreboardScore;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.number.StyledNumberFormat;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameMode;

@Environment(EnvType.CLIENT)
public abstract class AbstractClientPlayerEntity extends PlayerEntity implements ClientPlayerLikeEntity {
    @Nullable
    private PlayerListEntry playerListEntry;
    private final boolean deadmau5;
    private final ClientPlayerLikeState state = new ClientPlayerLikeState();

    public AbstractClientPlayerEntity(ClientWorld world, GameProfile profile) {
        super(world, profile);
        this.deadmau5 = "deadmau5".equals(this.getGameProfile().name());
    }

    @Nullable
    @Override
    public GameMode getGameMode() {
        PlayerListEntry playerListEntry = this.getPlayerListEntry();
        return playerListEntry != null ? playerListEntry.getGameMode() : null;
    }

    @Nullable
    protected PlayerListEntry getPlayerListEntry() {
        if (this.playerListEntry == null) {
            this.playerListEntry = MinecraftClient.getInstance().getNetworkHandler().getPlayerListEntry(this.getUuid());
        }

        return this.playerListEntry;
    }

    @Override
    public void tick() {
        this.state.tick(this.getEntityPos(), this.getVelocity());
        super.tick();
    }

    protected void addDistanceMoved(float distanceMoved) {
        this.state.addDistanceMoved(distanceMoved);
    }

    @Override
    public ClientPlayerLikeState getState() {
        return this.state;
    }

    @Nullable
    @Override
    public Text getMannequinName() {
        Scoreboard scoreboard = this.getEntityWorld().getScoreboard();
        ScoreboardObjective scoreboardObjective = scoreboard.getObjectiveForSlot(ScoreboardDisplaySlot.BELOW_NAME);
        if (scoreboardObjective != null) {
            ReadableScoreboardScore readableScoreboardScore = scoreboard.getScore(this, scoreboardObjective);
            Text text = ReadableScoreboardScore.getFormattedScore(readableScoreboardScore, scoreboardObjective.getNumberFormatOr(StyledNumberFormat.EMPTY));
            return Text.empty().append(text).append(ScreenTexts.SPACE).append(scoreboardObjective.getDisplayName());
        } else {
            return null;
        }
    }

    @Override
    public SkinTextures getSkin() {
        PlayerListEntry playerListEntry = this.getPlayerListEntry();
        return playerListEntry == null ? DefaultSkinHelper.getSkinTextures(this.getUuid()) : playerListEntry.getSkinTextures();
    }

    @Nullable
    @Override
    public ParrotEntity.Variant getShoulderParrotVariant(boolean leftShoulder) {
        return (leftShoulder ? this.getLeftShoulderParrotVariant() : this.getRightShoulderParrotVariant()).orElse(null);
    }

    @Override
    public void tickRiding() {
        super.tickRiding();
        this.getState().tickRiding();
    }

    @Override
    public void tickMovement() {
        this.tickPlayerMovement();
        super.tickMovement();
    }

    protected void tickPlayerMovement() {
        float g;
        if (this.isOnGround() && !this.isDead() && !this.isSwimming()) {
            g = Math.min(0.1F, (float)this.getVelocity().horizontalLength());
        } else {
            g = 0.0F;
        }

        this.getState().tickMovement(g);
    }

    public float getFovMultiplier(boolean firstPerson, float fovEffectScale) {
        float f = 1.0F;
        if (this.getAbilities().flying) {
            f *= 1.1F;
        }

        float g = this.getAbilities().getWalkSpeed();
        if (g != 0.0F) {
            float h = (float)this.getAttributeValue(EntityAttributes.MOVEMENT_SPEED) / g;
            f *= (h + 1.0F) / 2.0F;
        }

        if (this.isUsingItem()) {
            if (this.getActiveItem().isOf(Items.BOW)) {
                float i = Math.min(this.getItemUseTime() / 20.0F, 1.0F);
                f *= 1.0F - MathHelper.square(i) * 0.15F;
            } else if (firstPerson && this.isUsingSpyglass()) {
                return 0.1F;
            }
        }

        return MathHelper.lerp(fovEffectScale, 1.0F, f);
    }

    @Override
    public boolean hasExtraEars() {
        return this.deadmau5;
    }
}

