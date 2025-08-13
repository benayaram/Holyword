package com.holywordapp;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class BibleActivity extends AppCompatActivity {

    Spinner bookSpinner, chapterSpinner, verseSpinner;
    RecyclerView verseRecyclerView;
    BibleVerseAdapter verseAdapter;
    BibleDBHelper dbHelper;
    NotesDBHelper notesDBHelper;

    private MenuItem addToNoteMenuItem;
    private BibleVerse selectedVerse;
    private String selectedBook;
    private int selectedChapter;

    // Add navigation intent data
    private String navBookName;
    private int navChapter;
    private int navVerse;
    private boolean hasNavigationParams = false;

    private LinearLayout layoutMultiVerseActions;
    private ImageButton btnHighlight, btnShareText, btnShareImage, btnCopy;
    private ImageButton btnAddNote;
    private int[] availableColors = new int[] {
        0xFFFFFF00, // Yellow
        0xFF00FF00, // Green
        0xFF00FFFF, // Cyan
        0xFFFFA500, // Orange
        0xFFFF69B4, // Pink
        0xFF87CEEB, // Light Blue
        0xFFFFFFFF  // White (no highlight)
    };

    public static final String[] BOOKS_IN_ORDER = {
            "ఆదికాండము", "నిర్గమకాండము", "లేవీయకాండము", "సంఖ్యాకాండము", "ద్వితీయోపదేశకాండమ",
            "యెహొషువ", "న్యాయాధిపతులు", "రూతు", "సమూయేలు మొదటి గ్రంథము", "సమూయేలు రెండవ గ్రంథము",
            "రాజులు మొదటి గ్రంథము", "రాజులు రెండవ గ్రంథము", "దినవృత్తాంతములు మొదటి గ్రంథము", "దినవృత్తాంతములు రెండవ గ్రంథము",
            "ఎజ్రా", "నెహెమ్యా", "ఎస్తేరు", "యోబు గ్రంథము", "కీర్తనల గ్రంథము", "సామెతలు",
            "ప్రసంగి", "పరమగీతము", "యెషయా గ్రంథము", "యిర్మీయా", "విలాపవాక్యములు", "యెహెజ్కేలు", "దానియేలు",
            "హొషేయ", "యోవేలు", "ఆమోసు", "ఓబద్యా", "యోనా", "మీకా", "నహూము", "హబక్కూకు",
            "జెఫన్యా", "హగ్గయి", "జెకర్యా", "మలాకీ", "మత్తయి సువార్త", "మార్కు సువార్త",
            "లూకా సువార్త", "యోహాను సువార్త", "అపొస్తలుల కార్యములు", "రోమీయులకు",
            "1 కొరింథీయులకు", "2 కొరింథీయులకు", "గలతీయులకు", "ఎఫెసీయులకు",
            "ఫిలిప్పీయులకు", "కొలొస్సయులకు", "1 థెస్సలొనీకయులకు", "2 థెస్సలొనీకయులకు",
            "1 తిమోతికి", "2 తిమోతికి", "తీతుకు", "ఫిలేమోనుకు", "హెబ్రీయులకు", "యాకోబు",
            "1 పేతురు", "2 పేతురు", "1 యోహాను", "2 యోహాను", "3 యోహాను", "యూదా", "ప్రకటన గ్రంథము"
    };

    List<BibleVerse> verses = new ArrayList<>();
    private List<BibleVerse> versesToAddToNote = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bible);

        // Set up toolbar/actionbar
        getSupportActionBar().setTitle("Bible");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        bookSpinner = findViewById(R.id.spinnerBook);
        chapterSpinner = findViewById(R.id.spinnerChapter);
        verseSpinner = findViewById(R.id.spinnerVerse);
        verseRecyclerView = findViewById(R.id.recyclerViewVerses);

        // Multi-verse action bar
        layoutMultiVerseActions = findViewById(R.id.layoutMultiVerseActions);
        btnHighlight = findViewById(R.id.btnHighlight);
        btnShareText = findViewById(R.id.btnShareText);
        btnShareImage = findViewById(R.id.btnShareImage);
        btnCopy = findViewById(R.id.btnCopy);
        btnAddNote = findViewById(R.id.btnAddNote);

        dbHelper = new BibleDBHelper(this);
        notesDBHelper = new NotesDBHelper(this);

        // Check if we need to navigate to a specific verse and store parameters
        checkForNavigationParameters();

        // Set book spinner
        ArrayAdapter<String> bookAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, BOOKS_IN_ORDER);
        bookAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        bookSpinner.setAdapter(bookAdapter);

        bookSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedBook = BOOKS_IN_ORDER[position];
                List<Integer> chapters = dbHelper.getChapters(selectedBook);
                ArrayAdapter<Integer> chapAdapter = new ArrayAdapter<>(BibleActivity.this, android.R.layout.simple_spinner_item, chapters);
                chapAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                chapterSpinner.setAdapter(chapAdapter);

                // If we have navigation parameters and this is the right book, select the chapter
                if (hasNavigationParams && selectedBook.equals(navBookName)) {
                    for (int i = 0; i < chapters.size(); i++) {
                        if (chapters.get(i) == navChapter) {
                            chapterSpinner.setSelection(i);
                            break;
                        }
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        chapterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedChapter = (int) chapterSpinner.getSelectedItem();

                verses = dbHelper.getVerses(selectedBook, selectedChapter);
                setupVerseAdapter();

                List<Integer> verseNums = new ArrayList<>();
                for (BibleVerse v : verses) verseNums.add(v.verseNum);
                ArrayAdapter<Integer> verseAdapterSpinner = new ArrayAdapter<>(BibleActivity.this, android.R.layout.simple_spinner_item, verseNums);
                verseAdapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                verseSpinner.setAdapter(verseAdapterSpinner);

                // If we have navigation parameters and this is the right chapter, select the verse
                if (hasNavigationParams && selectedBook.equals(navBookName) && selectedChapter == navChapter) {
                    for (int i = 0; i < verseNums.size(); i++) {
                        if (verseNums.get(i) == navVerse) {
                            verseSpinner.setSelection(i);
                            break;
                        }
                    }
                    // Reset navigation flag after we've navigated
                    hasNavigationParams = false;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        verseSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                verseRecyclerView.scrollToPosition(position);
                verseAdapter.highlightPosition(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Start the navigation at the appropriate book if needed
        if (hasNavigationParams) {
            for (int i = 0; i < BOOKS_IN_ORDER.length; i++) {
                if (BOOKS_IN_ORDER[i].equals(navBookName)) {
                    bookSpinner.setSelection(i);
                    break;
                }
            }
        }

        // Setup multi-verse action listeners
        btnHighlight.setOnClickListener(v -> showHighlightColorDialogForSelectedVerses());
        btnShareText.setOnClickListener(v -> shareSelectedVersesAsText());
        btnShareImage.setOnClickListener(v -> shareSelectedVersesAsImage());
        btnCopy.setOnClickListener(v -> copySelectedVersesToClipboard());
        btnAddNote.setOnClickListener(v -> addSelectedVersesToNote());
    }

    private void checkForNavigationParameters() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("BOOK_NAME") &&
                intent.hasExtra("CHAPTER") && intent.hasExtra("VERSE")) {

            navBookName = intent.getStringExtra("BOOK_NAME");
            navChapter = intent.getIntExtra("CHAPTER", 1);
            navVerse = intent.getIntExtra("VERSE", 1);
            hasNavigationParams = true;
        }
    }

    private void setupVerseAdapter() {
        verseAdapter = new BibleVerseAdapter(verses);
        verseRecyclerView.setLayoutManager(new LinearLayoutManager(BibleActivity.this));
        verseRecyclerView.setAdapter(verseAdapter);

        // Load highlight colors from DB
        List<Integer> highlightColors = new ArrayList<>();
        for (BibleVerse v : verses) {
            int color = notesDBHelper.getVerseHighlightColor(selectedBook, selectedChapter, v.verseNum);
            highlightColors.add(color);
        }
        verseAdapter.setHighlightColors(highlightColors);

        verseAdapter.setOnSelectionChangedListener(selectedPositions -> {
            if (selectedPositions != null && !selectedPositions.isEmpty()) {
                layoutMultiVerseActions.setVisibility(View.VISIBLE);
            } else {
                layoutMultiVerseActions.setVisibility(View.GONE);
            }
        });

        verseAdapter.setOnAddNoteClickListener((verse, position) -> {
            selectedVerse = verse;
            showAddToNoteDialog();
        });
        verseAdapter.setOnHighlightColorChangedListener((verse, position, color) -> {
            // Optionally persist highlight color for this verse
            // For now, just visual
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_bible, menu);
        addToNoteMenuItem = menu.findItem(R.id.action_add_to_note);
        addToNoteMenuItem.setVisible(false); // Initially hidden until a verse is long-clicked
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            onBackPressed();
            return true;
        } else if (id == R.id.action_add_to_note) {
            if (selectedVerse != null) {
                showAddToNoteDialog();
            }
            return true;
        } else if (id == R.id.action_notes) {
            // Open NotesActivity
            Intent intent = new Intent(BibleActivity.this, NotesActivity.class);
            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showAddToNoteDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add to Note");

        // Get all notes
        List<Note> notes = notesDBHelper.getAllNotes();
        List<String> noteOptions = new ArrayList<>();
        noteOptions.add("Create New Note");

        for (Note note : notes) {
            noteOptions.add(note.getTitle());
        }

        // Create dialog view
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_to_note, null);
        Spinner noteSpinner = view.findViewById(R.id.spinnerNotes);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, noteOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        noteSpinner.setAdapter(adapter);

        builder.setView(view);

        builder.setPositiveButton("Add", (dialog, which) -> {
            int selectedPosition = noteSpinner.getSelectedItemPosition();

            if (selectedPosition == 0) {
                // Create new note
                showCreateNoteDialog();
            } else {
                // Add to existing note
                Note selectedNote = notes.get(selectedPosition - 1); // -1 because we added "Create New Note" at position 0
                addVersesToNote(selectedNote);
            }
        });

        builder.setNegativeButton("Cancel", null);

        builder.show();
    }

    private void showCreateNoteDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Create New Note");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_create_note, null);
        EditText titleEditText = view.findViewById(R.id.editTextNoteTitle);

        // Set default title as verse reference
        String defaultTitle = selectedBook + " " + selectedChapter + ":" + selectedVerse.verseNum;
        titleEditText.setText(defaultTitle);

        builder.setView(view);

        builder.setPositiveButton("Create", (dialog, which) -> {
            String title = titleEditText.getText().toString().trim();

            if (!title.isEmpty()) {
                Note newNote = new Note(0, title);
                long noteId = notesDBHelper.createNote(newNote);

                if (noteId > 0) {
                    newNote.setId(noteId);
                    addVersesToNote(newNote);
                }
            } else {
                Toast.makeText(this, "Title cannot be empty", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", null);

        builder.show();
    }

    private void addVersesToNote(Note note) {
        boolean allSuccess = true;
        for (BibleVerse v : versesToAddToNote) {
            VerseReference reference = new VerseReference(
                    selectedBook,
                    selectedChapter,
                    v.verseNum,
                    v.verseText);
            long id = notesDBHelper.addVerseReferenceToNote(note.getId(), reference);
            if (id <= 0) allSuccess = false;
        }
        if (allSuccess) {
            Toast.makeText(this, "Added to note: " + note.getTitle(), Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to add some verses to note", Toast.LENGTH_SHORT).show();
        }
        if (addToNoteMenuItem != null) {
            addToNoteMenuItem.setVisible(false);
        }
        selectedVerse = null;
        versesToAddToNote.clear();
    }

    // --- Multi-verse Action Handlers ---
    private void showHighlightColorDialogForSelectedVerses() {
        String[] colorNames = {"Yellow", "Green", "Cyan", "Orange", "Pink", "Light Blue", "None"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Highlight Color");
        builder.setItems(colorNames, (dialog, which) -> {
            int color = availableColors[which];
            List<Integer> selectedPositions = new ArrayList<>(verseAdapter.getSelectedPositions());
            for (int pos : selectedPositions) {
                BibleVerse v = verses.get(pos);
                notesDBHelper.setVerseHighlightColor(selectedBook, selectedChapter, v.verseNum, color);
                verseAdapter.setHighlightColor(pos, color);
            }
            Toast.makeText(this, "Highlight color applied", Toast.LENGTH_SHORT).show();
            verseAdapter.clearSelection();
        });
        builder.show();
    }

    private void addSelectedVersesToNote() {
        List<BibleVerse> selected = verseAdapter.getSelectedVerses();
        if (selected.isEmpty()) return;
        versesToAddToNote = new ArrayList<>(selected);
        selectedVerse = selected.get(0); // For default title
        showAddToNoteDialog();
        verseAdapter.clearSelection();
    }

    private void highlightSelectedVerses() {
        for (int pos : verseAdapter.getSelectedPositions()) {
            // You can update your data model here if you want to persist highlights
            // For now, just visually highlight
            // Already handled by adapter's selection color
        }
        Toast.makeText(this, "Highlighted selected verses", Toast.LENGTH_SHORT).show();
        verseAdapter.clearSelection();
    }

    private void shareSelectedVersesAsText() {
        List<BibleVerse> selected = verseAdapter.getSelectedVerses();
        if (selected.isEmpty()) return;
        StringBuilder sb = new StringBuilder();
        for (BibleVerse v : selected) {
            sb.append(selectedBook).append(" ")
              .append(selectedChapter).append(":")
              .append(v.verseNum).append(" - ")
              .append(v.verseText).append("\n");
        }
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, sb.toString());
        sendIntent.setType("text/plain");
        startActivity(Intent.createChooser(sendIntent, "Share Verses"));
        verseAdapter.clearSelection();
    }

    private void copySelectedVersesToClipboard() {
        List<BibleVerse> selected = verseAdapter.getSelectedVerses();
        if (selected.isEmpty()) return;
        StringBuilder sb = new StringBuilder();
        for (BibleVerse v : selected) {
            sb.append(selectedBook).append(" ")
              .append(selectedChapter).append(":")
              .append(v.verseNum).append(" - ")
              .append(v.verseText).append("\n");
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Bible Verses", sb.toString());
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied to clipboard", Toast.LENGTH_SHORT).show();
        verseAdapter.clearSelection();
    }

    private void shareSelectedVersesAsImage() {
        List<BibleVerse> selected = verseAdapter.getSelectedVerses();
        if (selected.isEmpty()) return;
        ArrayList<String> verseTexts = new ArrayList<>();
        for (BibleVerse v : selected) {
            verseTexts.add(selectedBook + " " + selectedChapter + ":" + v.verseNum + " - " + v.verseText);
        }
        Intent intent = new Intent(this, ShareVerseImageActivity.class);
        intent.putStringArrayListExtra("VERSES", verseTexts);
        startActivity(intent);
        verseAdapter.clearSelection();
    }
}