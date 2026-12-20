#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:fog.glsl>
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:light.glsl>

uniform sampler2D Sampler0;

#ifdef BD_SCREEN
uniform sampler2D Screen01Sampler;
uniform sampler2D Screen02Sampler;
uniform sampler2D CircuitSampler;
uniform sampler2D SpaceSampler;
#else
uniform sampler2D NormalSampler;
uniform sampler2D MraSampler;
uniform sampler2D MaskSampler;
uniform sampler2D PatternSampler;
uniform sampler2D FlowSampler;
uniform sampler2D NoiseSampler;
#endif

layout(location = 0) in float sphericalVertexDistance;
layout(location = 1) in float cylindricalVertexDistance;
layout(location = 2) in vec4 vertexColor;
layout(location = 3) in vec4 lightMapColor;
layout(location = 4) in vec4 overlayColor;
layout(location = 5) in vec2 texCoord0;
layout(location = 6) in vec3 surfacePosition;
layout(location = 7) in vec3 surfaceNormal;
layout(location = 8) in vec3 surfaceView;
layout(location = 9) in float skyExposure;

layout(location = 0) out vec4 fragColor;

#define BD_COLOR0 vec4(BD_COLOR0_R, BD_COLOR0_G, BD_COLOR0_B, BD_COLOR0_A)
#define BD_COLOR1 vec4(BD_COLOR1_R, BD_COLOR1_G, BD_COLOR1_B, BD_COLOR1_A)
#define BD_COLOR2 vec4(BD_COLOR2_R, BD_COLOR2_G, BD_COLOR2_B, BD_COLOR2_A)
#define BD_COLOR3 vec4(BD_COLOR3_R, BD_COLOR3_G, BD_COLOR3_B, BD_COLOR3_A)
#define BD_COLOR4 vec4(BD_COLOR4_R, BD_COLOR4_G, BD_COLOR4_B, BD_COLOR4_A)
#define BD_COLOR5 vec4(BD_COLOR5_R, BD_COLOR5_G, BD_COLOR5_B, BD_COLOR5_A)
#define BD_GEM_COLOR vec3(BD_GEM_R, BD_GEM_G, BD_GEM_B)
#define BD_CAUSTICS_COLOR vec3(BD_CAUSTICS_R, BD_CAUSTICS_G, BD_CAUSTICS_B)
#define BDFrame TextureMat
#define BD_SKY_EXPOSURE skyExposure
#define BD_LIGHT0 Light0_Direction
#define BD_LIGHT1 Light1_Direction
#define BD_AMBIENT_LIGHT MINECRAFT_AMBIENT_LIGHT
#define BD_LIGHT_POWER MINECRAFT_LIGHT_POWER
#define BD_ENERGY_COLOR vec3(BD_ENERGY_R, BD_ENERGY_G, BD_ENERGY_B)
#define BD_EMISSIVE_COLOR vec3(BD_EMISSIVE_R, BD_EMISSIVE_G, BD_EMISSIVE_B)
#define BD_SCREEN_COLOR vec3(BD_SCREEN_R, BD_SCREEN_G, BD_SCREEN_B)

#include <blockdelta:weapon_material.glsl>

void main() {
    vec4 base = texture(Sampler0, texCoord0);
    float alpha = bd_base_opacity(base) * vertexColor.a * ColorModulator.a;
    if (alpha < ALPHA_CUTOUT) discard;
    vec3 normal = bd_safe_unit(gl_FrontFacing ? surfaceNormal : -surfaceNormal);
    mat3 frame = bd_tangent_frame(normal);
    vec3 view = bd_material_view(surfaceView);
#ifndef BD_SCREEN
    alpha = bd_material_alpha(alpha, normal, view);
#endif
    float time = BDFrame[0].x;
    vec3 tint = bd_srgb_to_linear(max(vertexColor.rgb * ColorModulator.rgb, vec3(0.0)));
#ifdef BD_SCREEN
    vec3 linearColor = bd_screen_color(frame, view, time) * tint;
#else
    vec3 linearColor = bd_blade_color(bd_srgb_to_linear(base.rgb), frame, view, time) * tint;
#endif
    linearColor = mix(bd_srgb_to_linear(overlayColor.rgb), linearColor, overlayColor.a);
    vec3 color = bd_linear_to_srgb(bd_material_tone_map(linearColor));
    fragColor = bd_gui_lighting() ? vec4(color, alpha) : apply_fog(vec4(color, alpha), sphericalVertexDistance, cylindricalVertexDistance,
            FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, FogColor);
}
