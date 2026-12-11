package pt.ubi.pdm.boleiasubi.ui.publish;

import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputLayout;

import org.maplibre.android.MapLibre;
import org.maplibre.android.annotations.MarkerOptions;
import org.maplibre.android.annotations.PolylineOptions;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.geometry.LatLngBounds;
import android.graphics.Color;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.MapLibreMap;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

import pt.ubi.pdm.boleiasubi.R;
import pt.ubi.pdm.boleiasubi.data.local.UserDatabaseHelper;
import pt.ubi.pdm.boleiasubi.data.local.UserSessionManager;
import pt.ubi.pdm.boleiasubi.data.model.UserProfile;
import pt.ubi.pdm.boleiasubi.data.model.Trip;
import pt.ubi.pdm.boleiasubi.data.remote.GeoRepository;
import pt.ubi.pdm.boleiasubi.data.remote.LocationSearchResult;
import pt.ubi.pdm.boleiasubi.data.remote.OsrmRouteResponse;
import pt.ubi.pdm.boleiasubi.data.remote.SupabaseRepository;
import pt.ubi.pdm.boleiasubi.ui.common.AddressAutocompleteHelper;
import pt.ubi.pdm.boleiasubi.ui.common.FullscreenMapDialogFragment;
import pt.ubi.pdm.boleiasubi.ui.common.GeoJsonParser;
import pt.ubi.pdm.boleiasubi.databinding.FragmentPublishBinding;

public class PublishFragment extends Fragment {

    private FragmentPublishBinding binding;
    private MapView mapView;
    private MapLibreMap mapLibreMap;
    private GeoRepository geoRepository;
    private SupabaseRepository supabaseRepository;
    private UserSessionManager sessionManager;

    private Double originLat, originLon, destLat, destLon;
    private String calculatedRouteGeoJson;

    public PublishFragment() {
        super(R.layout.fragment_publish);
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
        binding = FragmentPublishBinding.bind(view);
        mapView = binding.mapView;
        mapView.onCreate(savedInstanceState);

        binding.btnCalculateRoute.setOnClickListener(v -> calculateAndShowRoute());
        binding.btnPublishTrip.setOnClickListener(v -> publishTrip());
        binding.btnExpandMap.setOnClickListener(v -> openFullscreenMap());

        getChildFragmentManager().setFragmentResultListener("fullscreen_map_result", this, (requestKey, bundle) -> {
            originLat = bundle.getDouble("orig_lat");
            originLon = bundle.getDouble("orig_lon");
            destLat = bundle.getDouble("dest_lat");
            destLon = bundle.getDouble("dest_lon");
            calculatedRouteGeoJson = bundle.getString("geojson");
            String info = bundle.getString("info");

            if (info != null) {
                binding.tvRouteInfo.setVisibility(View.VISIBLE);
                binding.tvRouteInfo.setText(info);
            }
            binding.mapCard.setVisibility(View.VISIBLE);
            fetchAndDrawDrivingRoute();
        });

        AddressAutocompleteHelper.setupAutocomplete(requireContext(), binding.routeFields.origin, geoRepository, location -> {
            originLat = location.getLatitude();
            originLon = location.getLongitude();
            if (destLat != null && destLon != null) {
                fetchAndDrawDrivingRoute();
            }
        });

        AddressAutocompleteHelper.setupAutocomplete(requireContext(), binding.routeFields.destination, geoRepository, location -> {
            destLat = location.getLatitude();
            destLon = location.getLongitude();
            if (originLat != null && originLon != null) {
                fetchAndDrawDrivingRoute();
            }
        });
    }

    private void openFullscreenMap() {
        if (originLat != null && originLon != null && destLat != null && destLon != null) {
            String title = (binding.routeFields.origin.getText() != null ? binding.routeFields.origin.getText().toString() : "") + " ➔ " + (binding.routeFields.destination.getText() != null ? binding.routeFields.destination.getText().toString() : "");
            String info = binding.tvRouteInfo.getText() != null ? binding.tvRouteInfo.getText().toString() : "";
            FullscreenMapDialogFragment.newInstance(originLat, originLon, destLat, destLon, calculatedRouteGeoJson, title, info)
                    .show(getChildFragmentManager(), "fullscreen_map");
        }
    }

    private void calculateAndShowRoute() {
        String originStr = binding.routeFields.origin.getText() != null ? binding.routeFields.origin.getText().toString().trim() : "";
        String destStr = binding.routeFields.destination.getText() != null ? binding.routeFields.destination.getText().toString().trim() : "";

        if (originStr.isEmpty() || destStr.isEmpty()) {
            Toast.makeText(requireContext(), "Preencha a origem e o destino.", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(requireContext(), "A pesquisar moradas e a calcular percurso...", Toast.LENGTH_SHORT).show();

        geoRepository.searchAddress(originStr, new GeoRepository.GeoCallback<List<LocationSearchResult>>() {
            @Override
            public void onSuccess(List<LocationSearchResult> originResults) {
                if (originResults.isEmpty()) {
                    Toast.makeText(requireContext(), "Origem não encontrada.", Toast.LENGTH_SHORT).show();
                    return;
                }
                LocationSearchResult orig = originResults.get(0);
                originLat = orig.getLatitude();
                originLon = orig.getLongitude();

                geoRepository.searchAddress(destStr, new GeoRepository.GeoCallback<List<LocationSearchResult>>() {
                    @Override
                    public void onSuccess(List<LocationSearchResult> destResults) {
                        if (destResults.isEmpty()) {
                            Toast.makeText(requireContext(), "Destino não encontrado.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        LocationSearchResult dest = destResults.get(0);
                        destLat = dest.getLatitude();
                        destLon = dest.getLongitude();

                        fetchAndDrawDrivingRoute();
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchAndDrawDrivingRoute() {
        geoRepository.calculateDrivingRoute(originLat, originLon, destLat, destLon, new GeoRepository.GeoCallback<OsrmRouteResponse.Route>() {
            @Override
            public void onSuccess(OsrmRouteResponse.Route route) {
                calculatedRouteGeoJson = route.getGeometryJson();
                double km = route.getDistanceMeters() / 1000.0;
                int mins = (int) (route.getDurationSeconds() / 60.0);

                binding.tvRouteInfo.setVisibility(View.VISIBLE);
                binding.tvRouteInfo.setText(String.format(Locale.getDefault(), "Distância real: %.1f km | Tempo estimado: %d min", km, mins));

                binding.mapCard.setVisibility(View.VISIBLE);
                mapView.getMapAsync(map -> {
                    mapLibreMap = map;
                    map.setStyle("https://tiles.openfreemap.org/styles/liberty", style -> {
                        map.clear();
                        LatLng origPos = new LatLng(originLat, originLon);
                        LatLng destPos = new LatLng(destLat, destLon);

                        map.addMarker(new MarkerOptions().position(origPos).title("Origem"));
                        map.addMarker(new MarkerOptions().position(destPos).title("Destino"));

                        List<LatLng> linePoints = GeoJsonParser.parseLineString(calculatedRouteGeoJson);
                        if (linePoints.isEmpty()) {
                            linePoints.add(origPos);
                            linePoints.add(destPos);
                        }

                        map.addPolyline(new PolylineOptions()
                                .addAll(linePoints)
                                .color(Color.parseColor("#0056B3"))
                                .width(5f));

                        LatLngBounds bounds = new LatLngBounds.Builder()
                                .include(origPos)
                                .include(destPos)
                                .build();
                        map.easeCamera(CameraUpdateFactory.newLatLngBounds(bounds, 100));
                    });
                });
            }

            @Override
            public void onError(String error) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String resolveDriverName(UserSessionManager.AuthSession session) {
        try (UserDatabaseHelper database = new UserDatabaseHelper(requireContext())) {
            UserProfile profile = database.getUserProfile(session.email);
            String localName = profile == null ? null : profile.getDisplayName();
            if (localName != null) return localName;
        } catch (SQLiteException unavailable) {
            // The account name is still available when local storage cannot be read.
        }
        return session.displayName;
    }

    private void publishTrip() {
        binding.publishMessage.setVisibility(View.GONE);
        String originStr = binding.routeFields.origin.getText() != null ? binding.routeFields.origin.getText().toString().trim() : "";
        String destStr = binding.routeFields.destination.getText() != null ? binding.routeFields.destination.getText().toString().trim() : "";
        String meetingStr = binding.meeting.getText() != null ? binding.meeting.getText().toString().trim() : "";
        String dateStr = binding.date.getText() != null ? binding.date.getText().toString().trim() : "";
        String timeStr = binding.time.getText() != null ? binding.time.getText().toString().trim() : "";
        String seatsStr = binding.seats.getText() != null ? binding.seats.getText().toString().trim() : "";
        String priceStr = binding.price.getText() != null ? binding.price.getText().toString().trim() : "";

        boolean valid = requireField(binding.routeFields.originLayout, originStr);
        valid &= requireField(binding.routeFields.destinationLayout, destStr);
        valid &= requireField(binding.dateLayout, dateStr);
        valid &= requireField(binding.timeLayout, timeStr);
        valid &= requireField(binding.seatsLayout, seatsStr);
        binding.priceLayout.setError(null);
        if (!valid) return;

        try {
            LocalDate.parse(dateStr);
        } catch (DateTimeParseException invalid) {
            binding.dateLayout.setError(getString(R.string.date_invalid));
            return;
        }

        try {
            LocalTime.parse(timeStr);
            if (timeStr.length() != 5) {
                binding.timeLayout.setError(getString(R.string.trip_time_invalid));
                return;
            }
        } catch (DateTimeParseException invalid) {
            binding.timeLayout.setError(getString(R.string.trip_time_invalid));
            return;
        }

        int seats;
        try {
            seats = Integer.parseInt(seatsStr);
        } catch (NumberFormatException invalid) {
            seats = 0;
        }
        if (seats <= 0) {
            binding.seatsLayout.setError(getString(R.string.trip_seats_invalid));
            return;
        }

        String price = priceStr.replace(',', '.');
        if (price.isEmpty()) {
            price = "0";
        } else if (!price.matches("[0-9]+(\\.[0-9]{1,2})?")) {
            binding.priceLayout.setError(getString(R.string.trip_price_invalid));
            return;
        }

        UserSessionManager.AuthSession session = sessionManager.getAuthSession();
        if (session == null) {
            Toast.makeText(requireContext(), R.string.trips_sign_in_again, Toast.LENGTH_SHORT).show();
            return;
        }

        Trip trip = new Trip(
                null,
                resolveDriverName(session),
                "Engenharia Informática",
                "5.0",
                originStr,
                destStr,
                timeStr,
                null,
                dateStr,
                seats,
                price,
                "Disponível",
                meetingStr,
                originLat,
                originLon,
                destLat,
                destLon,
                calculatedRouteGeoJson
        );

        FragmentPublishBinding current = binding;
        binding.btnPublishTrip.setEnabled(false);
        supabaseRepository.publishTrip(session.accessToken, session.userId, session.email, trip, new SupabaseRepository.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                if (binding != current) return;
                binding.btnPublishTrip.setEnabled(true);
                Toast.makeText(requireContext(), "Boleia publicada com sucesso!", Toast.LENGTH_LONG).show();
                binding.routeFields.origin.setText("");
                binding.routeFields.destination.setText("");
                binding.meeting.setText("");
                binding.date.setText("");
                binding.time.setText("");
                binding.seats.setText("");
                binding.price.setText("");
                binding.mapCard.setVisibility(View.GONE);
                binding.tvRouteInfo.setVisibility(View.GONE);
            }

            @Override
            public void onError(String error) {
                if (binding != current) return;
                binding.btnPublishTrip.setEnabled(true);
                binding.publishMessage.setText(error);
                binding.publishMessage.setVisibility(View.VISIBLE);
            }
        });
    }

    private boolean requireField(TextInputLayout field, String value) {
        boolean present = !value.isEmpty();
        field.setError(present ? null : getString(R.string.required_field));
        return present;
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
