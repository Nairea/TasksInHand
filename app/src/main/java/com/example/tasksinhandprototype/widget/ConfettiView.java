package com.example.tasksinhandprototype.widget;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

//overlay that fires off "confetti"
public class ConfettiView extends View {

    private static final int[] COLORS = {
            0xFFE74C3C, 0xFFF1C40F, 0xFF2ECC71, 0xFF3498DB,
            0xFF9B59B6, 0xFFE67E22, 0xFF1ABC9C, 0xFFFF6F91
    };

    private static class Particle {
        float x, y, vx, vy, size, rotation, rotationSpeed, age, life;
        int baseColor;
        boolean rectangle;
    }

    private final List<Particle> particles = new ArrayList<>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Random random = new Random();
    private ValueAnimator ticker;
    private long lastFrameUptime;
    private float gravity;

    public ConfettiView(Context c) { super(c); init(); }
    public ConfettiView(Context c, AttributeSet a) { super(c, a); init(); }
    public ConfettiView(Context c, AttributeSet a, int s) { super(c, a, s); init(); }

    private void init() {
        setWillNotDraw(false);
        gravity = getResources().getDisplayMetrics().density * 900f; // px/s^2
    }

    //each use stacks more particles which lets users complete a bunch at once for a blast of confetti.
    public void burst(int streak) {
        post(() -> addBurst(streak));
    }

    private void addBurst(int streak) {
        int width = getWidth(), height = getHeight();
        if (width == 0 || height == 0) {
            width = getResources().getDisplayMetrics().widthPixels;
            height = getResources().getDisplayMetrics().heightPixels;
        }
        if (width == 0 || height == 0) return;

        int level = Math.max(0, streak);
        int count = Math.min(80 + level * 12, 260);
        float density = getResources().getDisplayMetrics().density;
        float spread = (1.0f + Math.min(level, 10) * 0.12f);
        float life = 1.3f + Math.min(level, 8) * 0.12f;
        float originX = width / 2f, originY = height * 0.55f;

        for (int i = 0; i < count; i++) {
            Particle p = new Particle();
            p.x = originX + (random.nextFloat() - 0.5f) * width * 0.2f;
            p.y = originY;
            double angle = Math.toRadians(-90 + (random.nextFloat() - 0.5f) * 140 * spread);
            float speed = (600 + random.nextFloat() * 700) * density;
            p.vx = (float) Math.cos(angle) * speed;
            p.vy = (float) Math.sin(angle) * speed;
            p.size = (6 + random.nextFloat() * 8) * density;
            p.baseColor = COLORS[random.nextInt(COLORS.length)];
            p.rotation = random.nextFloat() * 360;
            p.rotationSpeed = (random.nextFloat() - 0.5f) * 720;
            p.rectangle = random.nextBoolean();
            p.age = 0f;
            p.life = life;
            particles.add(p);
        }
        ensureTicking();
    }

    private void ensureTicking() {
        if (ticker != null && ticker.isRunning()) return;
        lastFrameUptime = 0L;
        ticker = ValueAnimator.ofFloat(0f, 1f);
        ticker.setDuration(1000);
        ticker.setRepeatCount(ValueAnimator.INFINITE);
        ticker.setInterpolator(new LinearInterpolator());
        ticker.addUpdateListener(a -> tick());
        ticker.start();
    }

    private void tick() {
        long now = SystemClock.uptimeMillis();
        float dt = lastFrameUptime == 0 ? 0 : (now - lastFrameUptime) / 1000f;
        lastFrameUptime = now;
        if (dt > 0.05f) dt = 0.05f;

        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            p.age += dt;
            if (p.age >= p.life) { it.remove(); continue; }
            p.vy += gravity * dt;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.rotation += p.rotationSpeed * dt;
            p.size *= (1f - 0.09f * dt);
        }
        invalidate();
        if (particles.isEmpty() && ticker != null) { ticker.cancel(); ticker = null; }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        for (Particle p : particles) {
            float fade = 1f - (p.age / p.life);
            int color = (p.baseColor & 0x00FFFFFF) | ((int) (255 * Math.max(0f, fade)) << 24);
            paint.setColor(color);
            canvas.save();
            canvas.rotate(p.rotation, p.x, p.y);
            if (p.rectangle) {
                rect.set(p.x - p.size / 2, p.y - p.size / 4, p.x + p.size / 2, p.y + p.size / 4);
                canvas.drawRect(rect, paint);
            } else {
                canvas.drawCircle(p.x, p.y, p.size / 2, paint);
            }
            canvas.restore();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        if (ticker != null) { ticker.cancel(); ticker = null; }
        super.onDetachedFromWindow();
    }
}