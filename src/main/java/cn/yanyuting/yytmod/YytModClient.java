package cn.yanyuting.yytmod;

import net.fabricmc.api.ClientModInitializer;

public final class YytModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AutoSprint.init();
        EmojiChat.init();
    }
}
