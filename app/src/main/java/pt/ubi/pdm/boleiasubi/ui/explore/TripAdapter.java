package pt.ubi.pdm.boleiasubi.ui.explore;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.ToIntFunction;

import pt.ubi.pdm.boleiasubi.R;
import pt.ubi.pdm.boleiasubi.data.model.Trip;
import pt.ubi.pdm.boleiasubi.databinding.ItemTripBinding;

public class TripAdapter extends RecyclerView.Adapter<TripAdapter.TripViewHolder> {

    private final List<Trip> trips;
    private final ToIntFunction<Trip> seatsLeft;
    private final Function<Trip, CharSequence> status;
    private final Consumer<Trip> onTrip;
    @Nullable private final Consumer<Trip> onRequests;

    public TripAdapter(List<Trip> trips, ToIntFunction<Trip> seatsLeft,
                       Function<Trip, CharSequence> status, Consumer<Trip> onTrip,
                       @Nullable Consumer<Trip> onRequests) {
        this.trips = trips;
        this.seatsLeft = seatsLeft;
        this.status = status;
        this.onTrip = onTrip;
        this.onRequests = onRequests;
    }

    @NonNull
    @Override
    public TripViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTripBinding binding = ItemTripBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new TripViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TripViewHolder holder, int position) {
        Trip trip = trips.get(position);
        ItemTripBinding binding = holder.binding;
        Context context = binding.getRoot().getContext();
        binding.tvDeparture.setText(trip.getDepartureTime());
        binding.tvRoute.setText(context.getString(R.string.trip_route_format, trip.getOrigin(), trip.getDestination()));
        binding.tvDate.setText(formatDate(context, trip));
        binding.tvDriverName.setText(trip.getDriverName());
        binding.tvPrice.setText(trip.getPrice());
        int seats = seatsLeft.applyAsInt(trip);
        binding.tvSeats.setText(context.getResources().getQuantityString(R.plurals.seats_available, seats, seats));

        CharSequence badge = status.apply(trip);
        binding.tvStatusBadge.setText(badge);
        binding.tvStatusBadge.setVisibility(badge == null ? View.GONE : View.VISIBLE);
        binding.btnViewRequests.setVisibility(onRequests == null ? View.GONE : View.VISIBLE);
        binding.btnViewRequests.setOnClickListener(onRequests == null ? null : v -> onRequests.accept(trip));
        binding.getRoot().setOnClickListener(v -> onTrip.accept(trip));
    }

    static String formatDate(Context context, Trip trip) {
        if (trip.getDate() == null) return "";
        try {
            return LocalDate.parse(trip.getDate()).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
                    .withLocale(context.getResources().getConfiguration().getLocales().get(0)));
        } catch (java.time.format.DateTimeParseException invalid) {
            return trip.getDate();
        }
    }

    @Override
    public int getItemCount() {
        return trips.size();
    }

    static class TripViewHolder extends RecyclerView.ViewHolder {
        final ItemTripBinding binding;

        TripViewHolder(ItemTripBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
