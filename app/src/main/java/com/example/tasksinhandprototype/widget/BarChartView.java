package com.example.tasksinhandprototype.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class BarChartView extends View {

    //category label + count
    public static class Bar {
        public final String label;
        public final int value;
        public Bar(String label, int value) {
            this.label = label;
            this.value = value;
        }
    }

    private static final int[] COLORS = {
            0xFF3498DB, 0xFF2ECC71, 0xFFE67E22, 0xFF9B59B6, 0xFFE74C3C, 0xFF1ABC9C
    };

    private final List<Bar> bars = new ArrayList<>();
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final float density;

    public BarChartView(Context c) { super(c); density = density(c); }
    public BarChartView(Context c, AttributeSet a) { super(c, a); density = density(c); }
    public BarChartView(Context c, AttributeSet a, int s) { super(c, a, s); density = density(c); }

    private static float density(Context c) {
        return c.getResources().getDisplayMetrics().density;
    }

    //replaces data and redraws screen
    public void setData(List<Bar> data) {
        bars.clear();
        if (data != null) bars.addAll(data);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        textPaint.setTextAlign(Paint.Align.CENTER);

        if (bars.isEmpty()) {
            textPaint.setColor(0xFF667077);
            textPaint.setTextSize(14 * density);
            canvas.drawText("No completions yet", getWidth() / 2f, getHeight() / 2f, textPaint);
            return;
        }

        //tallest bar is the limit, so start the chart there.
        int max = 1;
        for (Bar b : bars) max = Math.max(max, b.value);

        //reserve space at bottom for labels and top for numbers
        float labelArea  = 22 * density;
        float valueArea  = 18 * density;
        float chartBottom = getHeight() - labelArea;
        float chartHeight = chartBottom - valueArea;

        int n = bars.size();
        //space needed per bar
        float slot = getWidth() / (float) n;
        float barWidth = slot * 0.5f;

        for (int i = 0; i < n; i++) {
            Bar b = bars.get(i);
            //scale height to the tallest
            float h = chartHeight * (b.value / (float) max);
            //centered x
            float cx = slot * i + slot / 2f;
            float barTop = chartBottom - h;

            barPaint.setColor(COLORS[i % COLORS.length]);
            rect.set(cx - barWidth / 2f, barTop, cx + barWidth / 2f, chartBottom);
            canvas.drawRoundRect(rect, 8 * density, 8 * density, barPaint);

            //the number above the bar
            textPaint.setColor(0xFF212121);
            textPaint.setTextSize(12 * density);
            canvas.drawText(String.valueOf(b.value), cx, barTop - 4 * density, textPaint);

            //the label below it
            textPaint.setColor(0xFF667077);
            textPaint.setTextSize(11 * density);
            canvas.drawText(b.label, cx, getHeight() - 6 * density, textPaint);
        }
    }
}