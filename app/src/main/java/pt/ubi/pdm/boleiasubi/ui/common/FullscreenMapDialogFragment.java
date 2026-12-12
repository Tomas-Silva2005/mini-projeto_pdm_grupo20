package pt.ubi.pdm.boleiasubi.ui.common;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import org.maplibre.android.MapLibre;
import org.maplibre.android.annotations.MarkerOptions;
import org.maplibre.android.annotations.PolylineOptions;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.geometry.LatLngBounds;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.MapLibreMap;

import java.util.List;
import java.util.Locale;

import pt.ubi.pdm.boleiasubi.data.remote.GeoRepository;
import pt.ubi.pdm.boleiasubi.data.remote.OsrmRouteResponse;
import pt.ubi.pdm.boleiasubi.databinding.DialogFullscreenMapBinding;

public class FullscreenMapDialogFragment extends DialogFragment {

    private DialogFullscreenMapBinding binding;
    private MapView mapView;
    private MapLibreMap mapLibreMapInstance;
    private GeoRepository geoRepository;

    private double origLat, origLon, destLat, destLon;
    private String currentGeoJson;
    private String tripTitle, tripInfo;

    private static final String ARG_ORIG_LAT = "orig_lat";
    private static final String ARG_ORIG_LON = "orig_lon";
    private static final String ARG_DEST_LAT = "dest_lat";
    private static final String ARG_DEST_LON = "dest_lon";
    private static final String ARG_GEOJSON = "geojson";
    private static final String ARG_TITLE = "title";
    private static final String ARG_INFO = "info";

    public static FullscreenMapDialogFragment newInstance(double origLat, double origLon, double destLat, double destLon, String geoJson, String title, String info) {
        FullscreenMapDialogFragment fragment = new FullscreenMapDialogFragment();
        Bundle args = new Bundle();
        args.putDouble(ARG_ORIG_LAT, origLat);
        args.putDouble(ARG_ORIG_LON, origLon);
        args.putDouble(ARG_DEST_LAT, destLat);
        args.putDouble(ARG_DEST_LON, destLon);
        args.putString(ARG_GEOJSON, geoJson);
        args.putString(ARG_TITLE, title);
        args.putString(ARG_INFO, info);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        MapLibre.getInstance(requireContext());
        geoRepository = new GeoRepository();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogFullscreenMapBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mapView = binding.fullscreenMapView;
        mapView.onCreate(savedInstanceState);

        binding.btnCloseMap.setOnClickListener(v -> {
            sendResultBack();
            dismiss();
        });

        Bundle args = getArguments();
        if (args != null) {
            origLat = args.getDouble(ARG_ORIG_LAT);
            origLon = args.getDouble(ARG_ORIG_LON);
            destLat = args.getDouble(ARG_DEST_LAT);
            destLon = args.getDouble(ARG_DEST_LON);
            currentGeoJson = args.getString(ARG_GEOJSON);
            tripTitle = args.getString(ARG_TITLE);
            tripInfo = args.getString(ARG_INFO);
        }

        if (tripTitle != null) binding.tvFullscreenRoute.setText(tripTitle);
        if (tripInfo != null) binding.tvFullscreenInfo.setText(tripInfo);

        mapView.getMapAsync(map -> {
            mapLibreMapInstance = map;
            map.setStyle("https://tiles.openfreemap.org/styles/liberty", style -> {
                drawRouteOnMap(map);

                map.addOnMapClickListener(point -> {
                    new AlertDialog.Builder(requireContext())
                            .setTitle("Definir Localização no Mapa")
                            .setMessage("Pretende definir este ponto exato como nova Partida ou novo Destino?")
                            .setPositiveButton("Definir como Partida", (dialog, which) -> {
                                origLat = point.getLatitude();
                                origLon = point.getLongitude();
                                recalculateAndRedrawRoute(map);
                            })
                            .setNegativeButton("Definir como Destino", (dialog, which) -> {
                                destLat = point.getLatitude();
                                destLon = point.getLongitude();
                                recalculateAndRedrawRoute(map);
                            })
                            .setNeutralButton("Cancelar", null)
                            .show();
                    return true;
                });
            });
        });
    }

    private void drawRouteOnMap(MapLibreMap map) {
        map.clear();
        LatLng origPos = new LatLng(origLat, origLon);
        LatLng destPos = new LatLng(destLat, destLon);

        map.addMarker(new MarkerOptions().position(origPos).title("Partida (Origem)"));
        map.addMarker(new MarkerOptions().position(destPos).title("Destino"));

        List<LatLng> linePoints = GeoJsonParser.parseLineString(currentGeoJson);
        if (linePoints.isEmpty()) {
            linePoints.add(origPos);
            linePoints.add(destPos);
        }

        map.addPolyline(new PolylineOptions()
                .addAll(linePoints)
                .color(Color.parseColor("#0056B3"))
                .width(6f));

        LatLngBounds bounds = new LatLngBounds.Builder()
                .include(origPos)
                .include(destPos)
                .build();
        map.easeCamera(CameraUpdateFactory.newLatLngBounds(bounds, 120));
    }

    private void recalculateAndRedrawRoute(MapLibreMap map) {
        Toast.makeText(requireContext(), "A recalcular percurso pelas estradas...", Toast.LENGTH_SHORT).show();
        geoRepository.calculateDrivingRoute(origLat, origLon, destLat, destLon, new GeoRepository.GeoCallback<OsrmRouteResponse.Route>() {
            @Override
            public void onSuccess(OsrmRouteResponse.Route route) {
                currentGeoJson = route.getGeometryJson();
                double km = route.getDistanceMeters() / 1000.0;
                int mins = (int) (route.getDurationSeconds() / 60.0);

                tripInfo = String.format(Locale.getDefault(), "Distância real: %.1f km | Tempo estimado: %d min", km, mins);
                binding.tvFullscreenInfo.setText(tripInfo);

                geoRepository.reverseGeocode(origLat, origLon, new GeoRepository.GeoCallback<String>() {
                    @Override
                    public void onSuccess(String origName) {
                        geoRepository.reverseGeocode(destLat, destLon, new GeoRepository.GeoCallback<String>() {
                            @Override
                            public void onSuccess(String destName) {
                                tripTitle = origName + " ➔ " + destName;
                                binding.tvFullscreenRoute.setText(tripTitle);
                                drawRouteOnMap(map);
                                Toast.makeText(requireContext(), "Percurso atualizado no mapa!", Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onError(String error) {
                                drawRouteOnMap(map);
                            }
                        });
                    }

                    @Override
                    public void onError(String error) {
                        drawRouteOnMap(map);
                    }
                });
            }

            @Override
            public void onError(String error) {
                Toast.makeText(requireContext(), "Erro ao recalcular rota: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendResultBack() {
        Bundle result = new Bundle();
        result.putDouble(ARG_ORIG_LAT, origLat);
        result.putDouble(ARG_ORIG_LON, origLon);
        result.putDouble(ARG_DEST_LAT, destLat);
        result.putDouble(ARG_DEST_LON, destLon);
        result.putString(ARG_GEOJSON, currentGeoJson);
        result.putString(ARG_TITLE, tripTitle);
        result.putString(ARG_INFO, tripInfo);
        getParentFragmentManager().setFragmentResult("fullscreen_map_result", result);
    }

    @Override public void onStart() { super.onStart(); if (mapView != null) mapView.onStart(); }
    @Override public void onResume() { super.onResume(); if (mapView != null) mapView.onResume(); }
    @Override public void onPause() { super.onPause(); if (mapView != null) mapView.onPause(); }
    @Override public void onStop() { super.onStop(); if (mapView != null) mapView.onStop(); }
    @Override public void onSaveInstanceState(@NonNull Bundle outState) { super.onSaveInstanceState(outState); if (mapView != null) mapView.onSaveInstanceState(outState); }
    @Override public void onDestroyView() { super.onDestroyView(); if (mapView != null) mapView.onDestroy(); binding = null; }
    @Override public void onLowMemory() { super.onLowMemory(); if (mapView != null) mapView.onLowMemory(); }
}
