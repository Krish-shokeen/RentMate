package com.krish.rentmate.utils;

import android.content.Context;

import com.krish.rentmate.models.Property;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MapUtils {

    public static MapView createOsmMapView(Context context) {
        Configuration.getInstance().setUserAgentValue(context.getPackageName());
        MapView mapView = new MapView(context);
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(12.0);
        // Default center (Gurugram) until markers/GPS load
        mapView.getController().setCenter(new GeoPoint(28.4595, 77.0266));
        return mapView;
    }

    public static void populatePropertyMarkers(MapView mapView, List<Property> properties, OnMarkerClickListener listener) {
        if (mapView == null || properties == null) return;
        mapView.getOverlays().clear();

        List<GeoPoint> points = new ArrayList<>();
        for (Property p : properties) {
            if (p.getLatitude() != 0.0 || p.getLongitude() != 0.0) {
                GeoPoint pos = new GeoPoint(p.getLatitude(), p.getLongitude());
                Marker marker = new Marker(mapView);
                marker.setPosition(pos);
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                marker.setTitle(p.getTitle());
                marker.setSnippet(String.format(Locale.US, "₹%,d/mo • %s (Tap again to open)", p.getRent(), p.getType()));
                marker.setOnMarkerClickListener((m, mv) -> {
                    if (m.isInfoWindowShown() && listener != null) {
                        listener.onPropertyMarkerClick(p);
                    } else {
                        m.showInfoWindow();
                    }
                    return true;
                });
                mapView.getOverlays().add(marker);
                points.add(pos);
            }
        }

        if (points.size() == 1) {
            mapView.getController().setZoom(14.5);
            mapView.getController().setCenter(points.get(0));
        } else if (points.size() > 1) {
            BoundingBox box = BoundingBox.fromGeoPoints(points);
            mapView.post(() -> {
                try {
                    mapView.zoomToBoundingBox(box, true, 100);
                } catch (Exception ignored) {}
            });
        }
        mapView.invalidate();
    }

    public interface OnMarkerClickListener {
        void onPropertyMarkerClick(Property property);
    }
}
