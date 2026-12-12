package pt.ubi.pdm.boleiasubi.ui.publish;

import android.database.sqlite.SQLiteException;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputLayout;

import org.maplibre.android.MapLibre;
import org.maplibre.android.annotations.MarkerOptions;
import org.maplibre.android.annotations.PolylineOptions;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.geometry.LatLngBounds;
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
    private String lastValidOriginText = "";
    private String lastValidDestText = "";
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

        // Configurar Autocomplete para Origem
        AddressAutocompleteHelper.setupAutocomplete(requireContext(), binding.routeFields.origin, geoRepository, location -> {
            if (location != null && location.isValidCoordinates()) {
                originLat = location.getLatitude();
                originLon = location.getLongitude();
                lastValidOriginText = binding.routeFields.origin.getText() != null ? binding.routeFields.origin.getText().toString().trim() : "";
                if (hasValidDest()) {
                    fetchAndDrawDrivingRoute();
                }
            }
        });

        // Configurar Autocomplete para Destino
        AddressAutocompleteHelper.setupAutocomplete(requireContext(), binding.routeFields.destination, geoRepository, location -> {
            if (location != null && location.isValidCoordinates()) {
                destLat = location.getLatitude();
                destLon = location.getLongitude();
                lastValidDestText = binding.routeFields.destination.getText() != null ? binding.routeFields.destination.getText().toString().trim() : "";
                if (hasValidOrigin()) {
                    fetchAndDrawDrivingRoute();
                }
            }
        });

        // Invalidador de coordenadas ao alterar manualmente o texto da origem
        binding.routeFields.origin.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (binding.routeFields.origin.isPerformingCompletion()) return;
                String current = s != null ? s.toString().trim() : "";
                if (!current.equalsIgnoreCase(lastValidOriginText)) {
                    originLat = null;
                    originLon = null;
                    binding.mapCard.setVisibility(View.GONE);
                    binding.tvRouteInfo.setVisibility(View.GONE);
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Invalidador de coordenadas ao alterar manualmente o texto do destino
        binding.routeFields.destination.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (binding.routeFields.destination.isPerformingCompletion()) return;
                String current = s != null ? s.toString().trim() : "";
                if (!current.equalsIgnoreCase(lastValidDestText)) {
                    destLat = null;
                    destLon = null;
                    binding.mapCard.setVisibility(View.GONE);
                    binding.tvRouteInfo.setVisibility(View.GONE);
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private boolean hasValidOrigin() {
        return originLat != null && originLon != null && !Double.isNaN(originLat) && !Double.isNaN(originLon);
    }

    private boolean hasValidDest() {
        return destLat != null && destLon != null && !Double.isNaN(destLat) && !Double.isNaN(destLon);
    }

    private void openFullscreenMap() {
        if (hasValidOrigin() && hasValidDest()) {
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

        // Se já existirem coordenadas válidas associadas ao texto atual, utilizar diretamente sem re-geocodificar
        if (hasValidOrigin() && hasValidDest()) {
            fetchAndDrawDrivingRoute();
            return;
        }

        Toast.makeText(requireContext(), "A validar endereços...", Toast.LENGTH_SHORT).show();

        // Resolve a origem se necessário
        if (!hasValidOrigin()) {
            resolveLocation(originStr, "Selecione a Origem Correta", location -> {
                originLat = location.getLatitude();
                originLon = location.getLongitude();
                lastValidOriginText = originStr;
                // Depois de resolver a origem, resolve o destino se necessário
                if (!hasValidDest()) {
                    resolveLocation(destStr, "Selecione o Destino Correto", destLoc -> {
                        destLat = destLoc.getLatitude();
                        destLon = destLoc.getLongitude();
                        lastValidDestText = destStr;
                        fetchAndDrawDrivingRoute();
                    });
                } else {
                    fetchAndDrawDrivingRoute();
                }
            });
        } else if (!hasValidDest()) {
            resolveLocation(destStr, "Selecione o Destino Correto", destLoc -> {
                destLat = destLoc.getLatitude();
                destLon = destLoc.getLongitude();
                lastValidDestText = destStr;
                fetchAndDrawDrivingRoute();
            });
        }
    }

    private interface LocationResolvedCallback {
        void onResolved(LocationSearchResult location);
    }

    private void resolveLocation(String addressQuery, String dialogTitle, LocationResolvedCallback callback) {
        geoRepository.searchAddress(addressQuery, new GeoRepository.GeoCallback<List<LocationSearchResult>>() {
            @Override
            public void onSuccess(List<LocationSearchResult> results) {
                if (results == null || results.isEmpty()) {
                    Toast.makeText(requireContext(), "Nenhum endereço encontrado para '" + addressQuery + "'.", Toast.LENGTH_LONG).show();
                    return;
                }

                // Se houver apenas 1 resultado válido, escolhe esse
                if (results.size() == 1) {
                    LocationSearchResult single = results.get(0);
                    if (single.isValidCoordinates()) {
                        callback.onResolved(single);
                    } else {
                        Toast.makeText(requireContext(), "Coordenadas inválidas para '" + addressQuery + "'.", Toast.LENGTH_SHORT).show();
                    }
                    return;
                }

                // Se houver múltiplos resultados, apresenta diálogo de seleção ao utilizador (nunca escolhe get(0) cegamente)
                String[] titles = new String[results.size()];
                for (int i = 0; i < results.size(); i++) {
                    titles[i] = results.get(i).getDisplayName();
                }

                new AlertDialog.Builder(requireContext())
                        .setTitle(dialogTitle)
                        .setItems(titles, (dialog, which) -> {
                            LocationSearchResult selected = results.get(which);
                            if (selected.isValidCoordinates()) {
                                callback.onResolved(selected);
                            } else {
                                Toast.makeText(requireContext(), "Coordenadas inválidas para o item selecionado.", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void fetchAndDrawDrivingRoute() {
        if (!hasValidOrigin() || !hasValidDest()) return;

        Log.d("BoleiasGeo", "[MAPLIBRE RENDER PREPARE] Origem: (" + originLat + ", " + originLon + ") -> Destino: (" + destLat + ", " + destLon + ")");
        geoRepository.calculateDrivingRoute(originLat, originLon, destLat, destLon, new GeoRepository.GeoCallback<OsrmRouteResponse.Route>() {
            @Override
            public void onSuccess(OsrmRouteResponse.Route route) {
                calculatedRouteGeoJson = route.getGeometryJson();
                double km = route.getDistanceMeters() / 1000.0;
                int mins = (int) (route.getDurationSeconds() / 60.0);

                Log.d("BoleiasGeo", "[MAPLIBRE RENDER EXECUTE] Distância Rota: " + km + " km | Tempo: " + mins + " min");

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
            // O nome do perfil continua disponível quando o armazenamento local não pode ser lido.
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

        if (!hasValidOrigin() || !hasValidDest()) {
            Toast.makeText(requireContext(), "Por favor valide a rota no mapa antes de publicar.", Toast.LENGTH_SHORT).show();
            return;
        }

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
                originLat = null;
                originLon = null;
                destLat = null;
                destLon = null;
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
