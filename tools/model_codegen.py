import json,sys
V=json.load(open(sys.argv[1]))
out=[]
out.append('''package com.mohgworks.biomebound.client;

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
        switch (kind) {''')
f=lambda x: f'{float(x)}F'
for v in V:
    out.append(f'            case {v["id"].upper()} -> {{')
    for e in v['extras']:
        (x,y,z),(w,h,d),(u,vv)=e['o'],e['s'],e['uv']
        parent='head' if y>=18 else 'body'
        ry=18-y-h
        out.append(f'                {parent}.addOrReplaceChild("{e["name"]}", CubeListBuilder.create().texOffs({u}, {vv}).addBox({f(x)}, {f(ry)}, {f(z)}, {f(w)}, {f(h)}, {f(d)}, g), PartPose.ZERO);')
    out.append('            }')
out.append('''        }
        return LayerDefinition.create(mesh, 64, 64);
    }
}''')
print('\n'.join(out))
