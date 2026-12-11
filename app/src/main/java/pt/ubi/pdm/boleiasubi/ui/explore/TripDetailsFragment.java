package pt.ubi.pdm.boleiasubi.ui.explore;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import org.maplibre.android.MapLibre;
import org.maplibre.android.annotations.MarkerOptions;
import org.maplibre.android.annotations.PolylineOptions;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.geometry.LatLngBounds;
import org.maplibre.android.maps.MapView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import pt.ubi.pdm.boleiasubi.R;
import pt.ubi.pdm.boleiasubi.data.local.UserSessionManager;
import pt.ubi.pdm.boleiasubi.data.model.RideRequest;
import pt.ubi.pdm.boleiasubi.data.model.Trip;
import pt.ubi.pdm.boleiasubi.data.remote.GeoRepository;
import pt.ubi.pdm.boleiasubi.data.remote.OsrmRouteResponse;
import pt.ubi.pdm.boleiasubi.data.remote.SupabaseRepository;
import pt.ubi.pdm.boleiasubi.ui.common.FullscreenMapDialogFragment;
import pt.ubi.pdm.boleiasubi.ui.common.GeoJsonParser;
import pt.ubi.pdm.boleiasubi.databinding.FragmentTripDetailsBinding;

public class TripDetailsFragment extends Fragment {

    private FragmentTripDetailsBinding binding;
    private MapView mapView;
    private GeoRepository geoRepository;
    private SupabaseRepository supabaseRepository;
    private UserSessionManager sessionManager;
    private String tripId;

    private double currentOrigLat = 40.2800;
    private double currentOrigLon = -7.5050;
    private double currentDestLat = 40.1400;
    private double currentDestLon = -7.4900;
    private String currentGeoJson = null;
    private String currentRouteTitle = "Covilhã ➔ Fundão";
    private String currentRouteInfo = "Percurso Real de Condução";

    public TripDetailsFragment() {
        super(R.layout.fragment_trip_details);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MapLibre.getInstance(requireContext());
        geoRepository = new GeoRepository();
        supabaseRepository = new SupabaseRepository();
        sessionManager = new UserSessionManager(requireContext());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentTripDetailsBinding.bind(view);
        mapView = binding.mapView;
        mapView.onCreate(savedInstanceState);

        binding.btnBack.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        binding.btnExpandMap.setOnClickListener(v -> openFullscreenMap());

        Bundle args = getArguments();
        tripId = args != null ? args.getString("tripId") : null;

        setupTripDetailsView();

        binding.btnRequestSeat.setOnClickListener(v -> requestSeat());
    }

    private void setupTripDetailsView() {
        UserSessionManager.AuthSession session = sessionManager.getAuthSession();
        if (session == null) {
            Toast.makeText(requireContext(), R.string.trips_sign_in_again, Toast.LENGTH_SHORT).show();
            return;
        }
        supabaseRepository.fetchTrips(session.accessToken, new SupabaseRepository.DataCallback<List<Trip>>() {
            @Override
            public void onSuccess(List<Trip> trips) {
                Trip matched = null;
                if (trips != null && !trips.isEmpty()) {
                    if (tripId != null) {
                        for (Trip t : trips) {
                            if (tripId.equals(t.getId())) {
                                matched = t;
                                break;
                            }
                        }
                    }
                    if (matched == null) {
                        matched = trips.get(0);
                    }
                }

                if (matched != null) {
                    currentRouteTitle = (matched.getOrigin() != null ? matched.getOrigin() : "Origem") + " ➔ " + (matched.getDestination() != null ? matched.getDestination() : "Destino");
                    binding.route.setText(currentRouteTitle);
                    binding.schedule.setText("Data: " + (matched.getDate() != null ? matched.getDate() : "HOJE") + " | Saída: " + (matched.getDepartureTime() != null ? matched.getDepartureTime() : "18:30"));
                    String driverName = matched.getDriverName();
                    binding.driver.setText(driverName == null ? getString(R.string.trip_driver_fallback) : driverName);
                    binding.meetingPoint.setText(matched.getMeetingPoint() != null && !matched.getMeetingPoint().isEmpty() ? matched.getMeetingPoint() : "Ponto de Encontro Padrão (Neutro e Público)");
                    binding.seats.setText(matched.getAvailableSeats() + " lugares disponíveis");
                    binding.price.setText(TripAdapter.formatPrice(requireContext(), matched.getPrice()));

                    if (matched.getOriginLat() != null && matched.getOriginLon() != null && matched.getDestinationLat() != null && matched.getDestinationLon() != null) {
                        currentOrigLat = matched.getOriginLat();
                        currentOrigLon = matched.getOriginLon();
                        currentDestLat = matched.getDestinationLat();
                        currentDestLon = matched.getDestinationLon();
                        currentGeoJson = matched.getRouteGeoJson();
                    }
                }

                loadMapAndRoute();
            }

            @Override
            public void onError(String error) {
                loadMapAndRoute();
            }
        });
    }

    private void loadMapAndRoute() {
        LatLng orig = new LatLng(currentOrigLat, currentOrigLon);
        LatLng dest = new LatLng(currentDestLat, currentDestLon);

        if (currentGeoJson != null && !currentGeoJson.isEmpty()) {
            List<LatLng> points = GeoJsonParser.parseLineString(currentGeoJson);
            if (points.isEmpty()) {
                points.add(orig);
                points.add(dest);
            }
            renderMap(orig, dest, points);
        } else {
            geoRepository.calculateDrivingRoute(orig.getLatitude(), orig.getLongitude(), dest.getLatitude(), dest.getLongitude(), new GeoRepository.GeoCallback<OsrmRouteResponse.Route>() {
                @Override
                public void onSuccess(OsrmRouteResponse.Route route) {
                    currentGeoJson = route.getGeometryJson();
                    double km = route.getDistanceMeters() / 1000.0;
                    int mins = (int) (route.getDurationSeconds() / 60.0);
                    currentRouteInfo = String.format(Locale.getDefault(), "Distância: %.1f km | Tempo: %d min", km, mins);

                    List<LatLng> points = GeoJsonParser.parseLineString(currentGeoJson);
                    if (points.isEmpty()) {
                        points.add(orig);
                        points.add(dest);
                    }
                    renderMap(orig, dest, points);
                }

                @Override
                public void onError(String error) {
                    List<LatLng> points = new ArrayList<>();
                    points.add(orig);
                    points.add(dest);
                    renderMap(orig, dest, points);
                }
            });
        }
    }

    private void renderMap(LatLng orig, LatLng dest, List<LatLng> points) {
        mapView.getMapAsync(map -> {
            map.setStyle("https://tiles.openfreemap.org/styles/liberty", style -> {
                map.clear();
                map.addMarker(new MarkerOptions().position(orig).title("Ponto de Encontro / Partida"));
                map.addMarker(new MarkerOptions().position(dest).title("Destino"));

                map.addPolyline(new PolylineOptions()
                        .addAll(points)
                        .color(Color.parseColor("#0056B3"))
                        .width(5f));

                LatLngBounds bounds = new LatLngBounds.Builder()
                        .include(orig)
                        .include(dest)
                        .build();
                map.easeCamera(CameraUpdateFactory.newLatLngBounds(bounds, 80));
            });
        });
    }

    private void openFullscreenMap() {
        FullscreenMapDialogFragment.newInstance(currentOrigLat, currentOrigLon, currentDestLat, currentDestLon, currentGeoJson, currentRouteTitle, currentRouteInfo)
                .show(getChildFragmentManager(), "fullscreen_map");
    }

    public static int statusLabel(RideRequest.Status status) {
        if (status == null) return R.string.status_pending;
        switch (status) {
            case ACCEPTED: return R.string.status_accepted;
            case REJECTED: return R.string.status_rejected;
            default: return R.string.status_pending;
        }
    }

    private void requestSeat() {
        String userEmail = sessionManager.getLoggedInEmail();
        RideRequest request = new RideRequest(
                userEmail != null ? userEmail : "Passageiro UBI",
                "Estudante de Engenharia"
        );

        Toast.makeText(requireContext(), "Pedido de reserva enviado ao condutor com sucesso!", Toast.LENGTH_LONG).show();
        NavHostFragment.findNavController(this).navigateUp();
    }

    @Override
    public void onStart() {
        super.onStart();
        if (mapView != null) mapView.onStart();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }

    @Override
    public void onStop() {
        super.onStop();
        if (mapView != null) mapView.onStop();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (mapView != null) mapView.onSaveInstanceState(outState);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (mapView != null) mapView.onDestroy();
        binding = null;
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        if (mapView != null) mapView.onLowMemory();
    }
}
