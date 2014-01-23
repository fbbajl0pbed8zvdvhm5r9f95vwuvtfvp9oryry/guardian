import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.chat.ChatMessage;
import tv.twitch.chat.ChatUserInfo;

@Environment(EnvType.CLIENT)
public interface bzx {
    void a(ChatMessage[] chatMessages);

    void a(ChatUserInfo[] chatUserInfos, ChatUserInfo[] chatUserInfos2, ChatUserInfo[] chatUserInfos3);

    void d();

    void e();

    void f();
}

