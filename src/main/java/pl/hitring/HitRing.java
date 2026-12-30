package pl.hitring;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

public class HitRing implements ClientModInitializer {
    public static Config config;
    private static LivingEntity target;
    private static long hitTime;
    private boolean wasDown;

    @Override
    public void onInitializeClient() {
        config = Config.load();

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient && entity instanceof LivingEntity living) {
                target = living;
                hitTime = System.currentTimeMillis();
            }
            return ActionResult.PASS;
        });

        // klawisz 8 otwiera ustawienia
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean down = InputUtil.isKeyPressed(client.getWindow().getHandle(), GLFW.GLFW_KEY_8);
            if (down && !wasDown && client.currentScreen == null && client.player != null) {
                client.setScreen(new SettingsScreen());
            }
            wasDown = down;
        });

        WorldRenderEvents.AFTER_ENTITIES.register(this::render);
    }

    private void render(WorldRenderContext ctx) {
        if (!config.enabled || target == null || ctx.consumers() == null) return;
        long age = System.currentTimeMillis() - hitTime;
        if (!target.isAlive() || target.getWorld() != ctx.world() || age > config.seconds * 1000L) {
            target = null;
            return;
        }

        float delta = ctx.tickCounter().getTickDelta(false);
        Vec3d pos = target.getLerpedPos(delta).subtract(ctx.camera().getPos());
        var matrices = ctx.matrixStack();
        matrices.push();
        matrices.translate(pos.x, pos.y, pos.z);
        Matrix4f m = matrices.peek().getPositionMatrix();
        VertexConsumer buf = ctx.consumers().getBuffer(RenderLayer.getDebugQuads());

        float r = config.radius;
        float h = target.getHeight();
        // krag latajacy gora-dol + krag pod nogami
        float bob = (MathHelper.sin(age / 250f) + 1f) / 2f * h;
        ring(buf, m, bob, r, 0.08f, age, 220);
        ring(buf, m, 0.03f, r * 1.2f, 0.15f, age, 160);
        // fala po uderzeniu
        if (config.wave && age < 400) {
            float t = age / 400f;
            ring(buf, m, h / 2f, r + t * 1.5f, 0.12f, age, (int) (255 * (1 - t)));
        }
        matrices.pop();

        if (ctx.consumers() instanceof VertexConsumerProvider.Immediate immediate) {
            immediate.draw(RenderLayer.getDebugQuads());
        }
    }

    private void ring(VertexConsumer buf, Matrix4f m, float y, float r, float width, long age, int alpha) {
        int segments = 64;
        for (int i = 0; i < segments; i++) {
            float a1 = i * MathHelper.TAU / segments;
            float a2 = (i + 1) * MathHelper.TAU / segments;
            int rgb = color((float) i / segments + age / 1500f);
            vertex(buf, m, a1, r, y, rgb, alpha);
            vertex(buf, m, a2, r, y, rgb, alpha);
            vertex(buf, m, a2, r + width, y, rgb, alpha);
            vertex(buf, m, a1, r + width, y, rgb, alpha);
        }
    }

    private void vertex(VertexConsumer buf, Matrix4f m, float a, float r, float y, int rgb, int alpha) {
        buf.vertex(m, MathHelper.cos(a) * r, y, MathHelper.sin(a) * r)
           .color((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, alpha);
    }

    private int color(float t) {
        return switch (config.color) {
            case 1 -> 0xFF3030;
            case 2 -> 0x30FF60;
            case 3 -> 0x3090FF;
            case 4 -> 0xC040FF;
            default -> MathHelper.hsvToRgb(t % 1f, 0.9f, 1f);
        };
    }
}
