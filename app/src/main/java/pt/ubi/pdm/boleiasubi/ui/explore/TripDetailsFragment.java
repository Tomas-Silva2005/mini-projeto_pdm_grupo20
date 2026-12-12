package pt.ubi.pdm.boleiasubi.ui.explore;

import android.database.sqlite.SQLiteException;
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
import pt.ubi.pdm.boleiasubi.data.local.UserDatabaseHelper;
import pt.ubi.pdm.boleiasubi.data.local.UserSessionManager;
import pt.ubi.pdm.boleiasubi.data.model.RideRequest;
import pt.ubi.pdm.boleiasubi.data.model.Trip;
import pt.ubi.pdm.boleiasubi.data.model.UserProfile;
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

        getParentFragmentManager().setFragmentResultListener("rideRequestUpdated",
                getViewLifecycleOwner(), (key, result) -> setupTripDetailsView());

        setupTripDetailsView();
    }

    private void setupTripDetailsView() {
        FragmentTripDetailsBinding current = binding;
        current.btnRequestSeat.setVisibility(View.GONE);

        UserSessionManager.AuthSession session = sessionManager.getAuthSession();
        if (session == null) {
            Toast.makeText(requireContext(), R.string.trips_sign_in_again, Toast.LENGTH_SHORT).show();
            return;
        }
        if (tripId == null) {
            Toast.makeText(requireContext(), R.string.trip_unavailable, Toast.LENGTH_SHORT).show();
            return;
        }

        supabaseRepository.fetchTrips(session.accessToken, new SupabaseRepository.DataCallback<List<Trip>>() {
            @Override
            public void onSuccess(List<Trip> trips) {
                if (binding != current) return;
                for (Trip trip : trips) {
                    if (tripId.equals(trip.getId())) {
                        showTrip(current, trip, session);
                        return;
                    }
                }
                Toast.makeText(requireContext(), R.string.trip_unavailable, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                if (binding == current) Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showTrip(FragmentTripDetailsBinding current, Trip trip,
                          UserSessionManager.AuthSession session) {
        currentRouteTitle = getString(R.string.trip_route_format, trip.getOrigin(), trip.getDestination());
        current.route.setText(currentRouteTitle);
        current.schedule.setText(getString(R.string.trip_schedule_format,
                trip.getDepartureTime() == null ? "" : trip.getDepartureTime(),
                TripAdapter.formatDate(requireContext(), trip)));
        String driverName = trip.getDriverName();
        current.driver.setText(driverName == null ? getString(R.string.trip_driver_fallback) : driverName);
        current.meetingPoint.setText(trip.getMeetingPoint());
        int seats = trip.getAvailableSeats();
        current.seats.setText(getResources().getQuantityString(R.plurals.seats_available, seats, seats));
        current.price.setText(TripAdapter.formatPrice(requireContext(), trip.getPrice()));

        boolean hasCoordinates = trip.getOriginLat() != null && trip.getOriginLon() != null
                && trip.getDestinationLat() != null && trip.getDestinationLon() != null;
        current.mapCard.setVisibility(hasCoordinates ? View.VISIBLE : View.GONE);
        current.btnExpandMap.setVisibility(hasCoordinates ? View.VISIBLE : View.GONE);
        if (hasCoordinates) {
            currentOrigLat = trip.getOriginLat();
            currentOrigLon = trip.getOriginLon();
            currentDestLat = trip.getDestinationLat();
            currentDestLon = trip.getDestinationLon();
            currentGeoJson = trip.getRouteGeoJson();
            loadMapAndRoute();
        }

        configureTripAction(current, trip, session);
    }

    private void configureTripAction(FragmentTripDetailsBinding current, Trip trip,
                                     UserSessionManager.AuthSession session) {
        current.btnRequestSeat.setVisibility(View.VISIBLE);
        if (session.userId.equals(trip.getDriverId())) {
            current.btnRequestSeat.setText(R.string.trip_requests_title);
            current.btnRequestSeat.setIconResource(R.drawable.ic_my_trips);
            current.btnRequestSeat.setEnabled(true);
            current.btnRequestSeat.setOnClickListener(v -> {
                Bundle args = new Bundle();
                args.putString("tripId", trip.getId());
                args.putString("tripRoute", currentRouteTitle);
                NavHostFragment.findNavController(this).navigate(R.id.tripRequestsSheet, args);
            });
            return;
        }

        current.btnRequestSeat.setText(R.string.btn_request_seat);
        current.btnRequestSeat.setIconResource(R.drawable.ic_seat);
        current.btnRequestSeat.setEnabled(false);

        supabaseRepository.fetchRequests(session.accessToken, trip.getId(), session.userId,
                new SupabaseRepository.DataCallback<List<RideRequest>>() {
                    @Override
                    public void onSuccess(List<RideRequest> requests) {
                        if (binding != current) return;
                        if (!requests.isEmpty()) {
                            RideRequest request = requests.get(0);
                            if (request.isAccepted()) {
                                current.btnRequestSeat.setText(R.string.trip_request_accepted);
                                current.btnRequestSeat.setIconResource(R.drawable.ic_check);
                                current.btnRequestSeat.setEnabled(false);
                            } else if (request.isRejected()) {
                                current.btnRequestSeat.setText(R.string.trip_request_rejected);
                                current.btnRequestSeat.setIconResource(R.drawable.ic_close);
                                current.btnRequestSeat.setEnabled(false);
                            } else {
                                current.btnRequestSeat.setText(R.string.trip_request_pending);
                                current.btnRequestSeat.setIconResource(R.drawable.ic_time);
                                current.btnRequestSeat.setEnabled(false);
                            }
                        } else if (trip.getAvailableSeats() <= 0) {
                            current.btnRequestSeat.setText(R.string.trip_full);
                            current.btnRequestSeat.setIconResource(R.drawable.ic_seat);
                            current.btnRequestSeat.setEnabled(false);
                        } else {
                            current.btnRequestSeat.setText(R.string.btn_request_seat);
                            current.btnRequestSeat.setIconResource(R.drawable.ic_seat);
                            current.btnRequestSeat.setEnabled(true);
                            current.btnRequestSeat.setOnClickListener(v -> requestSeat(current, trip, session));
                        }
                    }

                    @Override
                    public void onError(String error) {
                        if (binding != current) return;
                        Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void requestSeat(FragmentTripDetailsBinding current, Trip trip,
                             UserSessionManager.AuthSession session) {
        current.btnRequestSeat.setEnabled(false);
        String passengerName = resolvePassengerName(session);

        supabaseRepository.requestRide(session.accessToken, trip.getId(), session.email, passengerName,
                new SupabaseRepository.DataCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean data) {
                        if (binding != current) return;
                        Toast.makeText(requireContext(), R.string.trip_request_sent, Toast.LENGTH_LONG).show();
                        setupTripDetailsView();
                    }

                    @Override
                    public void onError(String error) {
                        if (binding != current) return;
                        current.btnRequestSeat.setEnabled(true);
                        Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private String resolvePassengerName(UserSessionManager.AuthSession session) {
        try (UserDatabaseHelper database = new UserDatabaseHelper(requireContext())) {
            UserProfile profile = database.getUserProfile(session.email);
            String localName = profile == null ? null : profile.getDisplayName();
            if (localName != null) return localName;
        } catch (SQLiteException unavailable) {
            // The passenger name is still available when local storage cannot be read.
        }
        return session.displayName;
    }

    public static int statusLabel(RideRequest.Status status) {
        if (status == RideRequest.Status.ACCEPTED) return R.string.trip_request_accepted;
        if (status == RideRequest.Status.REJECTED) return R.string.trip_request_rejected;
        return R.string.trip_request_pending;
    }

    private void loadMapAndRoute() {
        if (currentGeoJson != null && !currentGeoJson.isEmpty()) {
            drawRouteOnMap();
        } else {
            fetchDrivingRoute();
        }
    }

    private void fetchDrivingRoute() {
        geoRepository.calculateDrivingRoute(currentOrigLat, currentOrigLon, currentDestLat, currentDestLon, new GeoRepository.GeoCallback<OsrmRouteResponse.Route>() {
            @Override
            public void onSuccess(OsrmRouteResponse.Route route) {
                currentGeoJson = route.getGeometryJson();
                double km = route.getDistanceMeters() / 1000.0;
                int mins = (int) (route.getDurationSeconds() / 60.0);
                currentRouteInfo = String.format(Locale.getDefault(), "Distância real: %.1f km | Tempo estimado: %d min", km, mins);
                drawRouteOnMap();
            }

            @Override
            public void onError(String error) {
                drawRouteOnMap();
            }
        });
    }

    private void drawRouteOnMap() {
        mapView.getMapAsync(map -> {
            map.setStyle("https://tiles.openfreemap.org/styles/liberty", style -> {
                map.clear();
                LatLng origPos = new LatLng(currentOrigLat, currentOrigLon);
                LatLng destPos = new LatLng(currentDestLat, currentDestLon);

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
                        .width(5f));

                LatLngBounds bounds = new LatLngBounds.Builder()
                        .include(origPos)
                        .include(destPos)
                        .build();
                map.easeCamera(CameraUpdateFactory.newLatLngBounds(bounds, 80));
            });
        });
    }

    private void openFullscreenMap() {
        FullscreenMapDialogFragment.newInstance(currentOrigLat, currentOrigLon, currentDestLat, currentDestLon, currentGeoJson, currentRouteTitle, currentRouteInfo)
                .show(getChildFragmentManager(), "fullscreen_map");
    }

    @Override public void onStart() { super.onStart(); if (mapView != null) mapView.onStart(); }
    @Override public void onResume() { super.onResume(); if (mapView != null) mapView.onResume(); }
    @Override public void onPause() { super.onPause(); if (mapView != null) mapView.onPause(); }
    @Override public void onStop() { super.onStop(); if (mapView != null) mapView.onStop(); }
    @Override public void onSaveInstanceState(@NonNull Bundle outState) { super.onSaveInstanceState(outState); if (mapView != null) mapView.onSaveInstanceState(outState); }
    @Override public void onDestroyView() { super.onDestroyView(); if (mapView != null) mapView.onDestroy(); binding = null; }
    @Override public void onLowMemory() { super.onLowMemory(); if (mapView != null) mapView.onLowMemory(); }
}
