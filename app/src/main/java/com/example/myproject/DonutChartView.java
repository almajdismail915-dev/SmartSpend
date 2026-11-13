package com.example.myproject;


import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class DonutChartView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private float[] values = new float[0];
    private int[] colors = new int[0];

    public DonutChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint.setStyle(Paint.Style.STROKE);
    }

    public void setData(float[] values, int[] colors) {
        this.values = values;
        this.colors = colors;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float total = 0;
        for (float v : values) total += v;
        if (total <= 0) return;

        float stroke = getWidth() * 0.22f;
        paint.setStrokeWidth(stroke);
        float pad = stroke / 2f;
        rect.set(pad, pad, getWidth() - pad, getHeight() - pad);

        float start = -90f; // start at the top
        for (int i = 0; i < values.length; i++) {
            float sweep = values[i] / total * 360f;
            paint.setColor(colors[i]);
            canvas.drawArc(rect, start, sweep, false, paint);
            start += sweep;
        }
    }
}