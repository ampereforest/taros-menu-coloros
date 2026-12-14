package com.oplus.settings.feature.othersettings.taro;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;
import android.view.animation.DecelerateInterpolator;

/**
 * 1:1 Native ColorOS Color Wheel powered directly by Settings.apk's exact
 * ScreenColorTemperateBall assets:
 *  - Wheel bitmap:  0x7f081264 (drawable/screen_color_preview)
 *  - Ring thumb:    0x7f080ca2 (drawable/ic_color_cicle)
 *  - Dimensions:    0x7f071156 (250dp), 0x7f071155 (20dp pad), 0x7f071154 (60dp thumb)
 * Never writes to Settings.System (keeps user display color temperature 100% untouched).
 */
public final class TaroColorWheelView extends View {
    private static final String TAG = "TaroCustomAbout";

    private static final int DRAWABLE_WHEEL = 0x7f081264;
    private static final int DRAWABLE_THUMB = 0x7f080ca2;
    private static final int DIMEN_BALL_WIDTH = 0x7f071156;
    private static final int DIMEN_BALL_PADDING = 0x7f071155;
    private static final int DIMEN_THUMB_WIDTH = 0x7f071154;

    public interface OnColorSelectedListener {
        void onColorSelected(int argb, boolean fromUser);
    }

    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Rect mWheelRect = new Rect();
    private final float[] mRimHues = new float[360];
    private boolean mRimHuesReady = false;

    private Bitmap mWheelBmp;
    private Bitmap mThumbBmp;
    private int mViewSizePx;
    private int mPadPx;
    private int mThumbSizePx;

    private float mCenterX;
    private float mCenterY;
    private float mRadius;
    private float mThumbX;
    private float mThumbY;
    private boolean mThumbInitialized = false;

    private int mCurrentColor = TaroCustomAboutPrefs.DEFAULT_COLOROS_COLOR;
    private OnColorSelectedListener mListener;
    private ValueAnimator mAnim;

    public TaroColorWheelView(Context ctx) {
        super(ctx);
        float d = ctx.getResources().getDisplayMetrics().density;
        mViewSizePx = loadDimenPx(ctx, DIMEN_BALL_WIDTH, Math.round(250.0f * d));
        mPadPx = loadDimenPx(ctx, DIMEN_BALL_PADDING, Math.round(20.0f * d));
        mThumbSizePx = loadDimenPx(ctx, DIMEN_THUMB_WIDTH, Math.round(60.0f * d));
        setPadding(mPadPx, mPadPx, mPadPx, mPadPx);

        mWheelBmp = loadDrawableBitmap(ctx, DRAWABLE_WHEEL, mViewSizePx - mPadPx * 2);
        mThumbBmp = loadDrawableBitmap(ctx, DRAWABLE_THUMB, mThumbSizePx);
        buildRimHueTable();

        mCenterX = mViewSizePx * 0.5f;
        mCenterY = mViewSizePx * 0.5f;
        mRadius = Math.max(1.0f, (mViewSizePx - mPadPx * 2) * 0.5f);
        mThumbX = mCenterX;
        mThumbY = mCenterY;
        mThumbInitialized = true;
    }

    private static int loadDimenPx(Context ctx, int resId, int fallback) {
        try {
            int px = ctx.getResources().getDimensionPixelSize(resId);
            if (px > 0) return px;
        } catch (Throwable ignored) {}
        return fallback;
    }

    private static Bitmap loadDrawableBitmap(Context ctx, int resId, int targetSize) {
        try {
            Drawable dr = ctx.getResources().getDrawable(resId, ctx.getTheme());
            if (dr == null) return null;
            if (dr instanceof BitmapDrawable) {
                Bitmap raw = ((BitmapDrawable) dr).getBitmap();
                if (raw != null && targetSize > 0) {
                    if (raw.getWidth() == targetSize && raw.getHeight() == targetSize) {
                        return raw;
                    }
                    return Bitmap.createScaledBitmap(raw, targetSize, targetSize, true);
                }
                return raw;
            }
            int s = targetSize > 0 ? targetSize : 256;
            Bitmap out = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(out);
            dr.setBounds(0, 0, s, s);
            dr.draw(c);
            return out;
        } catch (Throwable t) {
            Log.w(TAG, "Failed loading wheel bitmap 0x" + Integer.toHexString(resId), t);
            return null;
        }
    }

    private void buildRimHueTable() {
        if (mWheelBmp == null) return;
        int w = mWheelBmp.getWidth();
        int h = mWheelBmp.getHeight();
        if (w < 8 || h < 8) return;
        float cx = (w - 1) * 0.5f;
        float cy = (h - 1) * 0.5f;
        float sampleR = Math.min(cx, cy) * 0.82f;
        float[] hsv = new float[3];
        for (int deg = 0; deg < 360; deg++) {
            double rad = Math.toRadians(deg);
            int px = Math.max(0, Math.min(w - 1, Math.round(cx + (float) Math.cos(rad) * sampleR)));
            int py = Math.max(0, Math.min(h - 1, Math.round(cy + (float) Math.sin(rad) * sampleR)));
            int rgb = mWheelBmp.getPixel(px, py);
            Color.RGBToHSV(Color.red(rgb), Color.green(rgb), Color.blue(rgb), hsv);
            mRimHues[deg] = hsv[0];
        }
        mRimHuesReady = true;
    }

    public void setOnColorSelectedListener(OnColorSelectedListener listener) {
        mListener = listener;
    }

    public int getCurrentColor() {
        return mCurrentColor;
    }

    public void setColor(int argb, boolean animate) {
        int norm = TaroCustomAboutPrefs.normalizeColor(argb);
        mCurrentColor = norm;
        float[] target = pointForColor(norm);
        if (!mThumbInitialized || !animate) {
            cancelAnim();
            mThumbX = target[0];
            mThumbY = target[1];
            mThumbInitialized = true;
            invalidate();
            return;
        }
        cancelAnim();
        final float sx = mThumbX;
        final float sy = mThumbY;
        final float tx = target[0];
        final float ty = target[1];
        mAnim = ValueAnimator.ofFloat(0.0f, 1.0f);
        mAnim.setDuration(220L);
        mAnim.setInterpolator(new DecelerateInterpolator());
        mAnim.addUpdateListener(va -> {
            float f = (Float) va.getAnimatedValue();
            mThumbX = sx + (tx - sx) * f;
            mThumbY = sy + (ty - sy) * f;
            invalidate();
        });
        mAnim.start();
    }

    private void cancelAnim() {
        if (mAnim != null) {
            mAnim.cancel();
            mAnim = null;
        }
    }

    private float[] pointForColor(int argb) {
        if (argb == TaroCustomAboutPrefs.DEFAULT_COLOROS_COLOR) {
            return new float[]{mCenterX, mCenterY};
        }
        float[] hsv = new float[3];
        Color.RGBToHSV(Color.red(argb), Color.green(argb), Color.blue(argb), hsv);
        float sat = hsv[1];
        if (sat < 0.04f) {
            return new float[]{mCenterX, mCenterY};
        }
        int bestDeg = Math.round(hsv[0]) % 360;
        if (mRimHuesReady) {
            float bestDiff = 999.0f;
            for (int deg = 0; deg < 360; deg++) {
                float diff = Math.abs(mRimHues[deg] - hsv[0]);
                if (diff > 180.0f) diff = 360.0f - diff;
                if (diff < bestDiff) {
                    bestDiff = diff;
                    bestDeg = deg;
                }
            }
        }
        float norm = (float) Math.pow(Math.max(0.0f, Math.min(1.0f, sat)), 1.0 / 0.85);
        double rad = Math.toRadians(bestDeg);
        float x = mCenterX + (float) Math.cos(rad) * mRadius * norm;
        float y = mCenterY + (float) Math.sin(rad) * mRadius * norm;
        return new float[]{x, y};
    }

    private int colorForPoint(float x, float y) {
        float dx = x - mCenterX;
        float dy = y - mCenterY;
        float dist = (float) Math.hypot(dx, dy);
        float norm = Math.min(1.0f, dist / Math.max(1.0f, mRadius));
        if (norm < 0.08f) {
            return TaroCustomAboutPrefs.DEFAULT_COLOROS_COLOR;
        }
        double rad = Math.atan2(dy, dx);
        int deg = (int) Math.round(Math.toDegrees(rad));
        deg = ((deg % 360) + 360) % 360;
        float hue = mRimHuesReady ? mRimHues[deg] : (float) deg;
        float sat = (float) Math.pow(norm, 0.85);
        return Color.HSVToColor(0xFF, new float[]{hue, Math.max(0.0f, Math.min(1.0f, sat)), 1.0f});
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int s = mViewSizePx;
        setMeasuredDimension(s, s);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        int side = Math.min(w, h);
        mCenterX = w * 0.5f;
        mCenterY = h * 0.5f;
        int left = (w - side) / 2 + mPadPx;
        int top = (h - side) / 2 + mPadPx;
        int right = left + Math.max(1, side - mPadPx * 2);
        int bottom = top + Math.max(1, side - mPadPx * 2);
        mWheelRect.set(left, top, right, bottom);
        mRadius = Math.max(1.0f, (right - left) * 0.5f);
        float[] pt = pointForColor(mCurrentColor);
        mThumbX = pt[0];
        mThumbY = pt[1];
        mThumbInitialized = true;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (mWheelRect.isEmpty()) {
            int left = mPadPx;
            int top = mPadPx;
            int right = Math.max(left + 1, getWidth() - mPadPx);
            int bottom = Math.max(top + 1, getHeight() - mPadPx);
            mWheelRect.set(left, top, right, bottom);
        }
        if (mWheelBmp != null) {
            canvas.drawBitmap(mWheelBmp, null, mWheelRect, mPaint);
        }
        if (mThumbBmp != null) {
            float halfW = mThumbBmp.getWidth() * 0.5f;
            float halfH = mThumbBmp.getHeight() * 0.5f;
            canvas.drawBitmap(mThumbBmp, mThumbX - halfW, mThumbY - halfH, mPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled() || event == null) return false;
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            float dx = event.getX() - mCenterX;
            float dy = event.getY() - mCenterY;
            if (Math.hypot(dx, dy) > mRadius + mPadPx) {
                return false;
            }
            cancelAnim();
            ViewParent p = getParent();
            if (p != null) p.requestDisallowInterceptTouchEvent(true);
            updateTouchPoint(event.getX(), event.getY());
            return true;
        } else if (action == MotionEvent.ACTION_MOVE) {
            ViewParent p = getParent();
            if (p != null) p.requestDisallowInterceptTouchEvent(true);
            updateTouchPoint(event.getX(), event.getY());
            return true;
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            ViewParent p = getParent();
            if (p != null) p.requestDisallowInterceptTouchEvent(false);
            updateTouchPoint(event.getX(), event.getY());
            performClick();
            return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private void updateTouchPoint(float rawX, float rawY) {
        float dx = rawX - mCenterX;
        float dy = rawY - mCenterY;
        float dist = (float) Math.hypot(dx, dy);
        float maxR = Math.max(1.0f, mRadius);
        if (dist > maxR) {
            float scale = maxR / dist;
            dx *= scale;
            dy *= scale;
        }
        mThumbX = mCenterX + dx;
        mThumbY = mCenterY + dy;
        invalidate();

        int nextColor = colorForPoint(mThumbX, mThumbY);
        if (nextColor != mCurrentColor) {
            mCurrentColor = nextColor;
            if (mListener != null) {
                mListener.onColorSelected(mCurrentColor, true);
            }
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelAnim();
        super.onDetachedFromWindow();
    }
}
