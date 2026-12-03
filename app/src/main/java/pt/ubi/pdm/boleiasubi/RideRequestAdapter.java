package pt.ubi.pdm.boleiasubi;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class RideRequestAdapter extends RecyclerView.Adapter<RideRequestAdapter.RideRequestViewHolder> {

    public interface OnRequestActionListener {
        void onAccept(RideRequest request);
        void onDecline(RideRequest request);
    }

    private final List<RideRequest> requests;
    private final OnRequestActionListener listener;

    public RideRequestAdapter(List<RideRequest> requests, OnRequestActionListener listener) {
        this.requests = requests;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RideRequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ride_request, parent, false);
        return new RideRequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RideRequestViewHolder holder, int position) {
        RideRequest request = requests.get(position);
        holder.tvPassengerName.setText(request.getPassengerName());
        holder.tvPassengerInfo.setText(request.getPassengerInfo());
        holder.tvRequestStatus.setText(request.getStatus());

        if ("Aceite".equalsIgnoreCase(request.getStatus())) {
            holder.tvRequestStatus.setBackgroundResource(R.color.status_accepted_bg);
            holder.tvRequestStatus.setTextColor(holder.itemView.getContext().getColor(R.color.status_accepted));
            holder.btnAccept.setEnabled(false);
            holder.btnDecline.setEnabled(true);
        } else if ("Recusado".equalsIgnoreCase(request.getStatus())) {
            holder.tvRequestStatus.setBackgroundResource(R.color.status_rejected_bg);
            holder.tvRequestStatus.setTextColor(holder.itemView.getContext().getColor(R.color.status_rejected));
            holder.btnAccept.setEnabled(true);
            holder.btnDecline.setEnabled(false);
        } else {
            holder.tvRequestStatus.setBackgroundResource(R.color.status_pending_bg);
            holder.tvRequestStatus.setTextColor(holder.itemView.getContext().getColor(R.color.status_pending));
            holder.btnAccept.setEnabled(true);
            holder.btnDecline.setEnabled(true);
        }

        holder.btnAccept.setOnClickListener(v -> {
            if (listener != null) listener.onAccept(request);
        });

        holder.btnDecline.setOnClickListener(v -> {
            if (listener != null) listener.onDecline(request);
        });
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    static class RideRequestViewHolder extends RecyclerView.ViewHolder {
        TextView tvPassengerName, tvPassengerInfo, tvRequestStatus;
        MaterialButton btnAccept, btnDecline;

        public RideRequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPassengerName = itemView.findViewById(R.id.tv_passenger_name);
            tvPassengerInfo = itemView.findViewById(R.id.tv_passenger_info);
            tvRequestStatus = itemView.findViewById(R.id.tv_request_status);
            btnAccept = itemView.findViewById(R.id.btn_accept);
            btnDecline = itemView.findViewById(R.id.btn_decline);
        }
    }
}