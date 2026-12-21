package com.mohgworks.biomebound.client;

import com.mohgworks.biomebound.entity.Kind;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Creeper body plus each variant's extra parts. Generated from tools/creeper_gen.py; keep them in sync. */
public final class BiomeCreeperModels {
    private BiomeCreeperModels() {}

    public static LayerDefinition create(Kind kind) {
        CubeDeformation g = CubeDeformation.NONE;
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, g), PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, g), PartPose.offset(0.0F, 6.0F, 0.0F));
        CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, g);
        root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-2.0F, 18.0F, 4.0F));
        root.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(2.0F, 18.0F, 4.0F));
        root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-2.0F, 18.0F, -4.0F));
        root.addOrReplaceChild("left_front_leg", leg, PartPose.offset(2.0F, 18.0F, -4.0F));
        switch (kind) {
            case DAPPLED -> {
                head.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(0, 32).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 3.0F, 10.0F, g), PartPose.ZERO);
            }
            case SULFUR -> {
                head.addOrReplaceChild("crystal_a", CubeListBuilder.create().texOffs(40, 32).addBox(-3.0F, -12.0F, -1.0F, 2.0F, 4.0F, 2.0F, g), PartPose.ZERO);
                head.addOrReplaceChild("crystal_b", CubeListBuilder.create().texOffs(48, 32).addBox(1.0F, -11.0F, 1.0F, 2.0F, 3.0F, 2.0F, g), PartPose.ZERO);
                body.addOrReplaceChild("crystal_c", CubeListBuilder.create().texOffs(40, 40).addBox(-1.0F, -1.0F, 2.0F, 3.0F, 4.0F, 2.0F, g), PartPose.ZERO);
            }
            case GLACIAL -> {
                head.addOrReplaceChild("shard_a", CubeListBuilder.create().texOffs(40, 32).addBox(-3.5F, -12.0F, -1.0F, 2.0F, 4.0F, 2.0F, g), PartPose.ZERO);
                head.addOrReplaceChild("shard_b", CubeListBuilder.create().texOffs(48, 32).addBox(1.0F, -14.0F, 1.0F, 2.0F, 6.0F, 2.0F, g), PartPose.ZERO);
                body.addOrReplaceChild("shard_c", CubeListBuilder.create().texOffs(56, 32).addBox(4.0F, -1.0F, -1.0F, 2.0F, 4.0F, 2.0F, g), PartPose.ZERO);
                body.addOrReplaceChild("shard_d", CubeListBuilder.create().texOffs(40, 40).addBox(-6.0F, 1.0F, -1.0F, 2.0F, 3.0F, 2.0F, g), PartPose.ZERO);
            }
            case DUNE -> {
                head.addOrReplaceChild("hood", CubeListBuilder.create().texOffs(0, 46).addBox(-4.5F, -9.0F, -4.5F, 9.0F, 2.0F, 9.0F, g), PartPose.ZERO);
                head.addOrReplaceChild("bush", CubeListBuilder.create().texOffs(40, 46).addBox(0.0F, -12.0F, 0.0F, 1.0F, 3.0F, 1.0F, g), PartPose.ZERO);
            }
            case MESA -> {
                body.addOrReplaceChild("rock_l", CubeListBuilder.create().texOffs(40, 32).addBox(4.0F, 1.0F, -2.0F, 2.0F, 3.0F, 3.0F, g), PartPose.ZERO);
                body.addOrReplaceChild("rock_r", CubeListBuilder.create().texOffs(52, 32).addBox(-6.0F, 4.0F, -1.0F, 2.0F, 2.0F, 2.0F, g), PartPose.ZERO);
            }
            case MIRE -> {
                head.addOrReplaceChild("drape", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5F, -8.5F, -4.5F, 9.0F, 1.0F, 9.0F, g), PartPose.ZERO);
                head.addOrReplaceChild("strand_a", CubeListBuilder.create().texOffs(40, 32).addBox(-4.5F, -7.0F, -4.5F, 1.0F, 4.0F, 1.0F, g), PartPose.ZERO);
                head.addOrReplaceChild("strand_b", CubeListBuilder.create().texOffs(44, 32).addBox(3.5F, -7.0F, -4.5F, 1.0F, 3.0F, 1.0F, g), PartPose.ZERO);
                head.addOrReplaceChild("strand_c", CubeListBuilder.create().texOffs(48, 32).addBox(-1.0F, -7.5F, -4.5F, 1.0F, 3.0F, 1.0F, g), PartPose.ZERO);
            }
            case BLOOM -> {
                head.addOrReplaceChild("azalea", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, -11.0F, -2.0F, 5.0F, 3.0F, 5.0F, g), PartPose.ZERO);
                head.addOrReplaceChild("berry_a", CubeListBuilder.create().texOffs(40, 32).addBox(-4.5F, -4.0F, -4.6F, 1.0F, 2.0F, 1.0F, g), PartPose.ZERO);
                head.addOrReplaceChild("berry_b", CubeListBuilder.create().texOffs(44, 32).addBox(4.0F, -5.0F, 0.0F, 1.0F, 2.0F, 1.0F, g), PartPose.ZERO);
            }
            case PALE -> {
                head.addOrReplaceChild("moss_a", CubeListBuilder.create().texOffs(40, 32).addBox(-4.5F, -7.0F, -4.5F, 1.0F, 6.0F, 1.0F, g), PartPose.ZERO);
                head.addOrReplaceChild("moss_b", CubeListBuilder.create().texOffs(44, 32).addBox(2.5F, -7.0F, -4.5F, 1.0F, 5.0F, 1.0F, g), PartPose.ZERO);
                body.addOrReplaceChild("moss_c", CubeListBuilder.create().texOffs(48, 32).addBox(3.5F, 2.0F, -2.5F, 1.0F, 8.0F, 1.0F, g), PartPose.ZERO);
            }
            case TIDE -> {
                head.addOrReplaceChild("coral_a", CubeListBuilder.create().texOffs(40, 32).addBox(1.0F, -12.0F, -1.0F, 1.0F, 4.0F, 1.0F, g), PartPose.ZERO);
                head.addOrReplaceChild("coral_b", CubeListBuilder.create().texOffs(44, 32).addBox(2.0F, -11.0F, -1.0F, 2.0F, 1.0F, 1.0F, g), PartPose.ZERO);
                head.addOrReplaceChild("coral_c", CubeListBuilder.create().texOffs(40, 38).addBox(-1.0F, -11.0F, -1.0F, 1.0F, 2.0F, 1.0F, g), PartPose.ZERO);
                body.addOrReplaceChild("kelp", CubeListBuilder.create().texOffs(52, 32).addBox(-4.6F, 2.0F, -2.6F, 1.0F, 9.0F, 1.0F, g), PartPose.ZERO);
            }
            case BLOSSOM -> {
                head.addOrReplaceChild("canopy", CubeListBuilder.create().texOffs(0, 32).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 3.0F, 10.0F, g), PartPose.ZERO);
            }
            case VINE -> {
                body.addOrReplaceChild("leaf_l", CubeListBuilder.create().texOffs(40, 32).addBox(-6.0F, 1.0F, -2.0F, 3.0F, 1.0F, 4.0F, g), PartPose.ZERO);
                body.addOrReplaceChild("leaf_r", CubeListBuilder.create().texOffs(40, 38).addBox(3.0F, 0.0F, -2.0F, 3.0F, 1.0F, 4.0F, g), PartPose.ZERO);
            }
            case EMBER -> {
                head.addOrReplaceChild("pillar_l", CubeListBuilder.create().texOffs(40, 32).addBox(-5.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, g), PartPose.ZERO);
                head.addOrReplaceChild("pillar_r", CubeListBuilder.create().texOffs(48, 32).addBox(3.0F, -3.0F, 0.0F, 2.0F, 3.0F, 2.0F, g), PartPose.ZERO);
            }
        }
        return LayerDefinition.create(mesh, 64, 64);
    }
}
