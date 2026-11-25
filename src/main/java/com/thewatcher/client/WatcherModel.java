package com.thewatcher.client;

import com.thewatcher.client.mesh.Bone;
import com.thewatcher.client.mesh.MeshBuilder;
import com.thewatcher.client.mesh.WatcherSkeleton;
import com.thewatcher.entity.WatcherEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

/**
 * Draws the Watcher's smooth skinned mesh ({@link WatcherSkeleton}) instead of vanilla boxes.
 * Each bone is transformed exactly like a vanilla ModelPart, then its triangles are streamed
 * straight into the vertex consumer with smooth per-vertex normals.
 */
@Environment(EnvType.CLIENT)
public class WatcherModel extends EntityModel<WatcherEntity> {
    private final WatcherSkeleton skeleton = new WatcherSkeleton();
    private final Quaternionf rot = new Quaternionf();
    private final Vector4f pos = new Vector4f();
    private final Vector3f nrm = new Vector3f();

    @Override
    public void setAngles(WatcherEntity entity, float limbAngle, float limbDistance, float animationProgress,
                          float headYaw, float headPitch) {
        skeleton.pose(limbAngle, limbDistance, animationProgress, headYaw, headPitch,
                entity.isHuntingClient(), entity.isScreaming(), entity.getId());
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        renderBone(skeleton.root, matrices, vertices, light, overlay, color);
    }

    private void renderBone(Bone bone, MatrixStack matrices, VertexConsumer vc, int light, int overlay, int color) {
        matrices.push();
        matrices.translate((bone.px + bone.ox) / 16f, (bone.py + bone.oy) / 16f, (bone.pz + bone.oz) / 16f);
        if (bone.pitch != 0f || bone.yaw != 0f || bone.roll != 0f) {
            matrices.multiply(rot.rotationZYX(bone.roll, bone.yaw, bone.pitch));
        }

        if (bone.mesh.length > 0) {
            boolean scaled = bone.meshScaleX != 1f || bone.meshScaleY != 1f || bone.meshScaleZ != 1f;
            if (scaled) {
                matrices.push();
                matrices.scale(bone.meshScaleX, bone.meshScaleY, bone.meshScaleZ);
            }
            emit(bone.mesh, matrices.peek(), vc, light, overlay, color);
            if (scaled) matrices.pop();
        }

        for (Bone child : bone.children) {
            renderBone(child, matrices, vc, light, overlay, color);
        }
        matrices.pop();
    }

    private void emit(float[] mesh, MatrixStack.Entry entry, VertexConsumer vc, int light, int overlay, int color) {
        Matrix4f pm = entry.getPositionMatrix();
        Matrix3f nm = entry.getNormalMatrix();
        int a = color >>> 24, r = (color >> 16) & 0xFF, g = (color >> 8) & 0xFF, b = color & 0xFF;
        for (int i = 0; i < mesh.length; i += MeshBuilder.STRIDE) {
            pm.transform(pos.set(mesh[i] / 16f, mesh[i + 1] / 16f, mesh[i + 2] / 16f, 1f));
            nm.transform(nrm.set(mesh[i + 5], mesh[i + 6], mesh[i + 7])).normalize();
            float shade = mesh[i + 8];  // baked shadows (sockets, creases, mouth) + tint (hair)
            int c = (a << 24)
                    | (Math.min(255, (int) (r * shade)) << 16)
                    | (Math.min(255, (int) (g * shade)) << 8)
                    | Math.min(255, (int) (b * shade));
            vc.vertex(pos.x(), pos.y(), pos.z(), c, mesh[i + 3], mesh[i + 4], overlay, light,
                    nrm.x(), nrm.y(), nrm.z());
        }
    }
}
