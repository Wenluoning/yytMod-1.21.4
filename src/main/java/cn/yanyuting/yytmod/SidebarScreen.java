package cn.yanyuting.yytmod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * 侧边栏拖动/设置界面：拖动侧边栏改偏移，E 键开关，ESC 关闭。
 */
public final class SidebarScreen extends Screen {
    private boolean dragging;
    private int lastX;
    private int lastY;

    public SidebarScreen() {
        super(Component.literal("侧边栏设置"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (this.dragging) {
            SidebarRenderer.offsetX += mouseX - this.lastX;
            SidebarRenderer.offsetY += mouseY - this.lastY;
        }
        this.lastX = mouseX;
        this.lastY = mouseY;
        graphics.drawString(this.font, "拖动侧边栏调整位置 | E 开关 | ESC 关闭", 10, 10, 0xFFFFFF, true);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (SidebarRenderer.contains(mouseX, mouseY)) {
            this.dragging = true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        this.dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_E) {
            SidebarRenderer.enabled = !SidebarRenderer.enabled;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
