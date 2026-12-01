package com.clouds_of_winter.shadow_of_killing_ex.client.renderer.entity.projectile;

import com.clouds_of_winter.shadow_of_killing_ex.client.model.projectile.StardemonBattleaxeModel;
import com.clouds_of_winter.shadow_of_killing_ex.entity.projectile.ThrownStardemonBattleaxe;
import com.clouds_of_winter.shadow_of_killing_ex.init.ModLayer;
import com.clouds_of_winter.shadow_of_killing_ex.ShadowofKillingEX;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class StardemonBattleaxeRenderer extends EntityRenderer<ThrownStardemonBattleaxe> {

    public static final ResourceLocation STARDEMON_BATTLEAXE_LOCATION = new ResourceLocation(ShadowofKillingEX.MOD_ID, "textures/entity/stardemon_battleaxe.png");

    private final StardemonBattleaxeModel model;

    public StardemonBattleaxeRenderer(EntityRendererProvider.Context p_174420_) {
        super(p_174420_);
        this.model = new StardemonBattleaxeModel(p_174420_.bakeLayer(ModLayer.STARDEMON_BATTLEAXE));
    }

    @Override
    public void render(ThrownStardemonBattleaxe entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {

        poseStack.pushPose();

        // 缩放
        poseStack.scale(0.55F, 0.55F, 0.55F);

        // 旋转
        float yRot = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) - 90.0F;
        float xRot = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot()) + 90.0F;
        poseStack.mulPose(Vector3f.YP.rotationDegrees(yRot));
        poseStack.mulPose(Vector3f.ZP.rotationDegrees(xRot));

        // 🔽 使用 entityCutout 支持透明
        VertexConsumer vertexConsumer = buffer.getBuffer(
                RenderType.entityTranslucent(getTextureLocation(entity))
        );

        model.renderToBuffer(poseStack, vertexConsumer, packedLight,
                OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }



    public ResourceLocation getTextureLocation(ThrownStardemonBattleaxe p_116109_) {
        return STARDEMON_BATTLEAXE_LOCATION;
    }

}
