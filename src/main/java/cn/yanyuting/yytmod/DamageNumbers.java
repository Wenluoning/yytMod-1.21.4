package cn.yanyuting.yytmod;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * 伤害数字：客户端比较实体每 tick 的血量差，掉血就在实体头顶弹出数字，向上飘并淡出。
 * 对应原 DamageShower 的效果。
 */
public final class DamageNumbers {
    public static boolean enabled = true;
    private static final Map<Integer, Float> LAST_HEALTH = new HashMap<>();
    private static final List<Num> NUMS = new ArrayList<>();
    private static final Random RANDOM = new Random();

    private static final class Num {
        final double x;
        final double y;
        final double z;
        final String text;
        final boolean crit;
        int age;
        final int life = 22;

        Num(double x, double y, double z, String text, boolean crit) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.text = text;
            this.crit = crit;
        }
    }

    private DamageNumbers() {
    }

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(DamageNumbers::tick);
        WorldRenderEvents.AFTER_TRANSLUCENT.register(DamageNumbers::render);
    }

    private static void tick(Minecraft mc) {
        if (mc.level == null) {
            LAST_HEALTH.clear();
            NUMS.clear();
            return;
        }
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity living)) {
                continue;
            }
            int id = living.getId();
            float hp = living.getHealth();
            Float prev = LAST_HEALTH.get(id);
            LAST_HEALTH.put(id, hp);
            if (prev != null && prev - hp > 0.01f && !living.isDeadOrDying()) {
                float dmg = prev - hp;
                String text = Math.abs(dmg - Math.round(dmg)) < 0.05f
                        ? String.valueOf(Math.round(dmg))
                        : String.format("%.1f", dmg);
                boolean crit = dmg >= 10.0f;
                NUMS.add(new Num(
                        living.getX() + (RANDOM.nextDouble() - 0.5) * 0.6,
                        living.getY() + living.getBbHeight() + 0.4,
                        living.getZ() + (RANDOM.nextDouble() - 0.5) * 0.6,
                        text,
                        crit));
            }
        }
        NUMS.removeIf(n -> ++n.age >= n.life);
    }

    private static void render(WorldRenderContext ctx) {
        if (!enabled || NUMS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource consumers = ctx.consumers();
        if (mc.player == null || consumers == null) {
            return;
        }
        PoseStack matrices = ctx.matrixStack();
        Camera camera = ctx.camera();
        Vec3 camPos = camera.getPosition();
        Font font = mc.font;

        for (Num n : NUMS) {
            float progress = (float) n.age / (float) n.life;
            double rise = progress * 1.4;
            double dx = n.x - camPos.x;
            double dy = n.y + rise - camPos.y;
            double dz = n.z - camPos.z;

            matrices.pushPose();
            matrices.translate(dx, dy, dz);
            matrices.mulPose(camera.rotation());
            matrices.scale(-0.025f, -0.025f, 0.025f);
            Matrix4f matrix = matrices.last().pose();

            Component text = Component.literal(n.text);
            float w = font.width(text);
            int alpha = (int) ((1.0f - progress) * 255.0f);
            int color = (alpha << 24) | (n.crit ? 0xFFFF55 : 0xFF5555);
            font.drawInBatch(text, -w / 2.0f, 0.0f, color, true, matrix, consumers,
                    Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
            matrices.popPose();
        }
    }
}
