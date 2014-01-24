package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.AuthToken;
import tv.twitch.ErrorCode;
import tv.twitch.broadcast.GameInfo;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.StreamInfo;

@Environment(EnvType.CLIENT)
public interface BroadcastController__Listener {
    void requestAuthTokenCallback(ErrorCode errorCode, AuthToken authToken);

    void loginCallback(ErrorCode errorCode);

    void getGameNameListCallback(ErrorCode errorCode, GameInfo[] gameInfos);

    void broadcastStateChanged(BroadcastController__State broadcastController__State);

    void loggedOut();

    void getStreamInfoCallback(StreamInfo streamInfo);

    void getIngestServersCallback(IngestList ingestList);

    void errorSubmittingFrame(ErrorCode errorCode);

    void broadcastStartCallback();

    void broadcastStopCallback();

    void broadcastStartFailed(ErrorCode errorCode);
}

