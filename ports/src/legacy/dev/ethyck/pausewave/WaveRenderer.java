package dev.ethyck.pausewave;

import @targetType@;
@legacyTargetImport@
import org.lwjgl.opengl.GL;
import org.lwjgl.system.MemoryStack;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;

import static org.lwjgl.opengl.GL32.*;
import static org.lwjgl.opengl.GL33.GL_SAMPLER_BINDING;
import static org.lwjgl.opengl.GL33.glBindSampler;

final class WaveRenderer {
    private static final String VERTEX = "#version 150\n"
            + "out vec2 texCoord;\n"
            + "void main() {\n"
            + "    texCoord = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);\n"
            + "    gl_Position = vec4(texCoord * 2.0 - 1.0, 0.0, 1.0);\n"
            + "}\n";
    private static final String COMPOSITE = "#version 150\n"
            + "uniform sampler2D Sampler0;\n"
            + "in vec2 texCoord;\n"
            + "out vec4 fragColor;\n"
            + "void main() { fragColor = texture(Sampler0, texCoord); }\n";

    private final Target layer = new Target();
    private final Target pixels = new Target();
    private int waveProgram, compositeProgram, vertexArray, uniform;
    @legacyTargetFields@

    boolean hasDepth(@targetSimpleName@ target) {
        return target.width > 0 && target.height > 0 && @depthId@ > 0;
    }

    void drawWave(@targetSimpleName@ target, ByteBuffer data) {
        if (!GL.getCapabilities().OpenGL32) throw new IllegalStateException("Pause Wave requires OpenGL 3.2");
        try (DrawState ignored = new DrawState()) {
            if (waveProgram == 0) createPrograms();
            layer.resize(target.width, target.height);
            begin(layer.framebuffer, target.width, target.height, waveProgram);
            glDisable(GL_BLEND);
            bindTexture(0, @colorId@);
            bindTexture(1, @depthId@);

            int previousBuffer = glGetInteger(GL_UNIFORM_BUFFER_BINDING);
            int previousBase = glGetIntegeri(GL_UNIFORM_BUFFER_BINDING, 0);
            long start = glGetInteger64i(GL_UNIFORM_BUFFER_START, 0);
            long size = glGetInteger64i(GL_UNIFORM_BUFFER_SIZE, 0);
            try {
                glBindBuffer(GL_UNIFORM_BUFFER, uniform);
                glBufferData(GL_UNIFORM_BUFFER, data, GL_STREAM_DRAW);
                glBindBufferBase(GL_UNIFORM_BUFFER, 0, uniform);
                glDrawArrays(GL_TRIANGLES, 0, 3);
            } finally {
                if (previousBase != 0 && size > 0) {
                    glBindBufferRange(GL_UNIFORM_BUFFER, 0, previousBase, start, size);
                } else {
                    glBindBufferBase(GL_UNIFORM_BUFFER, 0, previousBase);
                }
                glBindBuffer(GL_UNIFORM_BUFFER, previousBuffer);
            }
        }
    }

    void pixelate(@targetSimpleName@ target, float size) {
        if (!GL.getCapabilities().OpenGL32) throw new IllegalStateException("Pause Wave requires OpenGL 3.2");
        try (FramebufferState ignored = new FramebufferState()) {
            int texture = glGetInteger(GL_TEXTURE_BINDING_2D);
            try {
                pixels.resize(Math.max(1, Math.round(target.width / size)),
                        Math.max(1, Math.round(target.height / size)));
            } finally {
                glBindTexture(GL_TEXTURE_2D, texture);
            }
            int framebuffer = @framebufferId@;
            blit(framebuffer, target.width, target.height, pixels.framebuffer, pixels.width, pixels.height);
            blit(pixels.framebuffer, pixels.width, pixels.height, framebuffer, target.width, target.height);
        }
    }

    void present(@targetSimpleName@ target) {
        try (DrawState ignored = new DrawState()) {
            begin(@framebufferId@, target.width, target.height, compositeProgram);
            glEnable(GL_BLEND);
            glBlendEquationSeparate(GL_FUNC_ADD, GL_FUNC_ADD);
            glBlendFuncSeparate(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA, GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
            bindTexture(0, layer.texture);
            glDrawArrays(GL_TRIANGLES, 0, 3);
        }
    }

    void releaseWave() { layer.close(); }
    void releasePixels() { pixels.close(); }

    void release() {
        releaseWave();
        releasePixels();
        @legacyTargetRelease@
        if (vertexArray != 0) glDeleteVertexArrays(vertexArray);
        if (uniform != 0) glDeleteBuffers(uniform);
        if (waveProgram != 0) glDeleteProgram(waveProgram);
        if (compositeProgram != 0) glDeleteProgram(compositeProgram);
        vertexArray = uniform = waveProgram = compositeProgram = 0;
    }

    @legacyTargetMethods@

    private void begin(int framebuffer, int width, int height, int program) {
        glBindFramebuffer(GL_DRAW_FRAMEBUFFER, framebuffer);
        glViewport(0, 0, width, height);
        glColorMask(true, true, true, true);
        glDisable(GL_DEPTH_TEST);
        glDisable(GL_CULL_FACE);
        glUseProgram(program);
        glBindVertexArray(vertexArray);
    }

    private void createPrograms() {
        int vertex = compile(GL_VERTEX_SHADER, VERTEX);
        try {
            waveProgram = link(vertex, fragmentSource());
            compositeProgram = link(vertex, COMPOSITE);
            glUseProgram(waveProgram);
            glUniform1i(glGetUniformLocation(waveProgram, "Sampler0"), 0);
            glUniform1i(glGetUniformLocation(waveProgram, "Sampler1"), 1);
            glUniformBlockBinding(waveProgram, glGetUniformBlockIndex(waveProgram, "Wave"), 0);
            glUseProgram(compositeProgram);
            glUniform1i(glGetUniformLocation(compositeProgram, "Sampler0"), 0);
            vertexArray = glGenVertexArrays();
            uniform = glGenBuffers();
        } finally {
            glDeleteShader(vertex);
        }
    }

    private static String fragmentSource() {
        try (InputStream source = WaveRenderer.class.getResourceAsStream("/assets/pausewave/shaders/core/pause_wave.fsh")) {
            if (source == null) throw new IllegalStateException("Missing Pause Wave fragment shader");
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int count;
            while ((count = source.read(buffer)) != -1) output.write(buffer, 0, count);
            return new String(output.toByteArray(), StandardCharsets.UTF_8).replace("#version 330", "#version 150");
        } catch (IOException failure) {
            throw new IllegalStateException("Could not read the Pause Wave fragment shader", failure);
        }
    }

    private static int compile(int type, String source) {
        int shader = glCreateShader(type);
        glShaderSource(shader, source);
        glCompileShader(shader);
        if (glGetShaderi(shader, GL_COMPILE_STATUS) == GL_TRUE) return shader;
        String log = glGetShaderInfoLog(shader);
        glDeleteShader(shader);
        throw new IllegalStateException("Pause Wave shader failed to compile: " + log);
    }

    private static int link(int vertex, String source) {
        int fragment = compile(GL_FRAGMENT_SHADER, source);
        int program = glCreateProgram();
        try {
            glAttachShader(program, vertex);
            glAttachShader(program, fragment);
            glLinkProgram(program);
            if (glGetProgrami(program, GL_LINK_STATUS) == GL_TRUE) return program;
            String log = glGetProgramInfoLog(program);
            glDeleteProgram(program);
            throw new IllegalStateException("Pause Wave shader failed to link: " + log);
        } finally {
            glDeleteShader(fragment);
        }
    }

    private static void bindTexture(int unit, int texture) {
        glActiveTexture(GL_TEXTURE0 + unit);
        glBindTexture(GL_TEXTURE_2D, texture);
        if (GL.getCapabilities().OpenGL33) glBindSampler(unit, 0);
    }

    private static void blit(int from, int width, int height, int to, int toWidth, int toHeight) {
        glBindFramebuffer(GL_READ_FRAMEBUFFER, from);
        glBindFramebuffer(GL_DRAW_FRAMEBUFFER, to);
        glBlitFramebuffer(0, 0, width, height, 0, 0, toWidth, toHeight, GL_COLOR_BUFFER_BIT, GL_NEAREST);
    }

    private static void enabled(int capability, boolean enabled) {
        if (enabled) glEnable(capability);
        else glDisable(capability);
    }

    private static final class Target {
        int framebuffer, texture, width, height;

        void resize(int width, int height) {
            if (texture != 0 && this.width == width && this.height == height) return;
            close();
            this.width = width;
            this.height = height;
            framebuffer = glGenFramebuffers();
            texture = glGenTextures();
            glBindTexture(GL_TEXTURE_2D, texture);
            glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, width, height, 0, GL_RGBA, GL_UNSIGNED_BYTE, (ByteBuffer) null);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
            glBindFramebuffer(GL_DRAW_FRAMEBUFFER, framebuffer);
            glFramebufferTexture2D(GL_DRAW_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, texture, 0);
            if (glCheckFramebufferStatus(GL_DRAW_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
                throw new IllegalStateException("Could not create the Pause Wave framebuffer");
            }
        }

        void close() {
            if (framebuffer != 0) glDeleteFramebuffers(framebuffer);
            if (texture != 0) glDeleteTextures(texture);
            framebuffer = texture = 0;
        }
    }

    // Use raw GL consistently here and restore the state tracked by Minecraft's renderer.
    private static class FramebufferState implements AutoCloseable {
        private final int read = glGetInteger(GL_READ_FRAMEBUFFER_BINDING);
        private final int draw = glGetInteger(GL_DRAW_FRAMEBUFFER_BINDING);
        private final boolean scissor = glIsEnabled(GL_SCISSOR_TEST);

        FramebufferState() { glDisable(GL_SCISSOR_TEST); }

        @Override public void close() {
            glBindFramebuffer(GL_READ_FRAMEBUFFER, read);
            glBindFramebuffer(GL_DRAW_FRAMEBUFFER, draw);
            enabled(GL_SCISSOR_TEST, scissor);
        }
    }

    private static final class DrawState extends FramebufferState {
        private final MemoryStack stack = MemoryStack.stackPush();
        private final IntBuffer viewport = stack.mallocInt(4);
        private final ByteBuffer colorMask = stack.malloc(4);
        private final boolean depth = glIsEnabled(GL_DEPTH_TEST);
        private final boolean cull = glIsEnabled(GL_CULL_FACE);
        private final boolean blend = glIsEnabled(GL_BLEND);
        private final int rgbEquation = glGetInteger(GL_BLEND_EQUATION_RGB);
        private final int alphaEquation = glGetInteger(GL_BLEND_EQUATION_ALPHA);
        private final int srcRgb = glGetInteger(GL_BLEND_SRC_RGB);
        private final int dstRgb = glGetInteger(GL_BLEND_DST_RGB);
        private final int srcAlpha = glGetInteger(GL_BLEND_SRC_ALPHA);
        private final int dstAlpha = glGetInteger(GL_BLEND_DST_ALPHA);
        private final int program = glGetInteger(GL_CURRENT_PROGRAM);
        private final int vao = glGetInteger(GL_VERTEX_ARRAY_BINDING);
        private final int active = glGetInteger(GL_ACTIVE_TEXTURE);
        private final boolean samplers = GL.getCapabilities().OpenGL33;
        private final int[] textures = new int[2];
        private final int[] sampler = new int[2];

        DrawState() {
            glGetIntegerv(GL_VIEWPORT, viewport);
            glGetBooleanv(GL_COLOR_WRITEMASK, colorMask);
            for (int i = 0; i < textures.length; i++) {
                glActiveTexture(GL_TEXTURE0 + i);
                textures[i] = glGetInteger(GL_TEXTURE_BINDING_2D);
                if (samplers) sampler[i] = glGetInteger(GL_SAMPLER_BINDING);
            }
        }

        @Override public void close() {
            glViewport(viewport.get(0), viewport.get(1), viewport.get(2), viewport.get(3));
            glColorMask(colorMask.get(0) != 0, colorMask.get(1) != 0, colorMask.get(2) != 0, colorMask.get(3) != 0);
            enabled(GL_DEPTH_TEST, depth);
            enabled(GL_CULL_FACE, cull);
            enabled(GL_BLEND, blend);
            glBlendEquationSeparate(rgbEquation, alphaEquation);
            glBlendFuncSeparate(srcRgb, dstRgb, srcAlpha, dstAlpha);
            glUseProgram(program);
            glBindVertexArray(vao);
            for (int i = 0; i < textures.length; i++) {
                glActiveTexture(GL_TEXTURE0 + i);
                glBindTexture(GL_TEXTURE_2D, textures[i]);
                if (samplers) glBindSampler(i, sampler[i]);
            }
            glActiveTexture(active);
            stack.close();
            super.close();
        }
    }
}
