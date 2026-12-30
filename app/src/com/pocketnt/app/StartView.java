package com.pocketnt.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

/**
 * What is seen while the app starts: a P is drawn in one line and a play triangle comes into it. It ends on the picture of
 * the app's icon and then stands still, so that Windows has the processor to itself; it goes when what is behind it is ready, and a touch
 * sends it away.
 */
final class StartView extends View {
    /** When the mark is whole and nothing moves any more. */
    private static final float WHOLE = 1.3f, FADE = 0.3f;

    private final Paint glass = new Paint(Paint.ANTI_ALIAS_FLAG), red = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint back = new Paint();
    private final Path letter = new Path(), drawn = new Path(), play = new Path();
    private final PathMeasure measure;
    private final boolean moves = ValueAnimator.areAnimatorsEnabled();
    private long since;        // when the first picture was drawn
    private boolean ready;
    private float leaving = -1;  // since when, in seconds

    StartView(Context c) {
        super(c);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        // The same shapes as in ic_launcher_foreground.xml; the P is a line with round ends here.
        letter.moveTo(25, 84);
        letter.lineTo(25, 37);
        letter.arcTo(25, 16, 67, 58, 180, 90, false);
        letter.lineTo(54, 16);
        letter.arcTo(30, 16, 78, 64, 270, 180, false);
        letter.lineTo(51, 64);
        measure = new PathMeasure(letter, false);
        play.moveTo(44, 33);
        play.lineTo(57.5f, 40.5f);
        play.lineTo(44, 48);
        play.close();
        glass.setStyle(Paint.Style.STROKE);
        glass.setStrokeWidth(16);
        glass.setStrokeCap(Paint.Cap.ROUND);
        glass.setShader(new LinearGradient(17, 8, 72, 92, new int[] {0xF5FFFFFF, 0xB8FFFFFF, 0xD9FFFFFF}, null, Shader.TileMode.CLAMP));
        red.setStyle(Paint.Style.FILL_AND_STROKE);
        red.setStrokeWidth(6.5f);
        red.setStrokeJoin(Paint.Join.ROUND);
        red.setShader(new LinearGradient(41, 30, 51, 51, new int[] {0xFFFFB08F, 0xFFFF6B42, 0xFFEC3F1C}, null, Shader.TileMode.CLAMP));
    }

    /** What is behind this can be seen; from any thread. */
    void ready() {
        post(() -> {
            ready = true;
            invalidate();
        });
    }

    /** How far t is from a to b, 0 to 1. */
    private static float part(float t, float a, float b) {
        return Math.max(0, Math.min(1, (t - a) / (b - a)));
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        back.setShader(new LinearGradient(0, 0, w, h, new int[] {0xFF18A9BE, 0xFF0A7C9E, 0xFF04355E}, null, Shader.TileMode.CLAMP));
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN && leaving < 0) leaving = seconds();
        invalidate();
        return true;
    }

    private float seconds() {
        return since == 0 ? 0 : (SystemClock.uptimeMillis() - since) / 1000f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (since == 0) since = SystemClock.uptimeMillis();
        float now = seconds();
        if (leaving < 0 && ready && (now >= WHOLE || !moves)) leaving = now;
        if (leaving >= 0) {
            setAlpha(1 - part(now, leaving, leaving + FADE));
            if (now >= leaving + FADE) {
                post(() -> {
                    if (getParent() instanceof ViewGroup) ((ViewGroup) getParent()).removeView(this);
                });
                return;
            }
        }
        canvas.drawPaint(back);
        float t = moves ? Math.min(now, WHOLE) : WHOLE;
        float unit = Math.min(getHeight(), getWidth()) * .3f / 84;
        float line = part(t, 0, .7f), come = part(t, .6f, .95f), d = t - .95f;
        canvas.translate(getWidth() / 2f, getHeight() / 2f);
        canvas.scale(unit, unit);
        canvas.translate(-51.5f, -50);
        if (line < 1) {
            drawn.rewind();
            measure.getSegment(0, measure.getLength() * line * line * (3 - 2 * line), drawn, true);
        }
        canvas.drawPath(line < 1 ? drawn : letter, glass);
        if (come > 0) {
            // It comes from the left, and swings a little where it stops.
            float swing = d > 0 && t < WHOLE ? 2.5f * (float) (Math.exp(-9 * d) * Math.sin(18 * d)) : 0;
            canvas.translate(-14 * (1 - come) * (1 - come) + swing, 0);
            canvas.scale(come, come, 48.5f, 40.5f);
            canvas.drawPath(play, red);
        }
        if (leaving >= 0 || moves && now < WHOLE) postInvalidateOnAnimation();
    }
}
