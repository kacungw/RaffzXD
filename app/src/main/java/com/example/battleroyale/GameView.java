package com.example.battleroyale;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.SurfaceView;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

// Android (Java), SurfaceView game loop, prototipe battle royale 2D
public class GameView extends SurfaceView implements Runnable {

    private static final float MAP = 3000f;
    private static final float SPEED = 320f;
    private static final float JOY_MAX = 120f;

    private Thread thread;
    private volatile boolean running;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<float[]> bullets = new ArrayList<>(); // x, y, vx, vy, sisa hidup

    private float px = MAP / 2f, py = MAP / 2f;
    private float aimX = 0f, aimY = -1f;
    private float hp = 100f;
    private float zoneR = MAP * 0.75f, zoneTime = 0f, fireCd = 0f;

    private int joyId = -1, fireId = -1;
    private float joyCX, joyCY, joyX, joyY;
    private float screenW = 1f, screenH = 1f;
    private long lastNs;

    public GameView(Context context) { super(context); }
    public GameView(Context context, AttributeSet attrs) { super(context, attrs); }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        screenW = w;
        screenH = h;
    }

    public void resume() {
        running = true;
        thread = new Thread(this);
        thread.start();
    }

    public void pause() {
        running = false;
        try {
            if (thread != null) thread.join();
        } catch (InterruptedException ignored) { }
    }

    @Override
    public void run() {
        lastNs = System.nanoTime();
        while (running) {
            if (!getHolder().getSurface().isValid()) continue;

            long now = System.nanoTime();
            float dt = Math.min((now - lastNs) / 1e9f, 0.05f);
            lastNs = now;

            update(dt);

            Canvas c = getHolder().lockCanvas();
            if (c != null) {
                try {
                    draw(c);
                } finally {
                    getHolder().unlockCanvasAndPost(c);
                }
            }

            try { Thread.sleep(5); } catch (InterruptedException ignored) { }
        }
    }

    private void update(float dt) {
        float len = (float) Math.hypot(joyX, joyY);
        if (len > 0.05f) {
            aimX = joyX / len;
            aimY = joyY / len;
        }
        px = clamp(px + joyX * SPEED * dt, 0f, MAP);
        py = clamp(py + joyY * SPEED * dt, 0f, MAP);

        fireCd -= dt;
        synchronized (bullets) {
            if (fireId != -1 && fireCd <= 0f) {
                bullets.add(new float[]{px, py, aimX * 900f, aimY * 900f, 1.2f});
                fireCd = 0.2f;
            }
            for (Iterator<float[]> it = bullets.iterator(); it.hasNext(); ) {
                float[] b = it.next();
                b[0] += b[2] * dt;
                b[1] += b[3] * dt;
                b[4] -= dt;
                if (b[4] <= 0f) it.remove();
            }
        }

        zoneTime += dt;
        zoneR = Math.max(150f, MAP * 0.75f - zoneTime * 12f);
        if (Math.hypot(px - MAP / 2f, py - MAP / 2f) > zoneR) {
            hp -= 10f * dt;
        }
        if (hp <= 0f) reset();
    }

    private void reset() {
        hp = 100f;
        px = py = MAP / 2f;
        zoneTime = 0f;
        zoneR = MAP * 0.75f;
        synchronized (bullets) { bullets.clear(); }
    }

    private void draw(Canvas c) {
        c.drawColor(Color.rgb(45, 70, 35));

        float camX = px - screenW / 2f;
        float camY = py - screenH / 2f;
        c.save();
        c.translate(-camX, -camY);

        // grid
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2f);
        paint.setColor(Color.argb(40, 255, 255, 255));
        for (float g = 0f; g <= MAP; g += 150f) {
            c.drawLine(g, 0f, g, MAP, paint);
            c.drawLine(0f, g, MAP, g, paint);
        }

        // zona
        paint.setStrokeWidth(10f);
        paint.setColor(Color.argb(200, 255, 60, 60));
        c.drawCircle(MAP / 2f, MAP / 2f, zoneR, paint);

        // peluru
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.YELLOW);
        synchronized (bullets) {
            for (float[] b : bullets) c.drawCircle(b[0], b[1], 6f, paint);
        }

        // player
        drawPlayer(c);

        c.restore();

        // HUD
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        paint.setTextSize(44f);
        c.drawText("HP " + (int) Math.max(hp, 0f), 40f, 70f, paint);
        c.drawText("Zona: " + (int) zoneR, 40f, 130f, paint);

        // joystick
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(4f);
        paint.setColor(Color.argb(120, 255, 255, 255));
        if (joyId != -1) {
            c.drawCircle(joyCX, joyCY, JOY_MAX, paint);
            c.drawCircle(joyCX + joyX * JOY_MAX, joyCY + joyY * JOY_MAX, 50f, paint);
        }

        // tombol tembak
        c.drawCircle(screenW - 160f, screenH - 160f, 100f, paint);
    }

    private void drawPlayer(Canvas c) {
        paint.setStyle(Paint.Style.FILL);

        // ransel, di belakang karakter (berlawanan arah bidik)
        paint.setColor(Color.rgb(120, 85, 50));
        c.drawCircle(px - aimX * 16f, py - aimY * 16f, 13f, paint);

        // badan seragam olive
        paint.setColor(Color.rgb(75, 95, 60));
        c.drawCircle(px, py, 24f, paint);

        // helm gelap
        paint.setColor(Color.rgb(35, 40, 35));
        c.drawCircle(px, py, 14f, paint);

        // senjata, menghadap arah bidik
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(8f);
        paint.setColor(Color.DKGRAY);
        c.drawLine(px, py, px + aimX * 40f, py + aimY * 40f, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int idx = e.getActionIndex();
        int id = e.getPointerId(idx);

        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                if (e.getX(idx) < screenW / 2f) {
                    joyId = id;
                    joyCX = e.getX(idx);
                    joyCY = e.getY(idx);
                } else {
                    fireId = id;
                }
                break;

            case MotionEvent.ACTION_MOVE:
                if (joyId != -1) {
                    int i = e.findPointerIndex(joyId);
                    if (i >= 0) {
                        float dx = e.getX(i) - joyCX;
                        float dy = e.getY(i) - joyCY;
                        float len = (float) Math.hypot(dx, dy);
                        float k = len > JOY_MAX ? JOY_MAX / len : 1f;
                        joyX = dx * k / JOY_MAX;
                        joyY = dy * k / JOY_MAX;
                    }
                }
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
                if (id == joyId) { joyId = -1; joyX = 0f; joyY = 0f; }
                if (id == fireId) fireId = -1;
                break;

            case MotionEvent.ACTION_CANCEL:
                joyId = -1; fireId = -1; joyX = 0f; joyY = 0f;
                break;
        }
        return true;
    }

    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
