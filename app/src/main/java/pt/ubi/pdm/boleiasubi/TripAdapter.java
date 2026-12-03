package pt.ubi.pdm.boleiasubi;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class TripAdapter extends RecyclerView.Adapter<TripAdapter.TripViewHolder> {

    public interface OnTripClickListener {
        void onTripClick(Trip trip);
    }

    public interface OnViewRequestsClickListener {
        void onViewRequestsClick(Trip trip);
    }

    private final List<Trip> trips;
    private final OnTripClickListener listener;
    private final OnViewRequestsClickListener viewRequestsListener;
    private final boolean isDriverMode;

    public TripAdapter(List<Trip> trips, OnTripClickListener listener) {
        this(trips, listener, null, false);
    }

    public TripAdapter(List<Trip> trips, OnTripClickListener listener, OnViewRequestsClickListener viewRequestsListener, boolean isDriverMode) {
        this.trips = trips;
        this.listener = listener;
        this.viewRequestsListener = viewRequestsListener;
        this.isDriverMode = isDriverMode;
    }

    @NonNull
    @Override
    public TripViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_trip, parent, false);
        return new TripViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TripViewHolder holder, int position) {
        Trip trip = trips.get(position);
        holder.tvDriverName.setText(trip.getDriverName());
        holder.tvDeparture.setText(trip.getDepartureTime() + " • " + trip.getOrigin());
        holder.tvDestination.setText(trip.getArrivalTime() + " • " + trip.getDestination());
        holder.tvDate.setText(trip.getDate());
        holder.tvPrice.setText(trip.getPrice());
        holder.tvStatusBadge.setText(trip.getStatus());

        if (isDriverMode) {
            holder.btnViewRequests.setVisibility(View.VISIBLE);
            holder.btnViewRequests.setOnClickListener(v -> {
                if (viewRequestsListener != null) viewRequestsListener.onViewRequestsClick(trip);
            });
        } else {
            holder.btnViewRequests.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onTripClick(trip);
        });
    }

    @Override
    public int getItemCount() {
        return trips.size();
    }

    static class TripViewHolder extends RecyclerView.ViewHolder {
        TextView tvDriverName, tvDeparture, tvDestination, tvDate, tvPrice, tvStatusBadge;
        MaterialButton btnViewRequests;

        public TripViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDriverName = itemView.findViewById(R.id.tv_driver_name);
            tvDeparture = itemView.findViewById(R.id.tv_departure);
            tvDestination = itemView.findViewById(R.id.tv_destination);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvPrice = itemView.findViewById(R.id.tv_price);
            tvStatusBadge = itemView.findViewById(R.id.tv_status_badge);
            btnViewRequests = itemView.findViewById(R.id.btn_view_requests);
        }
    }
}