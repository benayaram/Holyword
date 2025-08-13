package com.holywordapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.holywordapp.BibleActivity;
import com.holywordapp.R;

public class BibleStudyToolsFragment extends Fragment {

    private MaterialCardView bibleCard, crossReferencesCard;
    private TextView welcomeText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_bible_study_tools, container, false);
        
        initViews(view);
        setupListeners();
        
        return view;
    }

    private void initViews(View view) {
        welcomeText = view.findViewById(R.id.welcome_text);
        bibleCard = view.findViewById(R.id.bible_card);
        crossReferencesCard = view.findViewById(R.id.cross_references_card);
    }

    private void setupListeners() {
        bibleCard.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), BibleActivity.class);
            startActivity(intent);
        });
        
        crossReferencesCard.setOnClickListener(v -> {
            showSampleText("Cross References", 
                "Cross-References for John 3:16a\n\n" +
                "• John 3:16\n" +
                "  For God so loved the world that he gave his one and only Son, that whoever believes in him shall not perish but have eternal life.\n\n" +
                "• Romans 5:8\n" +
                "  But God demonstrates his own love for us in this: While we were still sinners, Christ died for us.\n\n" +
                "• Ephesians 2:4-5\n" +
                "  But because of his great love for us, God, who is rich in mercy, made us alive with Christ even when we were dead in transgressions—it is by grace you have been saved.\n\n" +
                "• 1 John 4:9-10\n" +
                "  This is how God showed his love among us: He sent his one and only Son into the world that we might live through him. This is love: not that we loved God but that he loved us and sent his Son as an atoning sacrifice for our sins.\n\n" +
                "• John 1:14\n" +
                "  The Word became flesh and made his dwelling among us. We have seen his glory, the glory of the one and only Son, who came from the Father, full of grace and truth.");
        });
    }

    private void showSampleText(String title, String content) {
        // Create a simple dialog to show sample text
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(getContext());
        builder.setTitle(title);
        builder.setMessage(content);
        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());
        builder.setNegativeButton("Launch Feature", (dialog, which) -> {
            Toast.makeText(getContext(), title + " - Feature coming soon!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        builder.show();
    }
}
