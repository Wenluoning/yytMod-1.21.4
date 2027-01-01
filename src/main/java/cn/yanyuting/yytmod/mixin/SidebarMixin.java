package cn.yanyuting.yytmod.mixin;

import cn.yanyuting.yytmod.SidebarRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class SidebarMixin {
    @Inject(method = "displayScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void yytmod$displaySidebar(GuiGraphics graphics, Objective objective, CallbackInfo ci) {
        if (SidebarRenderer.enabled) {
            SidebarRenderer.render(graphics, objective);
            ci.cancel();
        }
    }
}
