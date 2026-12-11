package com.example.all_in_onecontroller.features.tourguide;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.PathParser;

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.features.tourguide.model.TourGuideModels.Destination;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Interactive offline vector map of Somalia with plotted tourist destination pins.
 * Maps verified latitude/longitude coordinates onto the Somalia SVG outline.
 */
public class SomaliaTravelMapView extends View {

    // Somalia geographic bounding box (verified extents)
    private static final double MIN_LAT = -1.68;
    private static final double MAX_LAT = 11.99;
    private static final double MIN_LNG = 40.98;
    private static final double MAX_LNG = 51.42;

    private final List<Path> originalPaths = new ArrayList<>();
    private final List<Path> scaledPaths = new ArrayList<>();
    private final List<Destination> destinations = new ArrayList<>();
    private final List<PinPoint> pinPoints = new ArrayList<>();

    private final RectF originalBounds = new RectF();
    private final Matrix scaleMatrix = new Matrix();

    private Paint paintLandFill;
    private Paint paintLandStroke;
    private Paint paintPinNormal;
    private Paint paintPinSelected;
    private Paint paintPinHalo;
    private Paint paintLabelBg;
    private Paint paintLabelText;

    private int selectedDestinationId = -1;
    private boolean svgLoaded = false;
    private OnMarkerSelectedListener listener;

    public interface OnMarkerSelectedListener {
        void onMarkerSelected(Destination destination);
    }

    public SomaliaTravelMapView(Context context) {
        super(context);
        init();
    }

    public SomaliaTravelMapView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        int nightFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        boolean isNight = nightFlags == Configuration.UI_MODE_NIGHT_YES;
        float density = getResources().getDisplayMetrics().density;

        paintLandFill = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintLandFill.setStyle(Paint.Style.FILL);
        paintLandFill.setColor(Color.parseColor(isNight ? "#15332E" : "#DCEFE9"));

        paintLandStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintLandStroke.setStyle(Paint.Style.STROKE);
        paintLandStroke.setStrokeWidth(1.4f * density);
        paintLandStroke.setColor(Color.parseColor(isNight ? "#4DB6AC" : "#087E70"));

        paintPinNormal = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintPinNormal.setStyle(Paint.Style.FILL);
        paintPinNormal.setColor(Color.parseColor(isNight ? "#4DB6AC" : "#087E70"));

        paintPinSelected = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintPinSelected.setStyle(Paint.Style.FILL);
        paintPinSelected.setColor(Color.parseColor("#D6A85F"));

        paintPinHalo = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintPinHalo.setStyle(Paint.Style.FILL);
        paintPinHalo.setColor(Color.WHITE);

        paintLabelBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintLabelBg.setStyle(Paint.Style.FILL);
        paintLabelBg.setColor(Color.parseColor(isNight ? "#E6101B19" : "#F0172B29"));

        paintLabelText = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintLabelText.setColor(Color.WHITE);
        paintLabelText.setTextSize(11.5f * density);
        paintLabelText.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        paintLabelText.setTextAlign(Paint.Align.CENTER);

        loadSvgAsync();
    }

    public void setOnMarkerSelectedListener(OnMarkerSelectedListener listener) {
        this.listener = listener;
    }

    public void setDestinations(List<Destination> list) {
        destinations.clear();
        if (list != null) {
            destinations.addAll(list);
            if (selectedDestinationId == -1 && !destinations.isEmpty()) {
                selectedDestinationId = destinations.get(0).id;
            }
        }
        rebuildTransformedGeometry(getWidth(), getHeight());
        invalidate();
    }

    public void setSelectedDestinationId(int id) {
        this.selectedDestinationId = id;
        invalidate();
    }

    private void loadSvgAsync() {
        new Thread(() -> {
            List<Path> parsed = new ArrayList<>();
            RectF bounds = new RectF();
            try (InputStream is = getResources().openRawResource(R.raw.somalia)) {
                XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
                factory.setNamespaceAware(false);
                XmlPullParser xpp = factory.newPullParser();
                xpp.setInput(is, "UTF-8");

                int eventType = xpp.getEventType();
                while (eventType != XmlPullParser.END_DOCUMENT) {
                    if (eventType == XmlPullParser.START_TAG && "path".equals(xpp.getName())) {
                        String d = xpp.getAttributeValue(null, "d");
                        if (d != null) {
                            Path path = PathParser.createPathFromPathData(d);
                            if (path != null) {
                                parsed.add(path);
                                RectF b = new RectF();
                                path.computeBounds(b, true);
                                bounds.union(b);
                            }
                        }
                    }
                    eventType = xpp.next();
                }
            } catch (Exception ignored) {
            }

            post(() -> {
                originalPaths.clear();
                originalPaths.addAll(parsed);
                originalBounds.set(bounds);
                svgLoaded = !originalPaths.isEmpty();
                rebuildTransformedGeometry(getWidth(), getHeight());
                invalidate();
            });
        }).start();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        rebuildTransformedGeometry(w, h);
    }

    private void rebuildTransformedGeometry(int w, int h) {
        if (!svgLoaded || originalBounds.isEmpty() || w <= 0 || h <= 0) return;

        float pad = 20f * getResources().getDisplayMetrics().density;
        float availW = Math.max(1f, w - pad * 2f);
        float availH = Math.max(1f, h - pad * 2f);

        float scale = Math.min(availW / originalBounds.width(), availH / originalBounds.height());
        float dx = (w - originalBounds.width() * scale) / 2f;
        float dy = (h - originalBounds.height() * scale) / 2f;

        scaleMatrix.reset();
        scaleMatrix.postTranslate(-originalBounds.left, -originalBounds.top);
        scaleMatrix.postScale(scale, scale);
        scaleMatrix.postTranslate(dx, dy);

        scaledPaths.clear();
        for (Path orig : originalPaths) {
            Path p = new Path(orig);
            p.transform(scaleMatrix);
            scaledPaths.add(p);
        }

        pinPoints.clear();
        float[] pt = new float[2];
        for (Destination d : destinations) {
            double normX = (d.longitude - MIN_LNG) / (MAX_LNG - MIN_LNG);
            double normY = (MAX_LAT - d.latitude) / (MAX_LAT - MIN_LAT);
            normX = Math.max(0.03, Math.min(0.97, normX));
            normY = Math.max(0.03, Math.min(0.97, normY));

            pt[0] = (float) (originalBounds.left + normX * originalBounds.width());
            pt[1] = (float) (originalBounds.top + normY * originalBounds.height());
            scaleMatrix.mapPoints(pt);
            pinPoints.add(new PinPoint(d, pt[0], pt[1]));
        }
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        for (Path p : scaledPaths) {
            canvas.drawPath(p, paintLandFill);
            canvas.drawPath(p, paintLandStroke);
        }

        float density = getResources().getDisplayMetrics().density;
        PinPoint selectedPin = null;

        for (PinPoint pin : pinPoints) {
            if (pin.destination.id == selectedDestinationId) {
                selectedPin = pin;
                continue;
            }
            canvas.drawCircle(pin.x, pin.y, 8.5f * density, paintPinHalo);
            canvas.drawCircle(pin.x, pin.y, 6f * density, paintPinNormal);
        }

        if (selectedPin != null) {
            canvas.drawCircle(selectedPin.x, selectedPin.y, 13f * density, paintPinHalo);
            canvas.drawCircle(selectedPin.x, selectedPin.y, 9.5f * density, paintPinSelected);

            String label = selectedPin.destination.name;
            float textW = paintLabelText.measureText(label);
            float pillPadH = 10f * density;
            float pillH = 24f * density;
            float pillW = textW + pillPadH * 2f;

            float cx = Math.max(pillW / 2f + 8f * density,
                    Math.min(getWidth() - pillW / 2f - 8f * density, selectedPin.x));
            float top = selectedPin.y - 16f * density - pillH;
            if (top < 8f * density) {
                top = selectedPin.y + 18f * density;
            }

            RectF pillRect = new RectF(cx - pillW / 2f, top, cx + pillW / 2f, top + pillH);
            canvas.drawRoundRect(pillRect, 12f * density, 12f * density, paintLabelBg);

            Paint.FontMetrics fm = paintLabelText.getFontMetrics();
            float baseline = pillRect.centerY() - (fm.ascent + fm.descent) / 2f;
            canvas.drawText(label, pillRect.centerX(), baseline, paintLabelText);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP) {
            float tx = event.getX();
            float ty = event.getY();
            float maxDist = 36f * getResources().getDisplayMetrics().density;

            PinPoint closest = null;
            float bestDist = Float.MAX_VALUE;
            for (PinPoint pin : pinPoints) {
                float dist = (float) Math.hypot(tx - pin.x, ty - pin.y);
                if (dist < bestDist && dist <= maxDist) {
                    bestDist = dist;
                    closest = pin;
                }
            }

            if (closest != null) {
                selectedDestinationId = closest.destination.id;
                invalidate();
                performClick();
                if (listener != null) {
                    listener.onMarkerSelected(closest.destination);
                }
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private static class PinPoint {
        final Destination destination;
        final float x;
        final float y;

        PinPoint(Destination destination, float x, float y) {
            this.destination = destination;
            this.x = x;
            this.y = y;
        }
    }
}
