package com.example.all_in_onecontroller.features.tourguide;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.all_in_onecontroller.databinding.ActivityTravelEssentialsBinding;
import com.example.all_in_onecontroller.databinding.ItemTravelTipBinding;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;
import com.example.all_in_onecontroller.features.tourguide.model.TourGuideModels.TravelTip;
import com.example.all_in_onecontroller.features.tourguide.repository.TourGuideRepository;

import java.util.List;

/**
 * Travel Tips Screen displaying factual offline guidance on transportation,
 * local customs, language, weather, clothing, preparation, safety, and emergency info.
 */
public class TravelEssentialsActivity extends AppCompatActivity {

    private ActivityTravelEssentialsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SomaliaUiUtils.enableAdaptiveEdgeToEdge(this);

        binding = ActivityTravelEssentialsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        binding.toolbarEssentials.setNavigationOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            finish();
        });

        List<TravelTip> tips = TourGuideRepository.getInstance(this).getAllTravelTips();
        binding.rvTravelTips.setLayoutManager(new LinearLayoutManager(this));
        binding.rvTravelTips.setAdapter(new TipAdapter(tips));
    }

    private static class TipAdapter extends RecyclerView.Adapter<TipAdapter.VH> {
        private final List<TravelTip> items;

        TipAdapter(List<TravelTip> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(ItemTravelTipBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            TravelTip tip = items.get(position);
            holder.binding.tvTipCategory.setText(tip.category);
            holder.binding.tvTipTitle.setText(tip.title);
            holder.binding.tvTipContent.setText(tip.content);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            final ItemTravelTipBinding binding;
            VH(ItemTravelTipBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}
