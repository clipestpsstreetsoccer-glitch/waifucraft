package com.venice.waifucraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.venice.waifucraft.WaifuCraft;
import com.venice.waifucraft.WaifuState;
import com.venice.waifucraft.entity.WaifuEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class WaifuModel extends EntityModel<WaifuEntity> {

    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(WaifuCraft.MODID, "waifu"), "main");

    private static final float GRAU = (float) (Math.PI / 180.0);

    private final ModelPart raiz;
    private final ModelPart quadril;
    private final ModelPart cintura;
    private final ModelPart peito;
    private final ModelPart cabeca;
    private final ModelPart bracoL;
    private final ModelPart bracoR;
    private final ModelPart antebracoL;
    private final ModelPart antebracoR;
    private final ModelPart pernaL;
    private final ModelPart pernaR;
    private final ModelPart canelaL;
    private final ModelPart canelaR;
    private final ModelPart seioL;
    private final ModelPart seioR;

    private final ModelPart[] roupa;
    private final ModelPart[] biquini;
    private final ModelPart nude;

    public WaifuModel(ModelPart root) {
        this.raiz = root;
        ModelPart corpo = root.getChild("corpo");

        this.quadril = corpo.getChild("quadril");
        this.cintura = corpo.getChild("cintura");
        this.peito = this.cintura.getChild("peito");
        this.cabeca = corpo.getChild("pescoco").getChild("cabeca");
        this.bracoL = this.peito.getChild("bracoL");
        this.bracoR = this.peito.getChild("bracoR");
        this.antebracoL = this.bracoL.getChild("antebracoL");
        this.antebracoR = this.bracoR.getChild("antebracoR");
        this.pernaL = this.quadril.getChild("pernaL");
        this.pernaR = this.quadril.getChild("pernaR");
        this.canelaL = this.pernaL.getChild("canelaL");
        this.canelaR = this.pernaR.getChild("canelaR");
        this.seioL = this.peito.getChild("seioL");
        this.seioR = this.peito.getChild("seioR");

        this.roupa = new ModelPart[]{
                this.quadril.getChild("saia"),
                this.peito.getChild("blusa"),
                this.canelaL.getChild("meiaL"),
                this.canelaR.getChild("meiaR"),
                this.antebracoL.getChild("manga"),
                this.antebracoR.getChild("manga")
        };
        this.biquini = new ModelPart[]{
                this.peito.getChild("top"),
                this.quadril.getChild("calcinha")
        };
        this.nude = this.quadril.getChild("nude");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition corpo = root.addOrReplaceChild("corpo", CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition quadril = corpo.addOrReplaceChild("quadril", CubeListBuilder.create()
                        .texOffs(0, 128)
                        .addBox(-6.0F, -2.0F, -4.0F, 12.0F, 5.0F, 8.0F)
                        .addBox(-5.0F, -2.0F, -7.0F, 10.0F, 5.0F, 3.0F)
                        .texOffs(0, 32)
                        .addBox(-6.1F, -0.4F, -4.1F, 12.2F, 1.0F, 8.2F),
                PartPose.offset(0.0F, 8.0F, 0.0F));

        quadril.addOrReplaceChild("nude", CubeListBuilder.create()
                        .texOffs(20, 160)
                        .addBox(-2.0F, -1.7F, 3.6F, 4.0F, 2.2F, 1.0F),
                PartPose.offset(0.0F, 10.0F, 0.0F));

        quadril.addOrReplaceChild("calcinha", CubeListBuilder.create()
                        .texOffs(0, 32)
                        .addBox(-5.5F, -1.0F, 3.4F, 11.0F, 2.6F, 1.0F)
                        .addBox(-5.6F, -1.5F, -4.4F, 11.2F, 0.9F, 8.8F),
                PartPose.offset(0.0F, 9.0F, 0.0F));

        quadril.addOrReplaceChild("saia", CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-7.0F, 0.0F, -4.5F, 14.0F, 4.5F, 9.0F)
                        .texOffs(0, 32)
                        .addBox(-7.0F, 3.5F, -4.5F, 14.0F, 1.0F, 9.0F),
                PartPose.offset(0.0F, 9.0F, 0.0F));

        for (int lado = -1; lado <= 1; lado += 2) {
            String n = lado < 0 ? "L" : "R";
            float px = lado < 0 ? -3.0F : 3.0F;

            PartDefinition perna = quadril.addOrReplaceChild("perna" + n, CubeListBuilder.create()
                            .texOffs(0, 128)
                            .addBox(-2.5F, 0.0F, -3.5F, 5.0F, 7.0F, 7.0F),
                    PartPose.offset(px, 2.0F, 0.0F));

            PartDefinition canela = perna.addOrReplaceChild("canela" + n, CubeListBuilder.create()
                            .texOffs(0, 128)
                            .addBox(-2.25F, 0.0F, -3.0F, 4.5F, 6.0F, 6.0F)
                            .addBox(-2.25F, 6.0F, -4.0F, 4.5F, 1.5F, 7.0F),
                    PartPose.offset(0.0F, 6.5F, 0.0F));

            canela.addOrReplaceChild("meia" + n, CubeListBuilder.create()
                            .texOffs(0, 0)
                            .addBox(-2.4F, 0.7F, -3.2F, 4.7F, 5.0F, 6.4F)
                            .texOffs(0, 32)
                            .addBox(-2.4F, 0.3F, -3.2F, 4.7F, 1.0F, 6.4F),
                    PartPose.offset(0.0F, 0.0F, 0.0F));
        }

        PartDefinition cintura = corpo.addOrReplaceChild("cintura", CubeListBuilder.create()
                        .texOffs(0, 128)
                        .addBox(-4.0F, -3.0F, -3.5F, 8.0F, 3.0F, 7.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));

        PartDefinition peito = cintura.addOrReplaceChild("peito", CubeListBuilder.create()
                        .texOffs(0, 128)
                        .addBox(-5.5F, -4.0F, -4.0F, 11.0F, 4.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        peito.addOrReplaceChild("seioL", CubeListBuilder.create()
                        .texOffs(0, 128)
                        .addBox(-2.0F, -2.0F, 1.0F, 4.0F, 3.5F, 3.0F),
                PartPose.offset(-2.5F, 1.0F, 3.0F));

        peito.addOrReplaceChild("seioR", CubeListBuilder.create()
                        .texOffs(0, 128)
                        .addBox(-2.0F, -2.0F, 1.0F, 4.0F, 3.5F, 3.0F),
                PartPose.offset(2.5F, 1.0F, 3.0F));

        peito.addOrReplaceChild("top", CubeListBuilder.create()
                        .texOffs(0, 32)
                        .addBox(-5.6F, -2.0F, 4.1F, 11.2F, 3.4F, 1.0F),
                PartPose.offset(0.0F, 1.0F, 0.0F));

        peito.addOrReplaceChild("blusa", CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-6.0F, -2.8F, -4.6F, 12.0F, 4.4F, 9.6F)
                        .texOffs(0, 32)
                        .addBox(-6.0F, 0.6F, -4.6F, 12.0F, 1.0F, 9.6F),
                PartPose.offset(0.0F, 1.0F, 0.0F));

        for (int lado = -1; lado <= 1; lado += 2) {
            String n = lado < 0 ? "L" : "R";
            float px = lado < 0 ? -5.5F : 5.5F;

            PartDefinition braco = peito.addOrReplaceChild("braco" + n, CubeListBuilder.create()
                            .texOffs(0, 128)
                            .addBox(-3.0F, 0.0F, -2.5F, 3.0F, 8.0F, 5.0F),
                    PartPose.offset(px, 0.0F, 0.0F));

            PartDefinition antebraco = braco.addOrReplaceChild("antebraco" + n, CubeListBuilder.create()
                            .texOffs(0, 128)
                            .addBox(-2.75F, 0.0F, -2.0F, 2.5F, 7.0F, 4.0F)
                            .addBox(-2.75F, 7.0F, -2.0F, 2.5F, 2.0F, 4.0F),
                    PartPose.offset(0.0F, 8.0F, 0.0F));

            antebraco.addOrReplaceChild("manga", CubeListBuilder.create()
                            .texOffs(0, 0)
                            .addBox(-2.9F, 0.5F, -2.2F, 2.9F, 6.0F, 4.4F)
                            .texOffs(0, 32)
                            .addBox(-2.9F, 0.5F, -2.2F, 2.9F, 1.0F, 4.4F),
                    PartPose.offset(0.0F, 0.0F, 0.0F));
        }

        PartDefinition pescoco = corpo.addOrReplaceChild("pescoco", CubeListBuilder.create()
                        .texOffs(0, 128)
                        .addBox(-1.5F, -1.5F, -1.5F, 3.0F, 1.5F, 3.0F),
                PartPose.offset(0.0F, -0.5F, 0.0F));

        PartDefinition cabeca = pescoco.addOrReplaceChild("cabeca", CubeListBuilder.create()
                        .texOffs(0, 128)
                        .addBox(-4.0F, -7.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                        .texOffs(0, 96)
                        .addBox(-4.6F, -8.0F, -4.6F, 9.2F, 2.5F, 9.2F)
                        .addBox(-4.6F, -7.0F, 3.4F, 9.2F, 5.0F, 1.4F)
                        .addBox(-1.6F, -5.0F, -3.5F, 1.6F, 18.0F, 7.0F)
                        .addBox(0.0F, -5.0F, -3.5F, 1.6F, 18.0F, 7.0F)
                        .addBox(-4.6F, -5.0F, -6.6F, 9.2F, 20.0F, 1.8F)
                        .texOffs(0, 32)
                        .addBox(-1.8F, -0.6F, -1.8F, 3.6F, 0.8F, 3.6F),
                PartPose.offset(0.0F, -1.0F, 0.0F));

        cabeca.addOrReplaceChild("chapeu", CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-7.0F, -0.1F, -7.0F, 14.0F, 0.9F, 14.0F)
                        .addBox(-4.0F, -2.8F, -4.0F, 8.0F, 3.0F, 8.0F)
                        .addBox(-2.6F, -3.8F, -2.6F, 5.2F, 1.6F, 5.2F)
                        .addBox(-1.8F, -4.6F, -1.8F, 3.6F, 1.2F, 3.6F)
                        .texOffs(0, 32)
                        .addBox(-3.0F, -0.6F, -3.0F, 6.0F, 0.7F, 6.0F)
                        .addBox(2.2F, -1.8F, 5.4F, 2.4F, 2.4F, 2.4F),
                PartPose.offset(0.0F, -8.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 192);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float r, float g, float b, float a) {
        this.raiz.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
    }

    @Override
    public void setupAnim(WaifuEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.cabeca.yRot = netHeadYaw * GRAU;
        this.cabeca.xRot = headPitch * GRAU;

        float andando = entity.isTalking() ? 0.0F : limbSwingAmount;
        float passo = Mth.cos(limbSwing * 0.6662F) * 1.2F * andando;
        float passo2 = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.2F * andando;

        this.pernaL.xRot = passo;
        this.pernaR.xRot = passo2;
        this.canelaL.xRot = Math.max(0.0F, -passo) * 0.5F;
        this.canelaR.xRot = Math.max(0.0F, -passo2) * 0.5F;
        this.bracoL.xRot = -passo * 0.6F;
        this.bracoR.xRot = -passo2 * 0.6F;
        this.antebracoL.xRot = -Math.max(0.0F, passo) * 0.4F;
        this.antebracoR.xRot = -Math.max(0.0F, passo2) * 0.4F;
        this.bracoL.zRot = -3.0F * GRAU;
        this.bracoR.zRot = 3.0F * GRAU;

        float respira = Mth.sin(ageInTicks * 0.09F) * 0.9F;
        this.peito.xRot = -respira * GRAU;
        this.quadril.zRot = Mth.cos(ageInTicks * 0.05F) * 1.6F * GRAU;
        this.cintura.zRot = -this.quadril.zRot * 0.6F;
        this.seioL.xRot = respira * 0.6F * GRAU;
        this.seioR.xRot = -respira * 0.6F * GRAU;

        WaifuState estado = entity.getState();
        boolean vestida = estado == WaifuState.DRESSED;
        boolean pelada = estado == WaifuState.NUDE;

        for (ModelPart parte : this.roupa) {
            parte.visible = vestida;
        }
        for (ModelPart parte : this.biquini) {
            parte.visible = !pelada && !vestida;
        }
        this.nude.visible = pelada;
    }
}
