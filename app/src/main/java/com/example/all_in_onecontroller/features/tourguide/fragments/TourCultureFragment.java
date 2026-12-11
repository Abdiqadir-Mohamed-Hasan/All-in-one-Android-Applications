package com.example.all_in_onecontroller.features.tourguide.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.all_in_onecontroller.databinding.FragmentTourCultureBinding;
import com.example.all_in_onecontroller.databinding.ItemCulturalTopicBinding;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;
import com.example.all_in_onecontroller.features.tourguide.TravelEssentialsActivity;
import com.example.all_in_onecontroller.features.tourguide.model.TourGuideModels.CulturalTopic;
import com.example.all_in_onecontroller.features.tourguide.repository.TourGuideRepository;

import java.util.List;

/**
 * Culture & History Screen displaying 7 educational Somali heritage topics
 * backed by SQLite with verified real Wikimedia Commons photographs.
 */
public class TourCultureFragment extends Fragment {

    private FragmentTourCultureBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTourCultureBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        List<CulturalTopic> topics = TourGuideRepository.getInstance(requireContext()).getAllCulturalTopics();
        binding.rvTourCulture.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTourCulture.setAdapter(new CultureAdapter(topics));

        binding.btnOpenEssentialsFromCulture.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            startActivity(new Intent(requireContext(), TravelEssentialsActivity.class));
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private static class CultureAdapter extends RecyclerView.Adapter<CultureAdapter.VH> {
        private final List<CulturalTopic> items;

        CultureAdapter(List<CulturalTopic> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(ItemCulturalTopicBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            CulturalTopic t = items.get(position);
            holder.binding.tvCultureSubtitle.setText(t.subtitle);
            holder.binding.tvCultureTitle.setText(t.title);
            holder.binding.tvCultureContent.setText(t.content);
            holder.binding.tvCultureAttribution.setText("Photo: " + t.attribution);
            SomaliaUiUtils.loadRealPhotoOrFallback(holder.binding.ivCulturePhoto, t.imageUrl, null);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            final ItemCulturalTopicBinding binding;
            VH(ItemCulturalTopicBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}
