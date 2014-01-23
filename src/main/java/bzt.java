import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.AuthToken;
import tv.twitch.ErrorCode;
import tv.twitch.broadcast.GameInfo;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.StreamInfo;

@Environment(EnvType.CLIENT)
public interface bzt {
    void a(ErrorCode errorCode, AuthToken authToken);

    void a(ErrorCode errorCode);

    void a(ErrorCode errorCode, GameInfo[] gameInfos);

    void a(bzs enum_);

    void a();

    void a(StreamInfo streamInfo);

    void a(IngestList ingestList);

    void b(ErrorCode errorCode);

    void b();

    void c();

    void c(ErrorCode errorCode);
}

