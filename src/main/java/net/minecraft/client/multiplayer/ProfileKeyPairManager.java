package net.minecraft.client.multiplayer;

import com.google.common.base.Strings;
import com.google.gson.JsonParser;
import com.mojang.authlib.exceptions.MinecraftClientException;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.minecraft.InsecurePublicKeyException.MissingException;
import com.mojang.authlib.yggdrasil.response.KeyPairResponse;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.PublicKey;
import java.time.DateTimeException;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.util.Crypt;
import net.minecraft.util.CryptException;
import net.minecraft.util.Signer;
import net.minecraft.world.entity.player.ProfileKeyPair;
import net.minecraft.world.entity.player.ProfilePublicKey;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ProfileKeyPairManager {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Path PROFILE_KEY_PAIR_DIR = Path.of("profilekeys");
    private final Path profileKeyPairPath;
    private final CompletableFuture<Optional<ProfilePublicKey>> publicKey;
    private final CompletableFuture<Optional<Signer>> signer;

    public ProfileKeyPairManager(UserApiService userApiService, UUID uUID, Path path) {
        this.profileKeyPairPath = path.resolve(PROFILE_KEY_PAIR_DIR).resolve(uUID + ".json");
        CompletableFuture<Optional<ProfileKeyPair>> completableFuture = this.readOrFetchProfileKeyPair(userApiService);
        this.publicKey = completableFuture.thenApply(optional -> optional.map(ProfileKeyPair::publicKey));
        this.signer = completableFuture.thenApply(optional -> optional.map(profileKeyPair -> Signer.from(profileKeyPair.privateKey(), "SHA256withRSA")));
    }

    private CompletableFuture<Optional<ProfileKeyPair>> readOrFetchProfileKeyPair(UserApiService userApiService) {
        return CompletableFuture.supplyAsync(() -> {
            Optional<ProfileKeyPair> optional = this.readProfileKeyPair().filter(profileKeyPair -> !profileKeyPair.publicKey().data().hasExpired());
            if (optional.isPresent() && !optional.get().dueRefresh()) {
                if (SharedConstants.IS_RUNNING_IN_IDE) {
                    return optional;
                }

                this.writeProfileKeyPair(null);
            }

            try {
                ProfileKeyPair profileKeyPair = this.fetchProfileKeyPair(userApiService);
                this.writeProfileKeyPair(profileKeyPair);
                return Optional.of(profileKeyPair);
            } catch (IOException | CryptException | MinecraftClientException exception) {
                LOGGER.error("Failed to retrieve profile key pair", exception);
                this.writeProfileKeyPair(null);
                return optional;
            }
        }, Util.backgroundExecutor());
    }

    private Optional<ProfileKeyPair> readProfileKeyPair() {
        if (Files.notExists(this.profileKeyPairPath)) {
            return Optional.empty();
        }

        try (BufferedReader bufferedReader = Files.newBufferedReader(this.profileKeyPairPath)) {
            return ProfileKeyPair.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(bufferedReader)).result();
        } catch (Exception exception) {
            LOGGER.error("Failed to read profile key pair file {}", this.profileKeyPairPath, exception);
            return Optional.empty();
        }
    }

    private void writeProfileKeyPair(@Nullable ProfileKeyPair profileKeyPair) {
        try {
            Files.deleteIfExists(this.profileKeyPairPath);
        } catch (IOException iOException) {
            LOGGER.error("Failed to delete profile key pair file {}", this.profileKeyPairPath, iOException);
        }

        if (profileKeyPair != null) {
            if (SharedConstants.IS_RUNNING_IN_IDE) {
                ProfileKeyPair.CODEC.encodeStart(JsonOps.INSTANCE, profileKeyPair).result().ifPresent(jsonElement -> {
                    try {
                        Files.createDirectories(this.profileKeyPairPath.getParent());
                        Files.writeString(this.profileKeyPairPath, jsonElement.toString());
                    } catch (Exception exception) {
                        LOGGER.error("Failed to write profile key pair file {}", this.profileKeyPairPath, exception);
                    }
                });
            }
        }
    }

    private ProfileKeyPair fetchProfileKeyPair(UserApiService userApiService) throws CryptException, IOException {
        KeyPairResponse keyPairResponse = userApiService.getKeyPair();
        if (keyPairResponse != null) {
            ProfilePublicKey.Data data = parsePublicKey(keyPairResponse);
            return new ProfileKeyPair(
                Crypt.stringToPemRsaPrivateKey(keyPairResponse.getPrivateKey()),
                ProfilePublicKey.createTrusted(data),
                Instant.parse(keyPairResponse.getRefreshedAfter())
            );
        } else {
            throw new IOException("Could not retrieve profile key pair");
        }
    }

    private static ProfilePublicKey.Data parsePublicKey(KeyPairResponse keyPairResponse) throws CryptException {
        if (!Strings.isNullOrEmpty(keyPairResponse.getPublicKey())
            && keyPairResponse.getPublicKeySignature() != null
            && keyPairResponse.getPublicKeySignature().array().length != 0) {
            try {
                Instant instant = Instant.parse(keyPairResponse.getExpiresAt());
                PublicKey publicKey = Crypt.stringToRsaPublicKey(keyPairResponse.getPublicKey());
                ByteBuffer byteBuffer = keyPairResponse.getPublicKeySignature();
                return new ProfilePublicKey.Data(instant, publicKey, byteBuffer.array());
            } catch (DateTimeException | IllegalArgumentException runtimeException) {
                throw new CryptException(runtimeException);
            }
        } else {
            throw new CryptException(new MissingException());
        }
    }

    @Nullable
    public Signer signer() {
        return this.signer.join().orElse(null);
    }

    public Optional<ProfilePublicKey> profilePublicKey() {
        return this.publicKey.join();
    }

    public Optional<ProfilePublicKey.Data> profilePublicKeyData() {
        return this.profilePublicKey().map(ProfilePublicKey::data);
    }
}

