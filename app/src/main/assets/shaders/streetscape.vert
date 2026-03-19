uniform mat4 u_ModelViewProjection;
attribute vec4 a_Position;
attribute vec3 a_Normal;

varying vec3 v_Normal;
varying vec4 v_Position;

void main() {
   v_Position = u_ModelViewProjection * a_Position;
   v_Normal = a_Normal;
   gl_Position = v_Position;
}
