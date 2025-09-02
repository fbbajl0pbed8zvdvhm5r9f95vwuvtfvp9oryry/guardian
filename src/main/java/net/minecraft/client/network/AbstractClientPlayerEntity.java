package net.minecraft.client.network;

import com.mojang.authlib.GameProfile;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11901;
import net.minecraft.class_11902;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.passive.ParrotEntity;
import net.minecraft.entity.player.PlayerEntity;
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
public abstract class AbstractClientPlayerEntity extends PlayerEntity implements class_11901 {
    @Nullable
    private PlayerListEntry playerListEntry;
    private final boolean field_62644;
    private final class_11902 field_62645 = new class_11902();

    public AbstractClientPlayerEntity(ClientWorld clientWorld, GameProfile profile) {
        super(clientWorld, profile);
        this.field_62644 = "deadmau5".equals(this.getGameProfile().name());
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
        this.field_62645.method_74198(this.getPos(), this.getVelocity());
        super.tick();
    }

    protected void method_74312(float f) {
        this.field_62645.method_74196(f);
    }

    @Override
    public class_11902 method_74192() {
        return this.field_62645;
    }

    @Nullable
    @Override
    public Text method_74193() {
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
    public SkinTextures getSkinTextures() {
        PlayerListEntry playerListEntry = this.getPlayerListEntry();
        return playerListEntry == null ? DefaultSkinHelper.getSkinTextures(this.getUuid()) : playerListEntry.getSkinTextures();
    }

    @Nullable
    @Override
    public ParrotEntity.Variant method_74191(boolean bl) {
        return (bl ? this.method_74136() : this.method_74137()).orElse(null);
    }

    @Override
    public void tickRiding() {
        super.tickRiding();
        this.method_74192().method_74199();
    }

    @Override
    public void tickMovement() {
        this.method_74313();
        super.tickMovement();
    }

    protected void method_74313() {
        float g;
        if (this.isOnGround() && !this.isDead() && !this.isSwimming()) {
            g = Math.min(0.1F, (float)this.getVelocity().horizontalLength());
        } else {
            g = 0.0F;
        }

        this.method_74192().method_74203(g);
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
    public boolean method_74194() {
        return this.field_62644;
    }
}

