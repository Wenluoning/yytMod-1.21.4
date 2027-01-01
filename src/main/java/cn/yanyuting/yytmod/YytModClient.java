package cn.yanyuting.yytmod;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class YytModClient implements ClientModInitializer {
    private static KeyMapping sidebarKey;

    @Override
    public void onInitializeClient() {
        AutoSprint.init();
        EmojiChat.init();
        DamageNumbers.init();

        sidebarKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.yytmod.sidebar", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.yytmod"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (sidebarKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new SidebarScreen());
                }
            }
        });
    }
}
