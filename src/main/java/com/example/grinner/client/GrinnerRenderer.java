package com.example.grinner.client;

import com.example.grinner.GrinnerEntity;
import com.example.grinner.GrinnerMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

public class GrinnerRenderer extends EntityRenderer<GrinnerEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(GrinnerMod.MODID, "textures/entity/grinner.png");
    private final GrinnerModel model = new GrinnerModel();

    public GrinnerRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.6F;
    }

    @Override
    public ResourceLocation getTextureLocation(GrinnerEntity entity) {
        return TEXTURE;
    }

    /** Поза для состояния. time: тики с начала состояния. */
    private GrinnerModel.Pose pose(GrinnerEntity e, int state, float time, float partial) {
        float seconds = time / 20F;
        float moved = e.walkAnimation.position(partial);
        float speed = Mth.clamp(e.walkAnimation.speed(partial) * 3F, 0F, 1F);
        return switch (state) {
            case GrinnerEntity.ROAR -> once("roar", seconds);
            case GrinnerEntity.DROP -> once("drop", seconds);
            case GrinnerEntity.RISE -> once("rise", seconds);
            case GrinnerEntity.ATTACK -> once("attack", seconds);
            case GrinnerEntity.CHASE -> model.clips.get("run").sample(0F)
                    .blend(model.clips.get("run").sample(moved * 0.11F), speed);
            default -> model.clips.get("idle").sample((e.tickCount + partial) / 60F)
                    .blend(model.clips.get("walk").sample(moved * 0.16F), speed);
        };
    }

    private GrinnerModel.Pose once(String name, float seconds) {
        GrinnerModel.Clip clip = model.clips.get(name);
        return clip.sample(seconds / clip.length());
    }

    @Override
    public void render(GrinnerEntity e, float yaw, float partial, PoseStack stack,
                       MultiBufferSource buffers, int light) {
        float now = e.tickCount + partial;
        float time = now - e.stateStart;
        GrinnerModel.Pose pose = pose(e, e.getState(), time, partial);
        if (time < 3F && e.stateStart > 0) { // резкий, но не мгновенный переход
            pose = pose(e, e.previousState, now - e.previousStateStart, partial)
                    .blend(pose, Mth.clamp(time / 3F, 0F, 1F));
        }

        // поворот головы за целью и жуткие подёргивания
        float body = Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot);
        float head = Mth.rotLerp(partial, e.yHeadRotO, e.yHeadRot);
        float look = Mth.clamp(Mth.wrapDegrees(head - body), -60F, 60F);
        int neck = model.bone("head");
        pose.rot[neck].premul(new Quaternionf().rotationY(-look * Mth.DEG_TO_RAD));
        int window = (e.tickCount + e.getId() * 13) / 4;
        int hash = Mth.murmurHash3Mixer(window * 31 + e.getId());
        if (e.getState() != GrinnerEntity.ROAR && Math.floorMod(hash, 9) == 0) {
            float side = (hash & 16) == 0 ? 1F : -1F;
            pose.rot[neck].rotateZ(side * 0.7F).rotateY(side * 0.25F);
        }

        model.skin(pose);

        stack.pushPose();
        stack.mulPose(Axis.YP.rotationDegrees(-body));
        if (e.deathTime > 0) {
            float fall = Math.min(1F, (e.deathTime + partial) / 14F);
            stack.mulPose(Axis.ZP.rotationDegrees(fall * fall * 90F));
        }
        PoseStack.Pose last = stack.last();
        int overlay = OverlayTexture.pack(OverlayTexture.u(0F), OverlayTexture.v(e.hurtTime > 0 || e.deathTime > 0));

        draw(buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), last, light, overlay, false, 0xFFFFFFFF);
        // глаза слабо светятся в темноте
        draw(buffers.getBuffer(RenderType.eyes(TEXTURE)), last, 0xF000F0, OverlayTexture.NO_OVERLAY,
                true, 0xFF606055);
        stack.popPose();
        super.render(e, yaw, partial, stack, buffers, light);
    }

    private void draw(VertexConsumer out, PoseStack.Pose pose, int light, int overlay,
                      boolean eyesOnly, int color) {
        for (int t = 0; t < model.eye.length; t++) {
            if (eyesOnly && !model.eye[t]) continue;
            // Minecraft рисует четырёхугольники, поэтому третья вершина повторяется
            for (int c = 0; c < 4; c++) {
                int corner = Math.min(c, 2);
                int v = model.tris[t * 3 + corner] * 3;
                out.addVertex(pose, model.outPos[v], model.outPos[v + 1], model.outPos[v + 2])
                        .setColor(color)
                        .setUv(model.uv[t * 6 + corner * 2], model.uv[t * 6 + corner * 2 + 1])
                        .setOverlay(overlay)
                        .setLight(light)
                        .setNormal(pose, model.outNormal[v], model.outNormal[v + 1], model.outNormal[v + 2]);
            }
        }
    }
}
