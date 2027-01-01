package cn.yanyuting.yytmod;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.lwjgl.glfw.GLFW;

/**
 * 自动疾跑：按 R 切换开/关，HUD 左上角显示状态。
 */
public final class AutoSprint {
    public static boolean enabled = true;
    public static boolean showText = true;
    private static KeyMapping toggleKey;

    private AutoSprint() {
    }

    public static void init() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.yytmod.autosprint",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "key.categories.yytmod"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                enabled = !enabled;
                if (!enabled && client.player != null) {
                    client.player.setSprinting(false);
                }
            }
            if (enabled && client.screen == null && client.player != null) {
                LocalPlayer player = client.player;
                if (player.input.hasForwardImpulse()
                        && !player.isCrouching()
                        && !player.isUsingItem()
                        && player.getFoodData().getFoodLevel() > 6) {
                    player.setSprinting(true);
                }
            }
        });

        HudRenderCallback.EVENT.register((graphics, tickDelta) -> {
            if (!showText) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) {
                return;
            }
            String text = "自动疾跑(" + toggleKey.getTranslatedKeyMessage().getString() + ") " + (enabled ? "开" : "关");
            graphics.drawString(mc.font, text, 4, 4, 0xFFFFFF, true);
        });
    }
}
