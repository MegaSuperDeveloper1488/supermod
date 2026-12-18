package com.dakvas.priestknight.client;

import com.dakvas.priestknight.PriestKnightVariant;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Generated from the variant preview definitions; exact UVs match the variant textures. */
final class VariantModelBoxes {
	private VariantModelBoxes() {
	}

	private static void box(CubeListBuilder builder, int u, int v,
			float x, float y, float z, float w, float h, float d) {
		builder.texOffs(u, v).addBox(x, y, z, w, h, d);
	}

	static void addBoxes(PriestKnightVariant variant, PartDefinition root) {
		switch (variant) {
			case AMETHYST_PRIEST -> {
				CubeListBuilder headBoxes = CubeListBuilder.create();
				box(headBoxes, 2, 2, -4, -8, -4, 8, 8, 8);
				box(headBoxes, 36, 2, -5, -9, -5, 10, 1, 10);
				box(headBoxes, 78, 2, -5, -6, -3, 1, 5, 6);
				box(headBoxes, 78, 2, 4, -6, -3, 1, 5, 6);
				box(headBoxes, 94, 2, -1, -8, -5, 2, 2, 1);
				box(headBoxes, 102, 2, -1, -15, -1, 2, 6, 2);
				box(headBoxes, 112, 2, -3, -13, -1, 2, 4, 2);
				box(headBoxes, 112, 2, 1, -13, -1, 2, 4, 2);
				box(headBoxes, 122, 2, -1, -12, 2, 2, 3, 2);
				root.addOrReplaceChild("head", headBoxes, PartPose.offset(0F, 0F, 0F));
				CubeListBuilder bodyBoxes = CubeListBuilder.create();
				box(bodyBoxes, 132, 2, -4, 0, -2, 8, 12, 4);
				box(bodyBoxes, 158, 2, -4.03F, -1.03F, -3.1F, 8, 2, 6);
				box(bodyBoxes, 188, 2, -4.03F, 9.99F, -3.03F, 8, 1, 6);
				box(bodyBoxes, 218, 2, -2, 1, -3.02F, 4, 10, 1);
				box(bodyBoxes, 230, 2, -2, 11, -3.02F, 4, 4, 1);
				root.addOrReplaceChild("body", bodyBoxes, PartPose.offset(0F, 0F, 0F));
				CubeListBuilder right_armBoxes = CubeListBuilder.create();
				box(right_armBoxes, 2, 20, -3, -2, -2, 4, 12, 4);
				box(right_armBoxes, 20, 20, -4, -3, -3, 6, 4, 6);
				box(right_armBoxes, 46, 20, -4.02F, 1.02F, -3, 5, 2, 6);
				box(right_armBoxes, 70, 20, -3, -4, -1, 2, 1, 2);
				box(right_armBoxes, 80, 20, -4.02F, 4, -2, 1, 4, 4);
				root.addOrReplaceChild("right_arm", right_armBoxes, PartPose.offset(-5F, 2F, 0F));
				CubeListBuilder left_armBoxes = CubeListBuilder.create();
				box(left_armBoxes, 2, 20, -1, -2, -2, 4, 12, 4);
				box(left_armBoxes, 20, 20, -2, -3, -3, 6, 4, 6);
				box(left_armBoxes, 46, 20, -1.02F, 1.02F, -3, 5, 2, 6);
				box(left_armBoxes, 70, 20, 1, -4, -1, 2, 1, 2);
				box(left_armBoxes, 80, 20, 3.02F, 4, -2, 1, 4, 4);
				box(left_armBoxes, 92, 20, -1, 7, -3, 4, 4, 1);
				root.addOrReplaceChild("left_arm", left_armBoxes, PartPose.offset(5F, 2F, 0F));
				CubeListBuilder right_legBoxes = CubeListBuilder.create();
				box(right_legBoxes, 104, 20, -2, 0, -2, 4, 12, 4);
				box(right_legBoxes, 122, 20, -2.05F, 5, -3.05F, 4, 2, 5);
				box(right_legBoxes, 142, 20, -3, 0, -2, 1, 5, 4);
				box(right_legBoxes, 154, 20, -2.05F, 9.98F, -3.02F, 4, 2, 5);
				root.addOrReplaceChild("right_leg", right_legBoxes, PartPose.offset(-2F, 12F, 0F));
				CubeListBuilder left_legBoxes = CubeListBuilder.create();
				box(left_legBoxes, 104, 20, -2, 0, -2, 4, 12, 4);
				box(left_legBoxes, 122, 20, -2.05F, 5, -3.05F, 4, 2, 5);
				box(left_legBoxes, 142, 20, 2, 0, -2, 1, 5, 4);
				box(left_legBoxes, 154, 20, -2.05F, 9.98F, -3.02F, 4, 2, 5);
				root.addOrReplaceChild("left_leg", left_legBoxes, PartPose.offset(2F, 12F, 0F));
				CubeListBuilder capeBoxes = CubeListBuilder.create();
				box(capeBoxes, 174, 20, -3, 0, 0, 6, 13, 1);
				root.addOrReplaceChild("cape", capeBoxes, PartPose.offset(0F, 0F, 2.05F));
				CubeListBuilder haloBoxes = CubeListBuilder.create();
				box(haloBoxes, 190, 20, -7, 0, -7, 2, 3, 2);
				box(haloBoxes, 190, 20, 5, 0, -7, 2, 3, 2);
				box(haloBoxes, 190, 20, -7, 0, 5, 2, 3, 2);
				box(haloBoxes, 190, 20, 5, 0, 5, 2, 3, 2);
				root.addOrReplaceChild("halo", haloBoxes, PartPose.offset(0F, -18F, 0F));
			}
			case PURPUR_PALADIN -> {
				CubeListBuilder headBoxes = CubeListBuilder.create();
				box(headBoxes, 2, 2, -4, -8, -4, 8, 8, 8);
				box(headBoxes, 36, 2, -5, -9, -5, 10, 1, 10);
				box(headBoxes, 78, 2, -5, -6, -3, 1, 5, 6);
				box(headBoxes, 78, 2, 4, -6, -3, 1, 5, 6);
				box(headBoxes, 94, 2, -1, -8, -5, 2, 2, 1);
				box(headBoxes, 102, 2, 4, -11, -1, 2, 2, 2);
				box(headBoxes, 102, 2, 5, -13, -1, 2, 2, 2);
				box(headBoxes, 102, 2, 6, -15, -1, 2, 2, 2);
				box(headBoxes, 102, 2, -6, -11, -1, 2, 2, 2);
				box(headBoxes, 102, 2, -7, -13, -1, 2, 2, 2);
				box(headBoxes, 102, 2, -8, -15, -1, 2, 2, 2);
				root.addOrReplaceChild("head", headBoxes, PartPose.offset(0F, 0F, 0F));
				CubeListBuilder bodyBoxes = CubeListBuilder.create();
				box(bodyBoxes, 112, 2, -4, 0, -2, 8, 12, 4);
				box(bodyBoxes, 138, 2, -4.03F, -1.03F, -3.1F, 8, 2, 6);
				box(bodyBoxes, 168, 2, -4.03F, 9.99F, -3.03F, 8, 1, 6);
				box(bodyBoxes, 198, 2, -2, 1, -3.02F, 4, 10, 1);
				box(bodyBoxes, 210, 2, -2, 11, -3.02F, 4, 4, 1);
				root.addOrReplaceChild("body", bodyBoxes, PartPose.offset(0F, 0F, 0F));
				CubeListBuilder right_armBoxes = CubeListBuilder.create();
				box(right_armBoxes, 222, 2, -3, -2, -2, 4, 12, 4);
				box(right_armBoxes, 2, 20, -4, -3, -3, 6, 4, 6);
				box(right_armBoxes, 28, 20, -4.02F, 1.02F, -3, 5, 2, 6);
				box(right_armBoxes, 52, 20, -3, -4, -1, 2, 1, 2);
				box(right_armBoxes, 62, 20, -4.02F, 4, -2, 1, 4, 4);
				root.addOrReplaceChild("right_arm", right_armBoxes, PartPose.offset(-5F, 2F, 0F));
				CubeListBuilder left_armBoxes = CubeListBuilder.create();
				box(left_armBoxes, 222, 2, -1, -2, -2, 4, 12, 4);
				box(left_armBoxes, 2, 20, -2, -3, -3, 6, 4, 6);
				box(left_armBoxes, 28, 20, -1.02F, 1.02F, -3, 5, 2, 6);
				box(left_armBoxes, 52, 20, 1, -4, -1, 2, 1, 2);
				box(left_armBoxes, 62, 20, 3.02F, 4, -2, 1, 4, 4);
				box(left_armBoxes, 74, 20, -1, -1, -4, 7, 11, 1);
				root.addOrReplaceChild("left_arm", left_armBoxes, PartPose.offset(5F, 2F, 0F));
				CubeListBuilder right_legBoxes = CubeListBuilder.create();
				box(right_legBoxes, 92, 20, -2, 0, -2, 4, 12, 4);
				box(right_legBoxes, 110, 20, -2.05F, 5, -3.05F, 4, 2, 5);
				box(right_legBoxes, 130, 20, -3, 0, -2, 1, 5, 4);
				box(right_legBoxes, 142, 20, -2.05F, 9.98F, -3.02F, 4, 2, 5);
				root.addOrReplaceChild("right_leg", right_legBoxes, PartPose.offset(-2F, 12F, 0F));
				CubeListBuilder left_legBoxes = CubeListBuilder.create();
				box(left_legBoxes, 92, 20, -2, 0, -2, 4, 12, 4);
				box(left_legBoxes, 110, 20, -2.05F, 5, -3.05F, 4, 2, 5);
				box(left_legBoxes, 130, 20, 2, 0, -2, 1, 5, 4);
				box(left_legBoxes, 142, 20, -2.05F, 9.98F, -3.02F, 4, 2, 5);
				root.addOrReplaceChild("left_leg", left_legBoxes, PartPose.offset(2F, 12F, 0F));
				CubeListBuilder capeBoxes = CubeListBuilder.create();
				box(capeBoxes, 162, 20, -3, 0, 0, 6, 13, 1);
				root.addOrReplaceChild("cape", capeBoxes, PartPose.offset(0F, 0F, 2.05F));
			}
			case VOID_BISHOP -> {
				CubeListBuilder headBoxes = CubeListBuilder.create();
				box(headBoxes, 2, 2, -4, -8, -4, 8, 8, 8);
				box(headBoxes, 36, 2, -5, -9, -5, 10, 1, 10);
				box(headBoxes, 78, 2, -5, -7, 0, 1, 7, 2);
				box(headBoxes, 78, 2, 4, -7, 0, 1, 7, 2);
				box(headBoxes, 86, 2, -1, -8, -5, 2, 2, 1);
				box(headBoxes, 94, 2, -3, -12, -3, 6, 3, 6);
				box(headBoxes, 120, 2, -2, -16, -2, 2, 4, 2);
				box(headBoxes, 130, 2, 0, -15, -2, 2, 3, 2);
				root.addOrReplaceChild("head", headBoxes, PartPose.offset(0F, 0F, 0F));
				CubeListBuilder bodyBoxes = CubeListBuilder.create();
				box(bodyBoxes, 140, 2, -4, 0, -2, 8, 12, 4);
				box(bodyBoxes, 166, 2, -4.03F, -1.03F, -3.1F, 8, 2, 6);
				box(bodyBoxes, 196, 2, -4.03F, 9.99F, -3.03F, 8, 1, 6);
				box(bodyBoxes, 226, 2, -2, 1, -3.02F, 4, 10, 1);
				box(bodyBoxes, 238, 2, -2, 11, -3.02F, 4, 4, 1);
				root.addOrReplaceChild("body", bodyBoxes, PartPose.offset(0F, 0F, 0F));
				CubeListBuilder right_armBoxes = CubeListBuilder.create();
				box(right_armBoxes, 2, 20, -3, -2, -2, 4, 12, 4);
				box(right_armBoxes, 20, 20, -4, -3, -3, 6, 4, 6);
				box(right_armBoxes, 46, 20, -4.02F, 1.02F, -3, 5, 2, 6);
				box(right_armBoxes, 70, 20, -3, -4, -1, 2, 1, 2);
				box(right_armBoxes, 80, 20, -4.02F, 4, -2, 1, 4, 4);
				root.addOrReplaceChild("right_arm", right_armBoxes, PartPose.offset(-5F, 2F, 0F));
				CubeListBuilder left_armBoxes = CubeListBuilder.create();
				box(left_armBoxes, 2, 20, -1, -2, -2, 4, 12, 4);
				box(left_armBoxes, 20, 20, -2, -3, -3, 6, 4, 6);
				box(left_armBoxes, 46, 20, -1.02F, 1.02F, -3, 5, 2, 6);
				box(left_armBoxes, 70, 20, 1, -4, -1, 2, 1, 2);
				box(left_armBoxes, 80, 20, 3.02F, 4, -2, 1, 4, 4);
				box(left_armBoxes, 92, 20, 0, 9, -1, 2, 5, 2);
				root.addOrReplaceChild("left_arm", left_armBoxes, PartPose.offset(5F, 2F, 0F));
				CubeListBuilder right_legBoxes = CubeListBuilder.create();
				box(right_legBoxes, 102, 20, -2, 0, -2, 4, 12, 4);
				box(right_legBoxes, 120, 20, -2.05F, 5, -3.05F, 4, 2, 5);
				box(right_legBoxes, 140, 20, -3, 0, -2, 1, 5, 4);
				box(right_legBoxes, 152, 20, -2.05F, 9.98F, -3.02F, 4, 2, 5);
				root.addOrReplaceChild("right_leg", right_legBoxes, PartPose.offset(-2F, 12F, 0F));
				CubeListBuilder left_legBoxes = CubeListBuilder.create();
				box(left_legBoxes, 102, 20, -2, 0, -2, 4, 12, 4);
				box(left_legBoxes, 120, 20, -2.05F, 5, -3.05F, 4, 2, 5);
				box(left_legBoxes, 140, 20, 2, 0, -2, 1, 5, 4);
				box(left_legBoxes, 152, 20, -2.05F, 9.98F, -3.02F, 4, 2, 5);
				root.addOrReplaceChild("left_leg", left_legBoxes, PartPose.offset(2F, 12F, 0F));
				CubeListBuilder capeBoxes = CubeListBuilder.create();
				box(capeBoxes, 172, 20, -3, 0, 0, 6, 13, 1);
				root.addOrReplaceChild("cape", capeBoxes, PartPose.offset(0F, 0F, 2.05F));
				CubeListBuilder haloBoxes = CubeListBuilder.create();
				box(haloBoxes, 188, 20, -5, 0, -5, 10, 1, 1);
				box(haloBoxes, 188, 20, -5, 0, 4, 10, 1, 1);
				box(haloBoxes, 212, 20, -5, 0, -4, 1, 1, 8);
				box(haloBoxes, 212, 20, 4, 0, -4, 1, 1, 8);
				box(haloBoxes, 232, 20, -8, -1, -8, 2, 2, 2);
				box(haloBoxes, 232, 20, 6, -1, -8, 2, 2, 2);
				box(haloBoxes, 232, 20, -8, -1, 6, 2, 2, 2);
				box(haloBoxes, 232, 20, 6, -1, 6, 2, 2, 2);
				root.addOrReplaceChild("halo", haloBoxes, PartPose.offset(0F, -18F, 0F));
			}
			case AMETHYST_SPELLBLADE -> {
				CubeListBuilder headBoxes = CubeListBuilder.create();
				box(headBoxes, 2, 2, -4, -8, -4, 8, 8, 8);
				box(headBoxes, 36, 2, -5, -9, -5, 10, 1, 10);
				box(headBoxes, 78, 2, -5, -6, -3, 1, 5, 6);
				box(headBoxes, 78, 2, 4, -6, -3, 1, 5, 6);
				box(headBoxes, 94, 2, -1, -8, -5, 2, 2, 1);
				root.addOrReplaceChild("head", headBoxes, PartPose.offset(0F, 0F, 0F));
				CubeListBuilder bodyBoxes = CubeListBuilder.create();
				box(bodyBoxes, 102, 2, -4, 0, -2, 8, 12, 4);
				box(bodyBoxes, 128, 2, -4.03F, -1.03F, -3.1F, 8, 2, 6);
				box(bodyBoxes, 158, 2, -4.03F, 9.99F, -3.03F, 8, 1, 6);
				box(bodyBoxes, 188, 2, -2, 1, -3.02F, 4, 10, 1);
				box(bodyBoxes, 200, 2, -2, 11, -3.02F, 4, 4, 1);
				root.addOrReplaceChild("body", bodyBoxes, PartPose.offset(0F, 0F, 0F));
				CubeListBuilder right_armBoxes = CubeListBuilder.create();
				box(right_armBoxes, 212, 2, -3, -2, -2, 4, 12, 4);
				box(right_armBoxes, 230, 2, -4, -3, -3, 6, 4, 6);
				box(right_armBoxes, 2, 20, -4.02F, 1.02F, -3, 5, 2, 6);
				box(right_armBoxes, 26, 20, -3, -4, -1, 2, 1, 2);
				box(right_armBoxes, 36, 20, -4.02F, 4, -2, 1, 4, 4);
				root.addOrReplaceChild("right_arm", right_armBoxes, PartPose.offset(-5F, 2F, 0F));
				CubeListBuilder left_armBoxes = CubeListBuilder.create();
				box(left_armBoxes, 212, 2, -1, -2, -2, 4, 12, 4);
				box(left_armBoxes, 230, 2, -2, -3, -3, 6, 4, 6);
				box(left_armBoxes, 2, 20, -1.02F, 1.02F, -3, 5, 2, 6);
				box(left_armBoxes, 26, 20, 1, -4, -1, 2, 1, 2);
				box(left_armBoxes, 36, 20, 3.02F, 4, -2, 1, 4, 4);
				box(left_armBoxes, 48, 20, -1, 7, -3, 4, 4, 1);
				root.addOrReplaceChild("left_arm", left_armBoxes, PartPose.offset(5F, 2F, 0F));
				CubeListBuilder right_legBoxes = CubeListBuilder.create();
				box(right_legBoxes, 60, 20, -2, 0, -2, 4, 12, 4);
				box(right_legBoxes, 78, 20, -2.05F, 5, -3.05F, 4, 2, 5);
				box(right_legBoxes, 98, 20, -3, 0, -2, 1, 5, 4);
				box(right_legBoxes, 110, 20, -2.05F, 9.98F, -3.02F, 4, 2, 5);
				root.addOrReplaceChild("right_leg", right_legBoxes, PartPose.offset(-2F, 12F, 0F));
				CubeListBuilder left_legBoxes = CubeListBuilder.create();
				box(left_legBoxes, 60, 20, -2, 0, -2, 4, 12, 4);
				box(left_legBoxes, 78, 20, -2.05F, 5, -3.05F, 4, 2, 5);
				box(left_legBoxes, 98, 20, 2, 0, -2, 1, 5, 4);
				box(left_legBoxes, 110, 20, -2.05F, 9.98F, -3.02F, 4, 2, 5);
				root.addOrReplaceChild("left_leg", left_legBoxes, PartPose.offset(2F, 12F, 0F));
				CubeListBuilder wingsBoxes = CubeListBuilder.create();
				box(wingsBoxes, 140, 20, 3, -8, 0, 2, 6, 2);
				box(wingsBoxes, 150, 20, 5, -10, 0, 2, 7, 2);
				box(wingsBoxes, 150, 20, 7, -8, 0, 2, 7, 2);
				box(wingsBoxes, 160, 20, 9, -4, 0, 2, 5, 2);
				box(wingsBoxes, 140, 20, -5, -8, 0, 2, 6, 2);
				box(wingsBoxes, 150, 20, -7, -10, 0, 2, 7, 2);
				box(wingsBoxes, 150, 20, -9, -8, 0, 2, 7, 2);
				box(wingsBoxes, 160, 20, -11, -4, 0, 2, 5, 2);
				root.addOrReplaceChild("wings", wingsBoxes, PartPose.offset(0F, -0.05F, 4.3F));
				CubeListBuilder haloBoxes = CubeListBuilder.create();
				box(haloBoxes, 130, 20, -1, 0, -1, 2, 5, 2);
				root.addOrReplaceChild("halo", haloBoxes, PartPose.offset(0F, -18F, 0F));
			}
			default -> throw new IllegalArgumentException("Unsupported variant: " + variant);
		}
	}
}
