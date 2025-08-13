package com.holywordapp.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.holywordapp.R;

import java.util.ArrayList;
import java.util.List;

public class PersonalDevotionalFragment extends Fragment {

    private RecyclerView devotionalRecyclerView;
    private TextView welcomeText;
    private MaterialCardView prayerJournalCard, dailyVerseCard, spiritualGrowthCard;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_personal_devotional, container, false);
        
        initViews(view);
        setupListeners();
        loadDailyDevotional();
        
        return view;
    }

    private void initViews(View view) {
        welcomeText = view.findViewById(R.id.welcome_text);
        devotionalRecyclerView = view.findViewById(R.id.devotional_recycler_view);
        prayerJournalCard = view.findViewById(R.id.prayer_journal_card);
        dailyVerseCard = view.findViewById(R.id.daily_verse_card);
        spiritualGrowthCard = view.findViewById(R.id.spiritual_growth_card);
        
        devotionalRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    }

    private void setupListeners() {
        prayerJournalCard.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Prayer Journal - Coming Soon!", Toast.LENGTH_SHORT).show();
        });
        
        dailyVerseCard.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Daily Verse - Coming Soon!", Toast.LENGTH_SHORT).show();
        });
        
        spiritualGrowthCard.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Spiritual Growth Tracker - Coming Soon!", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadDailyDevotional() {
        // Sample devotional data
        List<DevotionalItem> devotionalItems = new ArrayList<>();
        devotionalItems.add(new DevotionalItem("Morning Prayer", "Start your day with gratitude and prayer", "5 min"));
        devotionalItems.add(new DevotionalItem("Scripture Reading", "Read and meditate on today's scripture", "10 min"));
        devotionalItems.add(new DevotionalItem("Reflection", "Reflect on how God is working in your life", "8 min"));
        devotionalItems.add(new DevotionalItem("Evening Prayer", "End your day with thanksgiving", "5 min"));
        
        DevotionalAdapter adapter = new DevotionalAdapter(devotionalItems);
        devotionalRecyclerView.setAdapter(adapter);
    }

    // Devotional Item class
    public static class DevotionalItem {
        private String title;
        private String description;
        private String duration;

        public DevotionalItem(String title, String description, String duration) {
            this.title = title;
            this.description = description;
            this.duration = duration;
        }

        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public String getDuration() { return duration; }
    }

    // RecyclerView Adapter
    private class DevotionalAdapter extends RecyclerView.Adapter<DevotionalAdapter.ViewHolder> {
        private List<DevotionalItem> items;

        public DevotionalAdapter(List<DevotionalItem> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_devotional, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            DevotionalItem item = items.get(position);
            holder.titleText.setText(item.getTitle());
            holder.descriptionText.setText(item.getDescription());
            holder.durationText.setText(item.getDuration());
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView titleText, descriptionText, durationText;

            ViewHolder(View itemView) {
                super(itemView);
                titleText = itemView.findViewById(R.id.devotional_title);
                descriptionText = itemView.findViewById(R.id.devotional_description);
                durationText = itemView.findViewById(R.id.devotional_duration);
            }
        }
    }
}
