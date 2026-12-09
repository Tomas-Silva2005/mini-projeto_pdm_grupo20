package pt.ubi.pdm.boleiasubi.ui.mytrips;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import pt.ubi.pdm.boleiasubi.R;
import pt.ubi.pdm.boleiasubi.databinding.SheetTripRequestsBinding;

public class TripRequestsSheet extends BottomSheetDialogFragment {

    public TripRequestsSheet() {
        super(R.layout.sheet_trip_requests);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        SheetTripRequestsBinding binding = SheetTripRequestsBinding.bind(view);
        binding.btnClose.setOnClickListener(v -> dismiss());
    }
}
