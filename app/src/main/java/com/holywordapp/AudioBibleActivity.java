package com.holywordapp;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
// import android.util.Log; // Optional: for debugging
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

// Implement the click listener interface from the adapter
public class AudioBibleActivity extends AppCompatActivity implements ChapterAdapter.OnChapterClickListener {

    // --- Views ---
    Button selectVersionButton, selectBookButton;
    ImageButton playPauseButton, previousButton, nextButton;
    SeekBar seekBar;
    TextView currentTimeTextView, totalTimeTextView, currentChapterTitleTextView;
    RecyclerView chaptersRecyclerView;

    // --- Media Player & Handler ---
    MediaPlayer mediaPlayer;
    Handler handler = new Handler();
    boolean isPrepared = false;

    // --- Data ---
    String[] versions = {"English (KJV)", "తెలుగు"};
    String[] versionCodes = {"1", "29"};
    String[] booksEnglish = {
            "Genesis", "Exodus", "Leviticus", "Numbers", "Deuteronomy", "Joshua", "Judges",
            "Ruth", "1 Samuel", "2 Samuel", "1 Kings", "2 Kings", "1 Chronicles", "2 Chronicles",
            "Ezra", "Nehemiah", "Esther", "Job", "Psalms", "Proverbs", "Ecclesiastes",
            "Song of Solomon", "Isaiah", "Jeremiah", "Lamentations", "Ezekiel", "Daniel",
            "Hosea", "Joel", "Amos", "Obadiah", "Jonah", "Micah", "Nahum", "Habakkuk",
            "Zephaniah", "Haggai", "Zechariah", "Malachi", "Matthew", "Mark", "Luke",
            "John", "Acts", "Romans", "1 Corinthians", "2 Corinthians", "Galatians",
            "Ephesians", "Philippians", "Colossians", "1 Thessalonians", "2 Thessalonians",
            "1 Timothy", "2 Timothy", "Titus", "Philemon", "Hebrews", "James", "1 Peter",
            "2 Peter", "1 John", "2 John", "3 John", "Jude", "Revelation"
    };
    String[] booksTelugu = {
            "ఆదికాండము", "నిర్గమకాండము", "లేవీయకాండము", "సంఖ్యాకాండము", "ద్వితీయోపదేశకాండము", "యెహోషువ", "న్యాయాధిపతులు",
            "రూతు", "సమూయేలు మొదటి గ్రంథము", "సమూయేలు రెండవ గ్రంథము", "రాజులు మొదటి గ్రంథము", "రాజులు రెండవ గ్రంథము",
            "దినవృత్తాంతములు మొదటి గ్రంథము", "దినవృత్తాంతములు రెండవ గ్రంథము", "ఎజ్రా", "నెహెమ్యా", "ఎస్తేరు", "యోబు",
            "కీర్తనల గ్రంథము", "సామెతలు", "ప్రసంగి", "పరమగీతము", "యెషయా గ్రంథము", "యిర్మీయా", "విలాపవాక్యములు",
            "యెహెజ్కేలు", "దానియేలు", "హొషేయ", "యోవేలు", "ఆమోసు", "ఒబద్యా", "యోనా", "మీకా", "నహూము", "హబక్కూకు",
            "జెఫన్యా", "హగ్గయి", "జెకర్యా", "మలాకీ", "మత్తయి సువార్త", "మార్కు సువార్త", "లూకా సువార్త", "యోహాను సువార్త",
            "అపొస్తలుల కార్యములు", "రోమీయులకు", "1 కొరింథీయులకు", "2 కొరింథీయులకు", "గలతీయులకు", "ఎఫెసీయులకు", "ఫిలిప్పీయులకు",
            "కొలొస్సయులకు", "1 థెస్సలొనీకయులకు", "2 థెస్సలొనీకయులకు", "1 తిమోతికి", "2 తిమోతికి", "తీతుకు", "ఫిలేమోనుకు",
            "హెబ్రీయులకు", "యాకోబు", "1 పేతురు", "2 పేతురు", "1 యోహాను", "2 యోహాను", "3 యోహాను", "యూదా", "ప్రకటన గ్రంథము"
    };
    // Fixed chapters array - Revelation (last book) now correctly shows 22 chapters instead of 1
    int[] chaptersPerBook = {
            50, 40, 27, 36, 34, 24, 21, 4, 31, 24, 22, 25, 29, 36, 10, 13, 10, 42, 150, 31, 12, 8,
            66, 52, 5, 48, 12, 14, 3, 9, 1, 4, 7, 3, 3, 3, 2, 14, 4, 28, 16, 24, 21, 28, 16, 16, 13,
            6, 6, 4, 4, 5, 3, 6, 4, 3, 1, 13, 5, 5, 3, 5, 1, 1, 1, 22
    };

    // --- State Variables ---
    int selectedVersionIndex = 1;  // Default to Telugu
    int selectedBookIndex = 0;     // Default to Genesis
    int currentChapterNumber = 1;  // Track the current chapter (1-based)
    String currentBookName = "";   // Store the name of the selected book

    // --- Adapter ---
    ChapterAdapter chapterAdapter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_audio_bible);

        // --- Initialize Views ---
        selectVersionButton = findViewById(R.id.selectVersionButton);
        selectBookButton = findViewById(R.id.selectBookButton);
        currentChapterTitleTextView = findViewById(R.id.currentChapterTitleTextView);
        previousButton = findViewById(R.id.previousButton);
        nextButton = findViewById(R.id.nextButton);
        chaptersRecyclerView = findViewById(R.id.chaptersRecyclerView);
        playPauseButton = findViewById(R.id.playPauseButton);
        seekBar = findViewById(R.id.seekBar);
        currentTimeTextView = findViewById(R.id.currentTimeTextView);
        totalTimeTextView = findViewById(R.id.totalTimeTextView);

        // --- Setup ---
        setupRecyclerView();
        updateSelectionButtonsText();
        populateChapterList();
        updateCurrentChapterTitle();
        setupButtonClickListeners();
        setupSeekBarListener();

        // --- Initial Player State ---
        setPlayerControlsEnabled(false);
        // Optionally load the first chapter immediately when activity starts
        // loadAudio(currentChapterNumber, false);
    }

    private void setupRecyclerView() {
        chapterAdapter = new ChapterAdapter(this, this);
        chaptersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        chaptersRecyclerView.setAdapter(chapterAdapter);
    }

    private void setupButtonClickListeners() {
        selectVersionButton.setOnClickListener(v -> showVersionSelectionDialog());
        selectBookButton.setOnClickListener(v -> showBookSelectionDialog());
        playPauseButton.setOnClickListener(v -> togglePlayPause());
        previousButton.setOnClickListener(v -> playPreviousChapter()); // Using updated method
        nextButton.setOnClickListener(v -> playNextChapter());       // Using updated method
    }

    private void showVersionSelectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Version");
        builder.setItems(versions, (dialog, which) -> {
            if (selectedVersionIndex != which) {
                selectedVersionIndex = which;
                selectedBookIndex = 0; // Reset book
                currentChapterNumber = 1; // Reset chapter
                updateSelectionButtonsText(); // Update button texts
                populateChapterList();       // Update chapter list view
                updateCurrentChapterTitle(); // Update title display
                resetMediaPlayer();         // Stop playback
                // Optional: loadAudio(currentChapterNumber, false);
            }
        });
        builder.show();
    }

    private void showBookSelectionDialog() {
        String[] currentBookList = (selectedVersionIndex == 0) ? booksEnglish : booksTelugu;
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Book");
        builder.setItems(currentBookList, (dialog, which) -> {
            if (selectedBookIndex != which) {
                selectedBookIndex = which;
                currentChapterNumber = 1; // Reset chapter
                updateSelectionButtonsText(); // Update button texts
                populateChapterList();       // Update chapter list view
                updateCurrentChapterTitle(); // Update title display
                resetMediaPlayer();         // Stop playback
                // Load chapter 1 of the selected book, don't autoplay
                loadAudio(currentChapterNumber, false);
            }
        });
        builder.show();
    }

    private void populateChapterList() {
        if (selectedBookIndex < 0 || selectedBookIndex >= chaptersPerBook.length) return;

        int totalChapters = chaptersPerBook[selectedBookIndex];
        ArrayList<String> chapterNames = new ArrayList<>();
        String chapterLabel = (selectedVersionIndex == 1) ? "అధ్యాయం " : "Chapter ";

        for (int i = 1; i <= totalChapters; i++) {
            chapterNames.add(chapterLabel + i);
        }
        chapterAdapter.setChapters(chapterNames);

        // Ensure highlight is correct or reset
        if (currentChapterNumber >= 1 && currentChapterNumber <= totalChapters) {
            chapterAdapter.updatePlayingChapter(currentChapterNumber - 1);
        } else {
            currentChapterNumber = 1;
            chapterAdapter.updatePlayingChapter(0);
        }
    }

    private void updateSelectionButtonsText() {
        selectVersionButton.setText(versions[selectedVersionIndex]);
        String[] currentBookList = (selectedVersionIndex == 0) ? booksEnglish : booksTelugu;
        if (selectedBookIndex >= 0 && selectedBookIndex < currentBookList.length) {
            currentBookName = currentBookList[selectedBookIndex];
            selectBookButton.setText(currentBookName);
        } else {
            currentBookName = "N/A";
            selectBookButton.setText("Select Book");
        }
    }

    private void updateCurrentChapterTitle() {
        if (!currentBookName.isEmpty() && !currentBookName.equals("N/A")) {
            String chapterLabel = (selectedVersionIndex == 1) ? "అధ్యాయం " : "Chapter ";
            currentChapterTitleTextView.setText(String.format("%s %s%d", currentBookName, chapterLabel, currentChapterNumber));
        } else {
            currentChapterTitleTextView.setText("Audio Bible");
        }
    }

    // --- Method to play previous chapter, with book navigation ---
    private void playPreviousChapter() {
        if (currentChapterNumber > 1) {
            // --- Just go to previous chapter in the same book ---
            currentChapterNumber--;
        } else if (selectedBookIndex > 0) {
            // --- Go to the LAST chapter of the PREVIOUS book ---
            selectedBookIndex--;
            // Get the number of chapters in the new (previous) book
            currentChapterNumber = chaptersPerBook[selectedBookIndex];
            // --- Update UI for the new book ---
            updateSelectionButtonsText(); // Update book button text
            populateChapterList();       // Update the recycler view list
        } else {
            // --- Already at the very first chapter (Genesis 1) ---
            Toast.makeText(this, "First chapter of the Bible", Toast.LENGTH_SHORT).show();
            return; // Stop here
        }
        // --- Update title display and list highlight ---
        updateCurrentChapterTitle();
        chapterAdapter.updatePlayingChapter(currentChapterNumber - 1);
        // --- Load and play the audio ---
        loadAudio(currentChapterNumber, true); // true = auto play
    }

    // --- Method to play next chapter, with book navigation ---
    private void playNextChapter() {
        // Ensure selectedBookIndex is valid before using it
        if (selectedBookIndex < 0 || selectedBookIndex >= chaptersPerBook.length) {
            Toast.makeText(this, "Invalid book selection", Toast.LENGTH_SHORT).show();
            return;
        }

        int chapterCount = chaptersPerBook[selectedBookIndex];
        if (currentChapterNumber < chapterCount) {
            // --- Just go to next chapter in the same book ---
            currentChapterNumber++;
        } else if (selectedBookIndex < chaptersPerBook.length - 1) {
            // --- Go to the FIRST chapter of the NEXT book ---
            selectedBookIndex++;
            currentChapterNumber = 1; // Go to chapter 1 of the new book
            // --- Update UI for the new book ---
            updateSelectionButtonsText(); // Update book button text
            populateChapterList();       // Update the recycler view list
        } else {
            // --- Already at the very last chapter (Revelation last chapter) ---
            Toast.makeText(this, "End of the Bible reached", Toast.LENGTH_SHORT).show();
            return; // Stop here
        }
        // --- Update title display and list highlight ---
        updateCurrentChapterTitle();
        chapterAdapter.updatePlayingChapter(currentChapterNumber - 1);
        // --- Load and play the audio ---
        loadAudio(currentChapterNumber, true); // true = auto play
    }

    private void togglePlayPause() {
        if (mediaPlayer == null) {
            loadAudio(currentChapterNumber, true);
            return;
        }
        if (!isPrepared) {
            Toast.makeText(this, "Audio loading...", Toast.LENGTH_SHORT).show();
            return;
        }

        if (mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            playPauseButton.setImageResource(R.drawable.ic_play);
            handler.removeCallbacks(updateSeekBar);
        } else {
            mediaPlayer.start();
            playPauseButton.setImageResource(R.drawable.ic_pause);
            handler.post(updateSeekBar);
            chapterAdapter.updatePlayingChapter(currentChapterNumber - 1);
        }
    }

    private void setupSeekBarListener() {
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && isPrepared && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                    currentTimeTextView.setText(formatTime(progress));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { /* No action */ }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { /* No action */ }
        });
    }

    private void loadAudio(int chapterToLoad, boolean autoPlay) {
        resetMediaPlayer();
        setPlayerControlsEnabled(false);
        isPrepared = false;

        if (selectedBookIndex < 0 || selectedBookIndex >= chaptersPerBook.length ||
                chapterToLoad < 1 || chapterToLoad > chaptersPerBook[selectedBookIndex]) {
            Toast.makeText(this, "Invalid chapter ("+ chapterToLoad + ") for book " + selectedBookIndex, Toast.LENGTH_SHORT).show();
            playPauseButton.setImageResource(R.drawable.ic_play);
            if(chapterAdapter!=null) chapterAdapter.updatePlayingChapter(-1);
            return;
        }

        currentChapterNumber = chapterToLoad;
        updateCurrentChapterTitle();
        if(chapterAdapter!=null) chapterAdapter.updatePlayingChapter(currentChapterNumber - 1);


        int bookApiIndex = selectedBookIndex + 1;
        String versionCode = versionCodes[selectedVersionIndex];
        String audioUrl = "http://kjv.wordfree.net/bibles/app/audio/" + versionCode + "/" + bookApiIndex + "/" + currentChapterNumber + ".mp3";
        if (versionCode.equals("29")) {
            audioUrl = "http://audio4.wordfree.net/bibles/app/audio/" + versionCode + "/" + bookApiIndex + "/" + currentChapterNumber + ".mp3";
        }
        // Log.d("AudioBible", "Loading URL: " + audioUrl);

        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(audioUrl);
            mediaPlayer.setOnPreparedListener(mp -> {
                isPrepared = true;
                setPlayerControlsEnabled(true);
                seekBar.setMax(mp.getDuration());
                totalTimeTextView.setText(formatTime(mp.getDuration()));
                currentTimeTextView.setText(formatTime(0));
                seekBar.setProgress(0);

                if (autoPlay) {
                    mp.start();
                    playPauseButton.setImageResource(R.drawable.ic_pause);
                    handler.post(updateSeekBar);
                } else {
                    playPauseButton.setImageResource(R.drawable.ic_play);
                }
            });

            mediaPlayer.setOnCompletionListener(mp -> {
                playPauseButton.setImageResource(R.drawable.ic_play);
                handler.removeCallbacks(updateSeekBar);
                if(mediaPlayer != null && isPrepared) { // Check isPrepared prevents issues if completion happens after reset
                    try {
                        seekBar.setProgress(0); // Reset progress visually
                        currentTimeTextView.setText(formatTime(0));
                    } catch (Exception e) { /* Ignore */ }
                }
                isPrepared = false; // Needs prepare again
                // --- Auto-play next chapter on completion ---
                // playNextChapter(); // Uncomment this line to enable auto-advance
            });

            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                Toast.makeText(AudioBibleActivity.this, "Error playing audio ("+ what + "," + extra +")", Toast.LENGTH_LONG).show();
                resetMediaPlayer();
                setPlayerControlsEnabled(false);
                playPauseButton.setImageResource(R.drawable.ic_play);
                if(chapterAdapter!=null) chapterAdapter.updatePlayingChapter(-1);
                return true;
            });

            mediaPlayer.prepareAsync();

        } catch (IOException e) {
            Toast.makeText(this, "Cannot load audio: " + e.getMessage(), Toast.LENGTH_LONG).show();
            // Log.e("AudioBible", "IOException on setDataSource", e);
            resetMediaPlayer();
            setPlayerControlsEnabled(false);
            playPauseButton.setImageResource(R.drawable.ic_play);
            if(chapterAdapter!=null) chapterAdapter.updatePlayingChapter(-1);
        } catch (IllegalArgumentException e) {
            Toast.makeText(this, "Invalid audio URL.", Toast.LENGTH_LONG).show();
            // Log.e("AudioBible", "IllegalArgumentException on setDataSource", e);
            resetMediaPlayer();
            setPlayerControlsEnabled(false);
            playPauseButton.setImageResource(R.drawable.ic_play);
            if(chapterAdapter!=null) chapterAdapter.updatePlayingChapter(-1);
        } catch (SecurityException e) {
            Toast.makeText(this, "Network permission issue?", Toast.LENGTH_LONG).show();
            // Log.e("AudioBible", "SecurityException on setDataSource", e);
            resetMediaPlayer();
            setPlayerControlsEnabled(false);
            playPauseButton.setImageResource(R.drawable.ic_play);
            if(chapterAdapter!=null) chapterAdapter.updatePlayingChapter(-1);
        }
    }

    @Override
    public void onChapterClick(int position) {
        int clickedChapterNumber = position + 1;
        if (mediaPlayer == null || clickedChapterNumber != currentChapterNumber || !isPrepared || !mediaPlayer.isPlaying()) {
            loadAudio(clickedChapterNumber, true);
        } else {
            // Optional: If clicking the currently playing chapter, maybe seek to start?
            // mediaPlayer.seekTo(0);
            Toast.makeText(this, "Chapter " + clickedChapterNumber + " already selected", Toast.LENGTH_SHORT).show();
        }
    }

    private final Runnable updateSeekBar = new Runnable() {
        public void run() {
            if (isPrepared && mediaPlayer != null && mediaPlayer.isPlaying()) {
                try {
                    int current = mediaPlayer.getCurrentPosition();
                    seekBar.setProgress(current);
                    currentTimeTextView.setText(formatTime(current));
                    handler.postDelayed(this, 500);
                } catch (IllegalStateException e) {
                    handler.removeCallbacks(this);
                }
            } else {
                handler.removeCallbacks(this);
            }
        }
    };

    private String formatTime(int millis) {
        if (millis < 0) millis = 0; // Ensure non-negative time
        long minutes = TimeUnit.MILLISECONDS.toMinutes(millis);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(millis) - TimeUnit.MINUTES.toSeconds(minutes); // Correct seconds calculation
        return String.format("%02d:%02d", minutes, seconds);
    }

    private void resetMediaPlayer() {
        if (mediaPlayer != null) {
            handler.removeCallbacks(updateSeekBar); // Stop UI updates *before* releasing
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.reset();
                mediaPlayer.release();
            } catch (Exception e) { /* Ignore */ }
            mediaPlayer = null;
        }
        isPrepared = false;
        // Reset UI elements related to playback state
        seekBar.setProgress(0);
        currentTimeTextView.setText("00:00");
        totalTimeTextView.setText("00:00");
        // Don't necessarily reset play button icon here, depends on context
    }

    private void setPlayerControlsEnabled(boolean enabled) {
        playPauseButton.setEnabled(enabled);
        seekBar.setEnabled(enabled);

        if (enabled && isPrepared) { // Check isPrepared for duration access
            // Enable based on chapter number AND boundaries
            previousButton.setEnabled(currentChapterNumber > 1 || selectedBookIndex > 0);
            nextButton.setEnabled(currentChapterNumber < chaptersPerBook[selectedBookIndex] || selectedBookIndex < chaptersPerBook.length - 1);
        }
        else if (enabled && !isPrepared){
            // If enabled but not prepared yet (e.g., just loaded), disable prev/next until duration known
            previousButton.setEnabled(false);
            nextButton.setEnabled(false);
        }
        else { // If disabled
            previousButton.setEnabled(false);
            nextButton.setEnabled(false);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        resetMediaPlayer(); // Release resources
    }
}