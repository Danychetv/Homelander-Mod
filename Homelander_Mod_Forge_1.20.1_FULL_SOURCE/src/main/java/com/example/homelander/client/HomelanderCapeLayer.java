package com.example.homelander.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.player.AbstractClientPlayer;

public class HomelanderCapeLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation CAPE_TEXTURE =
            new ResourceLocation("homelander", "textures/entity/homelander_cape.png");
    private final ModelPart cape;

    public HomelanderCapeLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("cape", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, 0.0F, -1.0F, 10.0F, 16.0F, 1.0F),
                net.minecraft.client.model.geom.PartPose.offset(0.0F, 0.0F, 2.0F));
        LayerDefinition layer = LayerDefinition.create(mesh, 64, 32);
        this.cape = layer.bakeRoot().getChild("cape");
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (player.isInvisible() || player.isCrouching()) return;
        if (!player.getInventory().getArmor(2).is(com.example.homelander.registry.ModItems.HOMELANDER_CHESTPLATE.get())) return;
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.0D, 0.125D);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(CAPE_TEXTURE));
        cape.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }
}
