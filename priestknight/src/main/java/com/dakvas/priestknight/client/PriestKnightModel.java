package com.dakvas.priestknight.client;

import com.dakvas.priestknight.PriestKnightMod;
import com.dakvas.priestknight.entity.PriestKnightEntity;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

/**
 * Custom blocky priest-knight model: quartz/calcite plate armour, golden crown
 * band and mitre crest, white cloth tabard and cape, a glowing floating halo,
 * a prayer book in the left hand. The right hand holds a real vanilla iron sword item.
 */
public class PriestKnightModel extends HierarchicalModel<PriestKnightEntity> implements ArmedModel {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
			ResourceLocation.fromNamespaceAndPath(PriestKnightMod.MOD_ID, "priest_knight"), "main");

	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart body;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;
	private final ModelPart cape;
	private final ModelPart halo;

	public PriestKnightModel(ModelPart root) {
		this.root = root;
		this.head = root.getChild("head");
		this.body = root.getChild("body");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
		this.cape = root.getChild("cape");
		this.halo = root.getChild("halo");
	}

	private static CubeListBuilder box(CubeListBuilder builder, int u, int v,
			float x, float y, float z, float w, float h, float d) {
		return builder.texOffs(u, v).addBox(x, y, z, w, h, d);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		// ----- Head / helmet -----
		CubeListBuilder headBoxes = CubeListBuilder.create();
		box(headBoxes, 2, 2, -4, -8, -4, 8, 8, 8);       // helmet core (visor face)
		box(headBoxes, 36, 2, -5, -9, -5, 10, 1, 10);    // golden crown band
		box(headBoxes, 78, 2, -2, -12, -4, 4, 3, 8);     // tall mitre/crest
		box(headBoxes, 104, 2, -1, -14, -3, 2, 2, 6);    // crest top
		box(headBoxes, 122, 2, -5, -6, -3, 1, 5, 6);     // cheek guard (right)
		box(headBoxes, 122, 2, 4, -6, -3, 1, 5, 6);      // cheek guard (left)
		box(headBoxes, 138, 2, -1, -8, -5, 2, 2, 1);     // glowing forehead gem
		root.addOrReplaceChild("head", headBoxes, PartPose.offset(0.0F, 0.0F, 0.0F));

		// ----- Body / breastplate + tabard + belt -----
		CubeListBuilder bodyBoxes = CubeListBuilder.create();
		box(bodyBoxes, 190, 2, -4, 0, -2, 8, 12, 4);     // breastplate
		box(bodyBoxes, 216, 2, -4.03F, -1.03F, -3.1F, 8, 2, 6); // gorget/collar
		box(bodyBoxes, 2, 20, -4.03F, 9.99F, -3.03F, 8, 1, 6); // belt
		box(bodyBoxes, 32, 20, -2, 1, -3.02F, 4, 10, 1); // front tabard
		box(bodyBoxes, 44, 20, -2, 11, -3.02F, 4, 4, 1); // lower tabard
		root.addOrReplaceChild("body", bodyBoxes, PartPose.offset(0.0F, 0.0F, 0.0F));

		// ----- Right arm + layered pauldron (sword is a real held item) -----
		CubeListBuilder rightArmBoxes = CubeListBuilder.create();
		box(rightArmBoxes, 56, 20, -3, -2, -2, 4, 12, 4);   // arm
		box(rightArmBoxes, 74, 20, -4, -3, -3, 6, 4, 6);    // pauldron
		box(rightArmBoxes, 100, 20, -4.02F, 1.02F, -3, 5, 2, 6); // lower pauldron layer
		box(rightArmBoxes, 124, 20, -3, -4, -1, 2, 1, 2);   // shoulder crystal
		box(rightArmBoxes, 134, 20, -4.02F, 4, -2, 1, 4, 4); // forearm plate
		root.addOrReplaceChild("right_arm", rightArmBoxes, PartPose.offset(-5.0F, 2.0F, 0.0F));

		// ----- Left arm + pauldron + prayer book -----
		CubeListBuilder leftArmBoxes = CubeListBuilder.create();
		box(leftArmBoxes, 56, 20, -1, -2, -2, 4, 12, 4);    // arm
		box(leftArmBoxes, 74, 20, -2, -3, -3, 6, 4, 6);     // pauldron
		box(leftArmBoxes, 100, 20, -1.02F, 1.02F, -3, 5, 2, 6); // lower pauldron layer
		box(leftArmBoxes, 124, 20, 1, -4, -1, 2, 1, 2);     // shoulder crystal
		box(leftArmBoxes, 134, 20, 3.02F, 4, -2, 1, 4, 4);  // forearm plate
		box(leftArmBoxes, 194, 20, -1, 7, -3, 4, 4, 1);     // prayer book in hand
		root.addOrReplaceChild("left_arm", leftArmBoxes, PartPose.offset(5.0F, 2.0F, 0.0F));

		// ----- Legs / greaves + knee guards + boots -----
		CubeListBuilder rightLegBoxes = CubeListBuilder.create();
		box(rightLegBoxes, 206, 20, -2, 0, -2, 4, 12, 4);   // leg
		box(rightLegBoxes, 224, 20, -2.05F, 5, -3.05F, 4, 2, 5); // knee guard
		box(rightLegBoxes, 244, 20, -3.02F, 0, -2, 1, 5, 4); // outer thigh plate
		box(rightLegBoxes, 2, 38, -2.05F, 9.98F, -3.02F, 4, 2, 5); // boot
		root.addOrReplaceChild("right_leg", rightLegBoxes, PartPose.offset(-2.0F, 12.0F, 0.0F));

		CubeListBuilder leftLegBoxes = CubeListBuilder.create();
		box(leftLegBoxes, 206, 20, -2, 0, -2, 4, 12, 4);
		box(leftLegBoxes, 224, 20, -2.05F, 5, -3.05F, 4, 2, 5);
		box(leftLegBoxes, 244, 20, 2.02F, 0, -2, 1, 5, 4);
		box(leftLegBoxes, 2, 38, -2.05F, 9.98F, -3.02F, 4, 2, 5);
		root.addOrReplaceChild("left_leg", leftLegBoxes, PartPose.offset(2.0F, 12.0F, 0.0F));

		// ----- Cape -----
		CubeListBuilder capeBoxes = CubeListBuilder.create();
		box(capeBoxes, 22, 38, -3, 0, 0, 6, 13, 1);
		root.addOrReplaceChild("cape", capeBoxes, PartPose.offset(0.0F, 0.0F, 2.05F));

		// ----- Floating halo (4 thin bars forming a ring) -----
		CubeListBuilder haloBoxes = CubeListBuilder.create();
		box(haloBoxes, 146, 2, -5, 0, -5, 10, 1, 1);
		box(haloBoxes, 146, 2, -5, 0, 4, 10, 1, 1);
		box(haloBoxes, 170, 2, -5, 0, -4, 1, 1, 8);
		box(haloBoxes, 170, 2, 4, 0, -4, 1, 1, 8);
		root.addOrReplaceChild("halo", haloBoxes, PartPose.offset(0.0F, -16.0F, 0.0F));

		return LayerDefinition.create(mesh, 256, 256);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void translateToHand(HumanoidArm side, PoseStack poseStack) {
		(side == HumanoidArm.LEFT ? this.leftArm : this.rightArm).translateAndRotate(poseStack);
	}

	@Override
	public void setupAnim(PriestKnightEntity entity, float limbSwing, float limbSwingAmount,
			float ageInTicks, float netHeadYaw, float headPitch) {
		// Reset animated rotations every frame.
		this.head.xRot = 0.0F;
		this.head.yRot = 0.0F;
		this.head.zRot = 0.0F;
		this.body.xRot = 0.0F;
		this.body.yRot = 0.0F;
		this.body.zRot = 0.0F;
		this.cape.xRot = 0.0F;
		this.cape.yRot = 0.0F;
		this.cape.zRot = 0.0F;
		this.rightArm.xRot = 0.0F;
		this.rightArm.yRot = 0.0F;
		this.rightArm.zRot = 0.0F;
		this.leftArm.xRot = 0.0F;
		this.leftArm.yRot = 0.0F;
		this.leftArm.zRot = 0.0F;
		this.rightLeg.xRot = 0.0F;
		this.rightLeg.yRot = 0.0F;
		this.rightLeg.zRot = 0.0F;
		this.leftLeg.xRot = 0.0F;
		this.leftLeg.yRot = 0.0F;
		this.leftLeg.zRot = 0.0F;
		this.halo.y = -16.0F;
		this.halo.xRot = 0.0F;
		this.halo.zRot = 0.0F;

		// Head follows the target.
		this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
		this.head.xRot = headPitch * Mth.DEG_TO_RAD;

		// Smooth walking swing.
		float walk = Mth.cos(limbSwing * 0.6662F) * limbSwingAmount;
		this.rightLeg.xRot = walk * 0.85F;
		this.leftLeg.xRot = -walk * 0.85F;

		// Base combat-ready pose: right arm holds the iron sword forward,
		// left arm holds the prayer book slightly forward.
		float breathe = Mth.sin(ageInTicks * 0.09F);
		this.rightArm.xRot = -0.78F - walk * 0.55F + breathe * 0.035F;
		this.rightArm.yRot = -0.10F;
		this.rightArm.zRot = 0.10F;
		this.leftArm.xRot = -0.38F + walk * 0.32F - breathe * 0.03F;
		this.leftArm.yRot = 0.10F;
		this.leftArm.zRot = -0.08F;

		// Sword swing on attack.
		float attack = this.attackTime;
		if (attack > 0.0F) {
			float arc = Mth.sin(attack * (float) Math.PI);
			float eased = Mth.sin((1.0F - (1.0F - attack) * (1.0F - attack)) * (float) Math.PI);
			this.rightArm.xRot = -0.78F - eased * 1.95F;
			this.rightArm.yRot = -0.10F - arc * 0.35F;
			this.rightArm.zRot = 0.10F - arc * 0.16F;
			this.leftArm.xRot = -0.38F - arc * 0.20F;
			this.rightLeg.xRot += arc * 0.14F;
			this.leftLeg.xRot -= arc * 0.10F;
		}

		// Gentle cape sway and halo hover/spin.
		this.cape.xRot = 0.06F + Mth.sin(ageInTicks * 0.07F) * 0.025F
				+ Math.abs(limbSwingAmount) * 0.14F + Math.abs(walk) * 0.10F;
		this.cape.zRot = Mth.sin(ageInTicks * 0.05F) * 0.025F;
		this.halo.yRot = ageInTicks * 0.045F;
		this.halo.y = -16.0F + Mth.sin(ageInTicks * 0.08F) * 0.35F;
	}
}
