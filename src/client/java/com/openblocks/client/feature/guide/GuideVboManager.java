package com.openblocks.client.feature.guide;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.openblocks.feature.guide.GuideBlockEntity;
import com.openblocks.feature.guide.GuideShape;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Manages cached {@link VertexBuffer} instances per Building Guide position and enforces strict VRAM cleanup.
 */
public final class GuideVboManager {
    private static final Map<CacheKey, CachedVbo> CACHE = new HashMap<>();

    private record CacheKey(ResourceKey<Level> dimension, BlockPos pos) {}

    private record CachedVbo(VertexBuffer vertexBuffer, int version) {}

    private GuideVboManager() {}

    public static @Nullable VertexBuffer getOrBuild(GuideBlockEntity guide) {
        if (!guide.isActive()) {
            release(guide.getBlockPos());
            return null;
        }

        BlockPos pos = guide.getBlockPos();
        if (guide.getLevel() == null) {
            return null;
        }
        CacheKey key = new CacheKey(guide.getLevel().dimension(), pos);
        int version = guide.getGeometryVersion();
        CachedVbo existing = CACHE.get(key);
        if (existing != null && existing.version() == version) {
            return existing.vertexBuffer();
        }

        if (existing != null) {
            existing.vertexBuffer().close();
            CACHE.remove(key);
        }

        List<GuideShape.Vec3iPos> points = guide.getShape().generatePoints(
            guide.getSizeX(),
            guide.getSizeY(),
            guide.getSizeZ()
        );
        if (points.isEmpty()) {
            return null;
        }

        int rgb = guide.getColor();
        int r = (rgb >>> 16) & 0xFF;
        int g = (rgb >>> 8) & 0xFF;
        int b = rgb & 0xFF;
        int a = 190;

        BufferBuilder builder = Tesselator.getInstance().begin(
            VertexFormat.Mode.DEBUG_LINES,
            DefaultVertexFormat.POSITION_COLOR
        );
        for (GuideShape.Vec3iPos p : points) {
            addWireBox(
                builder,
                p.x() + 0.05F, p.y() + 0.05F, p.z() + 0.05F,
                p.x() + 0.95F, p.y() + 0.95F, p.z() + 0.95F,
                r, g, b, a
            );
        }

        MeshData meshData = builder.build();
        if (meshData == null) {
            return null;
        }

        VertexBuffer vbo = new VertexBuffer(VertexBuffer.Usage.STATIC);
        vbo.bind();
        vbo.upload(meshData);
        VertexBuffer.unbind();

        CACHE.put(new CacheKey(key.dimension(), pos.immutable()), new CachedVbo(vbo, version));
        return vbo;
    }

    public static void release(BlockPos pos) {
        CACHE.entrySet().removeIf(entry -> {
            if (!entry.getKey().pos().equals(pos)) {
                return false;
            }
            entry.getValue().vertexBuffer().close();
            return true;
        });
    }

    public static void releaseChunk(ChunkPos chunkPos) {
        long targetChunk = chunkPos.toLong();
        CACHE.entrySet().removeIf(entry -> {
            if (ChunkPos.asLong(entry.getKey().pos()) != targetChunk) {
                return false;
            }
            entry.getValue().vertexBuffer().close();
            return true;
        });
    }

    public static void releaseAll() {
        for (CachedVbo cached : CACHE.values()) {
            cached.vertexBuffer().close();
        }
        CACHE.clear();
    }

    private static void addWireBox(
        BufferBuilder builder,
        float x0, float y0, float z0,
        float x1, float y1, float z1,
        int r, int g, int b, int a
    ) {
        line(builder, x0, y0, z0, x1, y0, z0, r, g, b, a);
        line(builder, x1, y0, z0, x1, y0, z1, r, g, b, a);
        line(builder, x1, y0, z1, x0, y0, z1, r, g, b, a);
        line(builder, x0, y0, z1, x0, y0, z0, r, g, b, a);

        line(builder, x0, y1, z0, x1, y1, z0, r, g, b, a);
        line(builder, x1, y1, z0, x1, y1, z1, r, g, b, a);
        line(builder, x1, y1, z1, x0, y1, z1, r, g, b, a);
        line(builder, x0, y1, z1, x0, y1, z0, r, g, b, a);

        line(builder, x0, y0, z0, x0, y1, z0, r, g, b, a);
        line(builder, x1, y0, z0, x1, y1, z0, r, g, b, a);
        line(builder, x1, y0, z1, x1, y1, z1, r, g, b, a);
        line(builder, x0, y0, z1, x0, y1, z1, r, g, b, a);
    }

    private static void line(
        BufferBuilder builder,
        float x0, float y0, float z0,
        float x1, float y1, float z1,
        int r, int g, int b, int a
    ) {
        builder.addVertex(x0, y0, z0).setColor(r, g, b, a);
        builder.addVertex(x1, y1, z1).setColor(r, g, b, a);
    }
}
