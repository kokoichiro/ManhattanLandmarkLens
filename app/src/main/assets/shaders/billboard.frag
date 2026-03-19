precision mediump float;
varying vec2 v_TexCoord;
uniform sampler2D s_Texture;
uniform vec4 u_Color;

void main() {
    gl_FragColor = texture2D(s_Texture, v_TexCoord) * u_Color;
    if (gl_FragColor.a < 0.1) discard; // Simple transparency
}
