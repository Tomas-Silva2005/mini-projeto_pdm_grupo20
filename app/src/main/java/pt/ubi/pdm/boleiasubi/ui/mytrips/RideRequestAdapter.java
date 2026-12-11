package pt.ubi.pdm.boleiasubi.ui.mytrips;

import android.content.res.ColorStateList;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;

import pt.ubi.pdm.boleiasubi.R;
import pt.ubi.pdm.boleiasubi.data.model.RideRequest;
import pt.ubi.pdm.boleiasubi.databinding.ItemRequestBinding;

public class RideRequestAdapter extends RecyclerView.Adapter<RideRequestAdapter.RequestViewHolder> {

    private final List<RideRequest> requests;
    private final BooleanSupplier hasSeats;
    private final BiConsumer<RideRequest, RideRequest.Status> onDecision;

    public RideRequestAdapter(List<RideRequest> requests, BooleanSupplier hasSeats,
                              BiConsumer<RideRequest, RideRequest.Status> onDecision) {
        this.requests = requests;
        this.hasSeats = hasSeats;
        this.onDecision = onDecision;
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRequestBinding binding = ItemRequestBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new RequestViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        RideRequest request = requests.get(position);
        ItemRequestBinding binding = holder.binding;
        String passengerName = request.getPassengerName();
        if (TextUtils.isEmpty(passengerName) || passengerName.contains("@")) {
            binding.tvPassengerName.setText(R.string.ride_passenger_fallback);
        } else {
            binding.tvPassengerName.setText(passengerName);
        }
        binding.tvPassengerInfo.setText(request.getPassengerInfo());
        binding.tvPassengerInfo.setVisibility(TextUtils.isEmpty(request.getPassengerInfo()) ? View.GONE : View.VISIBLE);

        RideRequest.Status status = request.getStatus();
        int label;
        int background;
        int foreground;
        switch (status) {
            case ACCEPTED:
                label = R.string.status_accepted;
                background = R.color.status_accepted_bg;
                foreground = R.color.status_accepted;
                break;
            case REJECTED:
                label = R.string.status_rejected;
                background = R.color.status_rejected_bg;
                foreground = R.color.status_rejected;
                break;
            default:
                label = R.string.status_pending;
                background = R.color.status_pending_bg;
                foreground = R.color.status_pending;
        }

        binding.tvRequestStatus.setText(label);
        ViewCompat.setBackgroundTintList(binding.tvRequestStatus,
                ColorStateList.valueOf(binding.getRoot().getContext().getColor(background)));
        binding.tvRequestStatus.setTextColor(binding.getRoot().getContext().getColor(foreground));
        boolean pending = status == RideRequest.Status.PENDING;
        binding.requestActions.setVisibility(pending ? View.VISIBLE : View.GONE);
        binding.btnAccept.setEnabled(pending && hasSeats.getAsBoolean());
        binding.btnAccept.setOnClickListener(v -> decide(request, RideRequest.Status.ACCEPTED));
        binding.btnDecline.setEnabled(pending && hasSeats.getAsBoolean());
        binding.btnDecline.setOnClickListener(v -> decide(request, RideRequest.Status.REJECTED));
    }

    private void decide(RideRequest request, RideRequest.Status status) {
        onDecision.accept(request, status);
        // Accepting a request can also disable acceptance on the other cards.
        notifyItemRangeChanged(0, requests.size());
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {
        final ItemRequestBinding binding;

        RequestViewHolder(ItemRequestBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
