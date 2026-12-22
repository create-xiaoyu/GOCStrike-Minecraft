#version 330

out vec2 texCoord;

void main() {
    // 1.21.6 至 1.21.8 没有原版 core/screenquad，按顶点序号生成覆盖视口的三角形。
    const vec2 corners[3] = vec2[3](vec2(0.0), vec2(2.0, 0.0), vec2(0.0, 2.0));
    texCoord = corners[gl_VertexID];
    gl_Position = vec4(2.0 * texCoord - 1.0, 0.0, 1.0);
}
