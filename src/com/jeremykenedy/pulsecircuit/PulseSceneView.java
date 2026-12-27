package com.jeremykenedy.pulsecircuit;

import android.content.Context;
import android.content.SharedPreferences;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

final class PulseSceneView extends GLSurfaceView implements GLSurfaceView.Renderer {
    private final FloatBuffer quad = ByteBuffer.allocateDirect(32).order(ByteOrder.nativeOrder()).asFloatBuffer();
    private final float[] style = new float[4], detail = new float[4], primary = new float[3], secondary = new float[3];
    private final int[] locations = new int[9];
    private final int widthLimit, fps;
    private final float[] background = new float[3];
    private float density;
    private long start, lastFrame;
    private int program, width, height;
    private boolean running;

    PulseSceneView(Context context) {
        super(context);
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        Random random = new Random();
        PulseOptions options = PulseOptions.resolve(prefs.getString("density", "many"), prefs.getString("motion", "steady"),
                prefs.getString("palette", "cyan"), prefs.getString("arena", "midnight"), prefs.getString("pulse", "balanced"),
                prefs.getString("brightness", "bright"), prefs.getString("geometry", "mixed"), prefs.getBoolean("randomize_all", false), random);
        style[0] = options.speed; style[1] = options.pulseRate; style[2] = options.intensity; style[3] = options.shapeMode;
        color(primary, options.primary); color(secondary, options.secondary);
        color(background, options.backgroundTop);
        density = 1.65f * (float) Math.sqrt(options.count / 24f);
        for (int k = 0; k < 4; k++) detail[k] = RenderOptions.index(k, prefs.getString(RenderOptions.KEYS[k], RenderOptions.DEFAULTS[k]));
        widthLimit = new int[] {720, 960, 1440, 1920}[RenderOptions.index(4, prefs.getString("render_quality", "balanced"))];
        fps = new int[] {24, 30, 60}[RenderOptions.index(5, prefs.getString("frame_rate", "30"))];
        quad.put(new float[] {-1,-1, 1,-1, -1,1, 1,1}).position(0);
        setEGLContextClientVersion(2);
        setEGLConfigChooser(8, 8, 8, 0, 0, 0);
        setPreserveEGLContextOnPause(true);
        setRenderer(this);
        setRenderMode(RENDERMODE_CONTINUOUSLY);
    }

    void start() {
        if (running) return;
        running = true;
        onResume();
    }

    void stop() {
        if (!running) return;
        running = false;
        onPause();
    }

    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0) {
            int target = Math.min(w, widthLimit);
            getHolder().setFixedSize(target, Math.max(1, Math.round(target * h / (float) w)));
        }
    }

    @Override public void onSurfaceCreated(GL10 unused, EGLConfig config) {
        int vertex = compile(GLES20.GL_VERTEX_SHADER, "attribute vec2 aPosition; void main(){gl_Position=vec4(aPosition,0.,1.);}");
        int fragment = compile(GLES20.GL_FRAGMENT_SHADER, readShader());
        program = GLES20.glCreateProgram();
        GLES20.glAttachShader(program, vertex);
        GLES20.glAttachShader(program, fragment);
        GLES20.glBindAttribLocation(program, 0, "aPosition");
        GLES20.glLinkProgram(program);
        int[] linked = new int[1];
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, linked, 0);
        if (linked[0] == 0) throw new IllegalStateException(GLES20.glGetProgramInfoLog(program));
        GLES20.glDeleteShader(vertex);
        GLES20.glDeleteShader(fragment);
        String[] names = {"uResolution", "uTime", "uStyle", "uDetail", "uPrimary", "uSecondary", "uGlyphs", "uBackground", "uDensity"};
        for (int k = 0; k < names.length; k++) locations[k] = GLES20.glGetUniformLocation(program, names[k]);
        GLES20.glUseProgram(program);

        if (start == 0) start = SystemClock.uptimeMillis();
    }

    @Override public void onSurfaceChanged(GL10 unused, int w, int h) {
        width = w; height = h;
        GLES20.glViewport(0, 0, w, h);
    }

    @Override public void onDrawFrame(GL10 unused) {
        long now = SystemClock.uptimeMillis();
        if (lastFrame != 0) {
            long wait = 1000 / fps - (now - lastFrame);
            if (wait > 0) SystemClock.sleep(wait);
        }
        lastFrame = SystemClock.uptimeMillis();
        GLES20.glUseProgram(program);
        GLES20.glUniform2f(locations[0], width, height);
        GLES20.glUniform1f(locations[1], (lastFrame - start) / 1000f);
        GLES20.glUniform4fv(locations[2], 1, style, 0);
        GLES20.glUniform4fv(locations[3], 1, detail, 0);
        GLES20.glUniform3fv(locations[4], 1, primary, 0);
        GLES20.glUniform3fv(locations[5], 1, secondary, 0);
        GLES20.glUniform3fv(locations[7], 1, background, 0);
        GLES20.glUniform1f(locations[8], density);
        GLES20.glEnableVertexAttribArray(0);
        GLES20.glVertexAttribPointer(0, 2, GLES20.GL_FLOAT, false, 0, quad);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
    }

    private String readShader() {
        try (InputStream in = getContext().getAssets().open("scene.frag")) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] data = new byte[4096]; int size;
            while ((size = in.read(data)) != -1) out.write(data, 0, size);
            return out.toString("UTF-8");
        } catch (java.io.IOException error) { throw new IllegalStateException("The scene shader is missing", error); }
    }

    private static int compile(int type, String source) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, source);
        GLES20.glCompileShader(shader);
        int[] status = new int[1];
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0);
        if (status[0] == 0) throw new IllegalStateException(GLES20.glGetShaderInfoLog(shader));
        return shader;
    }

    private static void color(float[] out, int color) {
        out[0] = ((color >> 16) & 255) / 255f;
        out[1] = ((color >> 8) & 255) / 255f;
        out[2] = (color & 255) / 255f;
    }
}
