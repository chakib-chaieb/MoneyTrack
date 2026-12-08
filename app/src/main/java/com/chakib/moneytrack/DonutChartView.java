package com.chakib.moneytrack;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.Locale;

public class DonutChartView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private final int[] colors = {
            0xFF21D6A3,
            0xFFFF647C,
            0xFFFFC857,
            0xFF579BFF,
            0xFFB58AFF,
            0xFFFF9F5A,
            0xFF48C9B0
    };

    private String[] labels = new String[0];
    private double[] values = new double[0];

    private double total = 0;

    public DonutChartView(Context context) {
        super(context);
        init();
    }

    public DonutChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paint.setAntiAlias(true);
        paint.setStrokeCap(Paint.Cap.BUTT);
    }

    public void setData(String[] labels, double[] values) {

        this.labels = labels;
        this.values = values;

        total = 0;

        for (double value : values) {
            if (value > 0) {
                total += value;
            }
        }

        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;

        float strokeWidth = dp(25);
        float radius = Math.min(getWidth(), getHeight()) / 2f
                - strokeWidth - dp(8);

        rect.set(
                centerX - radius,
                centerY - radius,
                centerX + radius,
                centerY + radius
        );

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(strokeWidth);
        paint.setColor(0xFF26364B);

        canvas.drawArc(rect, 0, 360, false, paint);

        if (total <= 0) {
            drawCenterText(canvas, centerX, centerY, "No data");
            return;
        }

        float startAngle = -90f;

        for (int i = 0; i < values.length; i++) {

            if (values[i] <= 0) {
                continue;
            }

            float sweepAngle = (float) (
                    values[i] / total * 360
            );

            paint.setColor(colors[i % colors.length]);

            canvas.drawArc(
                    rect,
                    startAngle,
                    sweepAngle,
                    false,
                    paint
            );

            startAngle += sweepAngle;
        }

        drawCenterText(
                canvas,
                centerX,
                centerY,
                String.format(Locale.US, "%.2f", total)
        );
    }

    private void drawCenterText(
            Canvas canvas,
            float centerX,
            float centerY,
            String amount
    ) {

        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setColor(0xFF9BA9BB);
        paint.setTextSize(dp(12));

        canvas.drawText(
                "TOTAL EXPENSES",
                centerX,
                centerY - dp(8),
                paint
        );

        paint.setColor(0xFFFFFFFF);
        paint.setTextSize(dp(19));
        paint.setFakeBoldText(true);

        canvas.drawText(
                amount,
                centerX,
                centerY + dp(20),
                paint
        );

        paint.setFakeBoldText(false);
    }

    private float dp(float value) {
        return value * getResources()
                .getDisplayMetrics().density;
    }
}
