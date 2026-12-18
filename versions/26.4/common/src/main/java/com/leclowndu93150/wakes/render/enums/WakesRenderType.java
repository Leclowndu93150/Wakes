package com.leclowndu93150.wakes.render.enums;

import com.leclowndu93150.wakes.WakesClient;
import com.leclowndu93150.wakes.config.WakesConfig;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.BlockRenderPipelineVariant;
import net.minecraft.resources.Identifier;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

public enum WakesRenderType {
    AUTO(null),
    TRANSLUCENT_BLOCK(stage -> RenderPipelines.block(new RenderPipelines.BlockParameters(BlockRenderPipelineVariant.TRANSLUCENT, stage))),
    BEACON_BEAM_TRANSLUCENT(stage -> RenderPipelines.beaconBeam(new RenderPipelines.BeaconBeamParameters(true, stage)));

    private static final RenderPipeline.Snippet WAKE_SNIPPET = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.FOG)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withBindGroupLayout(BindGroupLayouts.WATER_MASK_SAMPLER)
            .withVertexShader("core/block")
            .withFragmentShader(Identifier.fromNamespaceAndPath("wakes", "core/wake"))
            .withVertexBinding(0, DefaultVertexFormat.BLOCK)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withShaderDefine("ALPHA_CUTOUT", 0.01F)
            .buildSnippet();

    public static final RenderPipeline WAKE_TRANSLUCENT_LIT = RenderPipeline.builder(WAKE_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath("wakes", "pipeline/wake_translucent_lit"))
            .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .build();

    private static final Map<OitStage, RenderPipeline> WAKE_TRANSLUCENT_LIT_OIT = new EnumMap<>(OitStage.class);

    public static final Function<OitStage, RenderPipeline> WAKE_TRANSLUCENT_LIT_PROVIDER = WakesRenderType::wakeTranslucentLit;

    static {
        for (OitStage stage : OitStage.values()) {
            RenderPipeline.Builder builder = RenderPipeline.builder(WAKE_SNIPPET, oitSnippet(stage))
                    .withLocation(Identifier.fromNamespaceAndPath("wakes", "pipeline/oit_" + stage.name().toLowerCase(Locale.ROOT) + "_wake_translucent_lit"));
            if (stage == OitStage.ACCUMULATE) {
                builder.withBindGroupLayout(BindGroupLayouts.SAMPLER2);
            }
            WAKE_TRANSLUCENT_LIT_OIT.put(stage, builder.build());
        }
    }

    public final Function<OitStage, RenderPipeline> pipeline;

    WakesRenderType(Function<OitStage, RenderPipeline> pipeline) {
        this.pipeline = pipeline;
    }

    public static Function<OitStage, RenderPipeline> getPipeline() {
        WakesRenderType configured = WakesConfig.DEBUG.renderType.get();
        if (configured == WakesRenderType.AUTO) {
            if (WakesClient.areShadersEnabled) {
                return TRANSLUCENT_BLOCK.pipeline;
            } else {
                return WAKE_TRANSLUCENT_LIT_PROVIDER;
            }
        }
        if (configured == WakesRenderType.BEACON_BEAM_TRANSLUCENT) {
            return WAKE_TRANSLUCENT_LIT_PROVIDER;
        }
        return configured.pipeline;
    }

    private static RenderPipeline wakeTranslucentLit(OitStage stage) {
        return stage == null ? WAKE_TRANSLUCENT_LIT : WAKE_TRANSLUCENT_LIT_OIT.get(stage);
    }

    private static RenderPipeline.Snippet oitSnippet(OitStage stage) {
        return switch (stage) {
            case DEPTH_BOUNDS -> RenderPipelines.OIT_DEPTH_BOUNDS_SNIPPET;
            case TRANSMITTANCE -> RenderPipelines.OIT_TRANSMITTANCE_SNIPPET;
            case ACCUMULATE -> RenderPipelines.OIT_ACCUMULATE_SNIPPET;
        };
    }
}
