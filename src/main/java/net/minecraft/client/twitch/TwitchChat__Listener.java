package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.chat.ChatMessage;
import tv.twitch.chat.ChatUserInfo;

@Environment(EnvType.CLIENT)
public interface TwitchChat__Listener {
    void m_33464417(ChatMessage[] chatMessages);

    void m_89307965(ChatUserInfo[] chatUserInfos, ChatUserInfo[] chatUserInfos2, ChatUserInfo[] chatUserInfos3);

    void m_65661045();

    void m_94130900();

    void m_26597290();
}

