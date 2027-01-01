package cn.yanyuting.yytmod;

import cn.yanyuting.yytmod.mixin.ChatScreenAccessor;
import cn.yanyuting.yytmod.mixin.ScreenInvoker;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * 聊天表情：聊天界面右下角加一个表情按钮，点开表情面板，点击表情插入聊天输入框。
 */
public final class EmojiChat {
    public static final String[] EMOJIS = {
            "😀", "😁", "😐", "😡", "😲", "😴", "🤕", "😵",
            "😜", "😏", "🥺", "🤔", "😭", "😘", "😋", "😂",
            "🤦", "😒", "😱", "👻", "👌", "👍", "👎", "➕"
    };

    private EmojiChat() {
    }

    public static void init() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof ChatScreen chat) {
                Button button = Button.builder(Component.literal("😀"), b ->
                                Minecraft.getInstance().setScreen(new EmojiScreen(chat)))
                        .bounds(scaledWidth - 26, scaledHeight - 46, 20, 20)
                        .build();
                ((ScreenInvoker) screen).callAddRenderableWidget(button);
            }
        });
    }

    public static final class EmojiScreen extends Screen {
        private final ChatScreen parent;

        public EmojiScreen(ChatScreen parent) {
            super(Component.literal("表情"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int cols = 8;
            int size = 22;
            int startX = (this.width - cols * size) / 2;
            int startY = this.height / 2 - 60;
            for (int i = 0; i < EMOJIS.length; i++) {
                final String emoji = EMOJIS[i];
                int x = startX + (i % cols) * size;
                int y = startY + (i / cols) * size;
                this.addRenderableWidget(
                        Button.builder(Component.literal(emoji), b -> this.insert(emoji))
                                .bounds(x, y, size - 2, size - 2)
                                .build()
                );
            }
        }

        private void insert(String emoji) {
            EditBox box = ((ChatScreenAccessor) this.parent).getInput();
            if (box != null) {
                box.setValue(box.getValue() + emoji);
            }
            if (this.minecraft != null) {
                this.minecraft.setScreen(this.parent);
            }
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }
}
