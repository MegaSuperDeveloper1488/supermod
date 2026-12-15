package com.example.grinner.client;

import com.example.grinner.GrinnerMod;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Гладкая 3D-сетка со скелетом. Данные лежат в assets/grinner/geo. */
public class GrinnerModel {
    public static class Pose {
        final Quaternionf[] rot;
        final Vector3f hips = new Vector3f();

        Pose(int bones) {
            rot = new Quaternionf[bones];
            for (int i = 0; i < bones; i++) rot[i] = new Quaternionf();
        }

        Pose blend(Pose other, float t) {
            Pose out = new Pose(rot.length);
            for (int i = 0; i < rot.length; i++) rot[i].nlerp(other.rot[i], t, out.rot[i]);
            hips.lerp(other.hips, t, out.hips);
            return out;
        }
    }

    record Clip(float length, boolean loop, Pose[] frames) {
        /** t: 0..1 */
        Pose sample(float t) {
            int n = frames.length;
            t = loop ? t - (float) Math.floor(t) : Math.max(0, Math.min(1, t));
            float f = t * (loop ? n : n - 1);
            int a = Math.min((int) f, n - 1);
            int b = loop ? (a + 1) % n : Math.min(a + 1, n - 1);
            return frames[a].blend(frames[b], f - a);
        }
    }

    final String[] names;
    final int[] parent;
    final Vector3f[] pivot;
    final Map<String, Clip> clips = new HashMap<>();

    float[] pos, normal, weight;
    int[] bone1, bone2;
    int[] tris;
    float[] uv;
    boolean[] eye;

    // результат скиннинга
    float[] outPos, outNormal;

    private static InputStream open(String path) throws IOException {
        return Minecraft.getInstance().getResourceManager()
                .open(ResourceLocation.fromNamespaceAndPath(GrinnerMod.MODID, path));
    }

    public GrinnerModel() {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(open("geo/model.bin")))) {
            int bones = in.readInt();
            names = new String[bones];
            parent = new int[bones];
            pivot = new Vector3f[bones];
            for (int i = 0; i < bones; i++) {
                names[i] = in.readUTF();
                parent[i] = in.readInt();
                pivot[i] = new Vector3f(in.readFloat(), in.readFloat(), in.readFloat());
            }
            int verts = in.readInt();
            pos = new float[verts * 3];
            normal = new float[verts * 3];
            outPos = new float[verts * 3];
            outNormal = new float[verts * 3];
            bone1 = new int[verts];
            bone2 = new int[verts];
            weight = new float[verts];
            for (int i = 0; i < verts; i++) {
                for (int k = 0; k < 3; k++) pos[i * 3 + k] = in.readFloat();
                for (int k = 0; k < 3; k++) normal[i * 3 + k] = in.readFloat();
                bone1[i] = in.readUnsignedByte();
                bone2[i] = in.readUnsignedByte();
                weight[i] = in.readFloat();
            }
            int count = in.readInt();
            tris = new int[count * 3];
            uv = new float[count * 6];
            eye = new boolean[count];
            for (int i = 0; i < count; i++) {
                for (int k = 0; k < 3; k++) tris[i * 3 + k] = in.readInt();
                for (int k = 0; k < 6; k++) uv[i * 6 + k] = in.readFloat();
                eye[i] = in.readByte() == 1;
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось загрузить model.bin", e);
        }

        try (Reader reader = new InputStreamReader(open("geo/anims.json"), StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            for (String name : root.keySet()) {
                JsonObject clip = root.getAsJsonObject(name);
                JsonArray frames = clip.getAsJsonArray("frames");
                Pose[] poses = new Pose[frames.size()];
                for (int i = 0; i < poses.length; i++) {
                    JsonObject frame = frames.get(i).getAsJsonObject();
                    Pose p = new Pose(names.length);
                    JsonArray h = frame.getAsJsonArray("p");
                    p.hips.set(h.get(0).getAsFloat(), h.get(1).getAsFloat(), h.get(2).getAsFloat());
                    JsonArray q = frame.getAsJsonArray("q");
                    for (int b = 0; b < names.length; b++) {
                        JsonArray v = q.get(b).getAsJsonArray();
                        p.rot[b].set(v.get(0).getAsFloat(), v.get(1).getAsFloat(),
                                v.get(2).getAsFloat(), v.get(3).getAsFloat());
                    }
                    poses[i] = p;
                }
                clips.put(name, new Clip(clip.get("length").getAsFloat(), clip.get("loop").getAsBoolean(), poses));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось загрузить anims.json", e);
        }
    }

    int bone(String name) {
        for (int i = 0; i < names.length; i++) if (names[i].equals(name)) return i;
        return 0;
    }

    void skin(Pose pose) {
        Matrix4f[] m = new Matrix4f[names.length];
        for (int i = 0; i < names.length; i++) {
            m[i] = parent[i] < 0 ? new Matrix4f() : new Matrix4f(m[parent[i]]);
            if (names[i].equals("hips")) m[i].translate(pose.hips);
            Vector3f p = pivot[i];
            m[i].translate(p.x, p.y, p.z).rotate(pose.rot[i]).translate(-p.x, -p.y, -p.z);
        }
        Vector3f a = new Vector3f(), b = new Vector3f();
        for (int i = 0; i < weight.length; i++) {
            int j = i * 3;
            float w = weight[i];
            m[bone1[i]].transformPosition(pos[j], pos[j + 1], pos[j + 2], a);
            m[bone2[i]].transformPosition(pos[j], pos[j + 1], pos[j + 2], b);
            b.lerp(a, w);
            outPos[j] = b.x;
            outPos[j + 1] = b.y;
            outPos[j + 2] = b.z;
            m[bone1[i]].transformDirection(normal[j], normal[j + 1], normal[j + 2], a);
            m[bone2[i]].transformDirection(normal[j], normal[j + 1], normal[j + 2], b);
            b.lerp(a, w).normalize();
            outNormal[j] = b.x;
            outNormal[j + 1] = b.y;
            outNormal[j + 2] = b.z;
        }
    }
}
