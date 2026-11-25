package com.thewatcher.client;

import com.thewatcher.entity.WatcherEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Renders the sculpted 3D mesh. No shadow; the eyes glow in the dark. */
@Environment(EnvType.CLIENT)
public class WatcherRenderer extends MobEntityRenderer<WatcherEntity, WatcherModel> {
    private static final RenderLayer GLOW = RenderLayer.getEyes(WatcherTextures.GLOW);

    public WatcherRenderer(EntityRendererFactory.Context context) {
        super(context, new WatcherModel(), 0.0f);
        this.addFeature(new EyesFeatureRenderer<WatcherEntity, WatcherModel>(this) {
            @Override
            public RenderLayer getEyesTexture() {
                return GLOW;
            }
        });
    }

    @Override
    public void render(WatcherEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        WatcherTextures.ensure();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public Identifier getTexture(WatcherEntity entity) {
        return WatcherTextures.SKIN;
    }
}
