package com.dakvas.priestknight.client;

import com.dakvas.priestknight.PriestKnightMod;
import com.dakvas.priestknight.PriestKnightVariant;
import com.dakvas.priestknight.entity.PriestKnightEntity;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

/**
 * Shared model class for the eight amethyst variants (4 melee, 4 ranged);
 * geometry is supplied by {@link VariantModelBoxes} and animated here
 * (sword swing / caster arm pose, cape, halo, wings). The base humanoid
 * (feet to top of head, excluding crests/horns/halo/wings) is exactly 2 blocks tall.
 */
public class VariantPriestKnightModel extends HierarchicalModel<PriestKnightEntity> implements ArmedModel {
	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart body;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;
	private final ModelPart cape;
	private final ModelPart wings;
	private final ModelPart halo;
	private final PriestKnightVariant variant;
	private final float haloBaseY;

	public VariantPriestKnightModel(ModelPart root, PriestKnightVariant variant) {
		this.root = root;
		this.variant = variant;
		this.head = root.getChild("head");
		this.body = root.getChild("body");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
		this.cape = root.hasChild("cape") ? root.getChild("cape") : null;
		this.wings = root.hasChild("wings") ? root.getChild("wings") : null;
		this.halo = root.hasChild("halo") ? root.getChild("halo") : null;
		this.haloBaseY = -18.0F;
	}

	public static ModelLayerLocation layerLocation(PriestKnightVariant variant) {
		return new ModelLayerLocation(
				ResourceLocation.fromNamespaceAndPath(PriestKnightMod.MOD_ID, "priest_knight_" + variant.id),
				"main");
	}

	public static LayerDefinition createBodyLayer(PriestKnightVariant variant) {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		VariantModelBoxes.addBoxes(variant, root);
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

	private static void resetPart(ModelPart part) {
		if (part == null) {
			return;
		}
		part.xRot = 0.0F;
		part.yRot = 0.0F;
		part.zRot = 0.0F;
	}

	@Override
	public void setupAnim(PriestKnightEntity entity, float limbSwing, float limbSwingAmount,
			float ageInTicks, float netHeadYaw, float headPitch) {
		resetPart(this.head);
		resetPart(this.body);
		resetPart(this.rightArm);
		resetPart(this.leftArm);
		resetPart(this.rightLeg);
		resetPart(this.leftLeg);
		resetPart(this.cape);
		resetPart(this.wings);
		resetPart(this.halo);

		this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
		this.head.xRot = headPitch * Mth.DEG_TO_RAD;

		float walk = Mth.cos(limbSwing * 0.6662F) * limbSwingAmount;
		this.rightLeg.xRot = walk * 0.85F;
		this.leftLeg.xRot = -walk * 0.85F;

		float breathe = Mth.sin(ageInTicks * 0.09F);
		this.rightArm.xRot = -0.78F - walk * 0.55F + breathe * 0.035F;
		this.rightArm.yRot = -0.10F;
		this.rightArm.zRot = 0.10F;

		// Left arm pose depends on what the variant carries.
		switch (this.variant) {
			case PURPUR_PALADIN -> {
				this.leftArm.xRot = -0.26F + walk * 0.10F - breathe * 0.02F;
				this.leftArm.yRot = 0.07F;
				this.leftArm.zRot = -0.07F;
			}
			case VOID_BISHOP -> {
				this.leftArm.xRot = -0.30F + walk * 0.12F - breathe * 0.025F;
				this.leftArm.yRot = 0.05F;
				this.leftArm.zRot = -0.05F;
			}
			default -> {
				this.leftArm.xRot = -0.38F + walk * 0.32F - breathe * 0.03F;
				this.leftArm.yRot = 0.10F;
				this.leftArm.zRot = -0.08F;
			}
		}

		if (this.variant.ranged) {
			// Ranged casters hold a hand forward as a crystal focus.
			this.rightArm.xRot = -1.05F - walk * 0.35F + breathe * 0.04F;
			this.rightArm.yRot = -0.16F;
			this.rightArm.zRot = 0.16F;
			this.leftArm.xRot = -0.42F + walk * 0.22F - breathe * 0.03F;
			this.leftArm.yRot = 0.12F;
			this.leftArm.zRot = -0.10F;
		}

		float attack = this.attackTime;
		if (attack > 0.0F) {
			float arc = Mth.sin(attack * (float) Math.PI);
			float eased = Mth.sin((1.0F - (1.0F - attack) * (1.0F - attack)) * (float) Math.PI);
			if (this.variant.ranged) {
				this.rightArm.xRot = -1.05F - eased * 0.55F;
				this.rightArm.yRot = -0.16F - arc * 0.10F;
				this.rightArm.zRot = 0.16F;
				this.leftArm.xRot -= arc * 0.12F;
			} else {
				this.rightArm.xRot = -0.78F - eased * 1.95F;
				this.rightArm.yRot = -0.10F - arc * 0.35F;
				this.rightArm.zRot = 0.10F - arc * 0.16F;
				this.leftArm.xRot -= arc * 0.18F;
			}
			this.rightLeg.xRot += arc * 0.14F;
			this.leftLeg.xRot -= arc * 0.10F;
		}

		if (this.cape != null) {
			this.cape.xRot = 0.06F + Mth.sin(ageInTicks * 0.07F) * 0.025F
					+ Math.abs(limbSwingAmount) * 0.14F + Math.abs(walk) * 0.10F;
			this.cape.zRot = Mth.sin(ageInTicks * 0.05F) * 0.025F;
		}
		if (this.wings != null) {
			// Gentle crystal-wing sway.
			this.wings.xRot = Mth.sin(ageInTicks * 0.07F) * 0.025F;
			this.wings.yRot = Mth.sin(ageInTicks * 0.055F) * 0.055F;
			this.wings.zRot = Mth.sin(ageInTicks * 0.085F) * 0.035F;
		}
		if (this.halo != null) {
			this.halo.y = this.haloBaseY + Mth.sin(ageInTicks * 0.08F) * 0.35F;
			this.halo.yRot = ageInTicks * 0.045F;
		}
	}
}
