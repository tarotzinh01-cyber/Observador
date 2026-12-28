package com.reliquias.client;

import com.reliquias.Chefe;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class ModeloChefe extends HierarchicalModel<Chefe> {
    private final ModelPart root;

    public ModeloChefe(ModelPart root) {
        this.root = root;
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(Chefe chefe, float passo, float forca, float idade, float yaw, float pitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        ModelPart cabeca = root.getChild("head");
        cabeca.yRot = yaw * Mth.DEG_TO_RAD;
        cabeca.xRot = pitch * Mth.DEG_TO_RAD;
        float anda = Mth.cos(passo * 0.6F) * forca;
        float respira = Mth.sin(idade * 0.08F) * 0.08F;
        ModelPart direito = root.getChild("right_arm");
        ModelPart esquerdo = root.getChild("left_arm");
        root.getChild("right_leg").xRot = anda;
        root.getChild("left_leg").xRot = -anda;
        direito.xRot = -anda;
        esquerdo.xRot = anda;
        direito.zRot = 0.1F + respira;
        esquerdo.zRot = -0.1F - respira;
        if (attackTime > 0) {
            float golpe = Mth.sin(attackTime * Mth.PI) * 2.0F;
            direito.xRot -= golpe;
            esquerdo.xRot -= golpe;
        }
    }

    public static LayerDefinition colosso() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0,0).addBox(-4F,-8F,-4F,8F,8F,8F),
                PartPose.offset(0F,-1F,0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(32,0).addBox(-8.0F,0F,-4.5F,16F,13F,9F).texOffs(0,40).addBox(-9.0F,0F,-5.5F,18F,4F,11F).texOffs(0,56).addBox(-3F,4F,-6.0F,6F,6F,2F),
                PartPose.offset(0F,-1F,0F));
        PartDefinition right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(80,0).addBox(-7F,-2F,-3.5F,7F,17F,7F).texOffs(80,32).addBox(-8F,-3F,-4.5F,9F,5F,9F).texOffs(80,48).addBox(-7.5F,10F,-4.0F,8F,6F,8F),
                PartPose.offset(-8.0F,1F,0F));
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0,72).addBox(-3.0F,0F,-3.0F,6F,12F,6F).texOffs(32,72).addBox(-3.5F,8F,-4.5F,7F,4F,8F),
                PartPose.offset(-4.0F,12F,0F));
        PartDefinition left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(80,0).addBox(0F,-2F,-3.5F,7F,17F,7F).texOffs(80,32).addBox(-1F,-3F,-4.5F,9F,5F,9F).texOffs(80,48).addBox(-0.5F,10F,-4.0F,8F,6F,8F),
                PartPose.offset(8.0F,1F,0F));
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0,72).addBox(-3.0F,0F,-3.0F,6F,12F,6F).texOffs(32,72).addBox(-3.5F,8F,-4.5F,7F,4F,8F),
                PartPose.offset(4.0F,12F,0F));
        PartDefinition rocha0 = body.addOrReplaceChild("rocha0", CubeListBuilder.create().texOffs(56,96).addBox(0F,0F,0F,4F,6F,4F),
                PartPose.offsetAndRotation(-6F,-3F,2F,-0.2F,0.0F,0.15F));
        PartDefinition rocha1 = body.addOrReplaceChild("rocha1", CubeListBuilder.create().texOffs(56,96).addBox(0F,0F,0F,4F,8F,4F),
                PartPose.offsetAndRotation(2F,-5F,2F,-0.2F,0.4F,0.15F));
        PartDefinition rocha2 = body.addOrReplaceChild("rocha2", CubeListBuilder.create().texOffs(56,96).addBox(0F,0F,0F,4F,5F,4F),
                PartPose.offsetAndRotation(5F,-2F,2F,-0.2F,0.8F,0.15F));
        PartDefinition rocha3 = body.addOrReplaceChild("rocha3", CubeListBuilder.create().texOffs(56,96).addBox(0F,0F,0F,4F,4F,4F),
                PartPose.offsetAndRotation(-2F,-2F,2F,-0.2F,1.2000000000000002F,0.15F));
        PartDefinition queixo = head.addOrReplaceChild("queixo", CubeListBuilder.create().texOffs(0,96).addBox(-5F,-2F,-5F,10F,4F,4F),
                PartPose.offset(0F,0F,0F));
        PartDefinition presaa = head.addOrReplaceChild("presaa", CubeListBuilder.create().texOffs(40,96).addBox(-1F,-4F,0F,2F,4F,2F),
                PartPose.offset(-3F,0F,-6F));
        PartDefinition presab = head.addOrReplaceChild("presab", CubeListBuilder.create().texOffs(40,96).addBox(-1F,-4F,0F,2F,4F,2F),
                PartPose.offset(3F,0F,-6F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition rainha() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0,0).addBox(-4F,-8F,-4F,8F,8F,8F),
                PartPose.offset(0F,0F,0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(32,0).addBox(-4.0F,0F,-2.5F,8F,12F,5F).texOffs(0,40).addBox(-5.0F,0F,-3.5F,10F,4F,7F).texOffs(0,56).addBox(-3F,4F,-4.0F,6F,6F,2F),
                PartPose.offset(0F,0F,0F));
        PartDefinition right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(80,0).addBox(-3F,-2F,-1.5F,3F,16F,3F).texOffs(80,32).addBox(-4F,-3F,-2.5F,5F,5F,5F).texOffs(80,48).addBox(-3.5F,9F,-2.0F,4F,6F,4F),
                PartPose.offset(-4.0F,2F,0F));
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0,72).addBox(-1.5F,0F,-1.5F,3F,12F,3F).texOffs(32,72).addBox(-2.0F,8F,-3.0F,4F,4F,5F),
                PartPose.offset(-2.0F,12F,0F));
        PartDefinition left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(80,0).addBox(0F,-2F,-1.5F,3F,16F,3F).texOffs(80,32).addBox(-1F,-3F,-2.5F,5F,5F,5F).texOffs(80,48).addBox(-0.5F,9F,-2.0F,4F,6F,4F),
                PartPose.offset(4.0F,2F,0F));
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0,72).addBox(-1.5F,0F,-1.5F,3F,12F,3F).texOffs(32,72).addBox(-2.0F,8F,-3.0F,4F,4F,5F),
                PartPose.offset(2.0F,12F,0F));
        PartDefinition coroa0 = head.addOrReplaceChild("coroa0", CubeListBuilder.create().texOffs(56,96).addBox(-0.5F,-4F,-0.5F,1F,4F,1F),
                PartPose.offsetAndRotation(-4F,-8F,-2F,0F,0F,-0.16F));
        PartDefinition coroa1 = head.addOrReplaceChild("coroa1", CubeListBuilder.create().texOffs(56,96).addBox(-0.5F,-6F,-0.5F,1F,6F,1F),
                PartPose.offsetAndRotation(-2F,-8F,-2F,0F,0F,-0.08F));
        PartDefinition coroa2 = head.addOrReplaceChild("coroa2", CubeListBuilder.create().texOffs(56,96).addBox(-0.5F,-9F,-0.5F,1F,9F,1F),
                PartPose.offsetAndRotation(0F,-8F,-2F,0F,0F,0.0F));
        PartDefinition coroa3 = head.addOrReplaceChild("coroa3", CubeListBuilder.create().texOffs(56,96).addBox(-0.5F,-6F,-0.5F,1F,6F,1F),
                PartPose.offsetAndRotation(2F,-8F,-2F,0F,0F,0.08F));
        PartDefinition coroa4 = head.addOrReplaceChild("coroa4", CubeListBuilder.create().texOffs(56,96).addBox(-0.5F,-4F,-0.5F,1F,4F,1F),
                PartPose.offsetAndRotation(4F,-8F,-2F,0F,0F,0.16F));
        PartDefinition saia = body.addOrReplaceChild("saia", CubeListBuilder.create().texOffs(0,96).addBox(-6F,0F,-4F,12F,10F,8F),
                PartPose.offset(0F,12F,0F));
        PartDefinition cristal0 = body.addOrReplaceChild("cristal0", CubeListBuilder.create().texOffs(72,96).addBox(-1F,-14F,0F,2F,14F,2F),
                PartPose.offsetAndRotation(-7F,4F,5F,-0.2F,0F,-0.7F));
        PartDefinition cristal1 = body.addOrReplaceChild("cristal1", CubeListBuilder.create().texOffs(72,96).addBox(-1F,-14F,0F,2F,14F,2F),
                PartPose.offsetAndRotation(-4F,4F,5F,-0.2F,0F,-0.35F));
        PartDefinition cristal2 = body.addOrReplaceChild("cristal2", CubeListBuilder.create().texOffs(72,96).addBox(-1F,-14F,0F,2F,14F,2F),
                PartPose.offsetAndRotation(4F,4F,5F,-0.2F,0F,0.35F));
        PartDefinition cristal3 = body.addOrReplaceChild("cristal3", CubeListBuilder.create().texOffs(72,96).addBox(-1F,-14F,0F,2F,14F,2F),
                PartPose.offsetAndRotation(7F,4F,5F,-0.2F,0F,0.7F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition rei() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0,0).addBox(-4F,-8F,-4F,8F,8F,8F),
                PartPose.offset(0F,-1F,0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(32,0).addBox(-7.0F,0F,-4.0F,14F,13F,8F).texOffs(0,40).addBox(-8.0F,0F,-5.0F,16F,4F,10F).texOffs(0,56).addBox(-3F,4F,-5.5F,6F,6F,2F),
                PartPose.offset(0F,-1F,0F));
        PartDefinition right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(80,0).addBox(-6F,-2F,-3.0F,6F,17F,6F).texOffs(80,32).addBox(-7F,-3F,-4.0F,8F,5F,8F).texOffs(80,48).addBox(-6.5F,10F,-3.5F,7F,6F,7F),
                PartPose.offset(-7.0F,1F,0F));
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0,72).addBox(-2.5F,0F,-2.5F,5F,12F,5F).texOffs(32,72).addBox(-3.0F,8F,-4.0F,6F,4F,7F),
                PartPose.offset(-3.5F,12F,0F));
        PartDefinition left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(80,0).addBox(0F,-2F,-3.0F,6F,17F,6F).texOffs(80,32).addBox(-1F,-3F,-4.0F,8F,5F,8F).texOffs(80,48).addBox(-0.5F,10F,-3.5F,7F,6F,7F),
                PartPose.offset(7.0F,1F,0F));
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0,72).addBox(-2.5F,0F,-2.5F,5F,12F,5F).texOffs(32,72).addBox(-3.0F,8F,-4.0F,6F,4F,7F),
                PartPose.offset(3.5F,12F,0F));
        PartDefinition chifrea = head.addOrReplaceChild("chifrea", CubeListBuilder.create().texOffs(56,96).addBox(-1.5F,-6F,-1.5F,3F,6F,3F),
                PartPose.offsetAndRotation(-4F,-6F,0F,0F,0F,-0.8F));
        PartDefinition pontaa = chifrea.addOrReplaceChild("ponta", CubeListBuilder.create().texOffs(72,96).addBox(-1F,-6F,-1F,2F,6F,2F),
                PartPose.offsetAndRotation(0F,-5F,0F,0F,0F,0.9F));
        PartDefinition chifreb = head.addOrReplaceChild("chifreb", CubeListBuilder.create().texOffs(56,96).addBox(-1.5F,-6F,-1.5F,3F,6F,3F),
                PartPose.offsetAndRotation(4F,-6F,0F,0F,0F,0.8F));
        PartDefinition pontab = chifreb.addOrReplaceChild("ponta", CubeListBuilder.create().texOffs(72,96).addBox(-1F,-6F,-1F,2F,6F,2F),
                PartPose.offsetAndRotation(0F,-5F,0F,0F,0F,-0.9F));
        PartDefinition coroa0 = head.addOrReplaceChild("coroa0", CubeListBuilder.create().texOffs(88,96).addBox(-1F,-3F,-1F,2F,3F,2F),
                PartPose.offset(-3F,-8F,-3F));
        PartDefinition coroa1 = head.addOrReplaceChild("coroa1", CubeListBuilder.create().texOffs(88,96).addBox(-1F,-3F,-1F,2F,3F,2F),
                PartPose.offset(0F,-8F,-3F));
        PartDefinition coroa2 = head.addOrReplaceChild("coroa2", CubeListBuilder.create().texOffs(88,96).addBox(-1F,-3F,-1F,2F,3F,2F),
                PartPose.offset(3F,-8F,-3F));
        PartDefinition capa = body.addOrReplaceChild("capa", CubeListBuilder.create().texOffs(0,96).addBox(-8F,0F,0F,16F,22F,1F),
                PartPose.offsetAndRotation(0F,0F,5.0F,0.15F,0F,0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

}
