package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.AuthToken;
import tv.twitch.ErrorCode;
import tv.twitch.broadcast.GameInfo;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.StreamInfo;

@Environment(EnvType.CLIENT)
public interface class_1922 {
    void method_7192(ErrorCode errorCode, AuthToken authToken);

    void method_7191(ErrorCode errorCode);

    void method_7193(ErrorCode errorCode, GameInfo[] gameInfos);

    void method_7190(class_1921 enum_);

    void method_7189();

    void method_7195(StreamInfo streamInfo);

    void method_7194(IngestList ingestList);

    void method_7197(ErrorCode errorCode);

    void method_7196();

    void method_7198();

    void method_7199(ErrorCode errorCode);
}

