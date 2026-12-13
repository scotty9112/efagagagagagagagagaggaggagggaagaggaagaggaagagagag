#version 150

uniform sampler2D InSampler;

in vec2 texCoord;
out vec4 fragColor;

// Tint: (1,1,1) = pure grayscale. Keep this the same as TINT in the shader pack.
const vec3 TINT = vec3(1.0, 1.0, 1.0);

void main() {
    vec3 c = texture(InSampler, texCoord).rgb;
    float l = dot(c, vec3(0.2126, 0.7152, 0.0722));
    fragColor = vec4(vec3(l) * TINT, 1.0);
}
