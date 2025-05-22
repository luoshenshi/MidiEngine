package com.gamestar.perfectpiano;

import static com.gamestar.perfectpiano.CommonThings.VISIBLE_KEYS;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.chengtao.pianoview.entity.Piano;
import com.chengtao.pianoview.listener.OnPianoListener;
import com.chengtao.pianoview.view.PianoView;
import com.gamestar.perfectpiano.keyboard.Navigator;
import com.gamestar.perfectpiano.keyboard.OverviewBar;
import com.gamestar.perfectpiano.keyboard.PerfectPianoSidebar;
import com.un4seen.bass.BASS;
import com.un4seen.bass.BASSMIDI;
import com.un4seen.bass.BASSMIDI.BASS_MIDI_FONT;
import com.gamestar.perfectpiano.midiengine.MidiFile;
import com.gamestar.perfectpiano.midiengine.MidiTrack;
import com.gamestar.perfectpiano.midiengine.event.Controller;
import com.gamestar.perfectpiano.midiengine.event.MidiEvent;
import com.gamestar.perfectpiano.midiengine.event.NoteOff;
import com.gamestar.perfectpiano.midiengine.event.NoteOn;
import com.gamestar.perfectpiano.midiengine.event.meta.Tempo;
import com.gamestar.perfectpiano.midiengine.util.MidiEventListener;
import com.gamestar.perfectpiano.midiengine.util.MidiProcessor;
import com.gamestar.perfectpiano.midiengine.util.MidiUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;

public class MainActivity extends Activity implements CommonThings.OnCommonThingsChanged, MidiEventListener {
    private PianoView pianoView;
    private Navigator navigator;
    private OverviewBar overviewBar;
    private PerfectPianoSidebar sidebar;
    private boolean isSidebarOpen = false;//    private SeekBar seekBar;
    private static final int REQUEST_CODE_PICK_FILE = 1;
    private static final int REQUEST_CODE_PERMISSION = 2;
    private MidiProcessor midiProcessor;
    private MidiFile midiFile;
    private ArrayList<Tempo> tempoArrayList = new ArrayList<>();
    private int soundFontHandle;
    private int midiStream;
    private File midiTempFile;
    private boolean sustainActive = false;
    private SoundbankPlayer soundbankPlayer;
    ImageView sustainPedal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        // Make UI Full Screen
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        View rootView = findViewById(android.R.id.content);
        rootView.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            int height = rootView.getHeight();
            if (height > 0) {
                View pianoView = findViewById(R.id.pv);
                ViewGroup.LayoutParams params = pianoView.getLayoutParams();
                params.height = height; // Stretch PianoView to full screen
                pianoView.setLayoutParams(params);
            }
        });
        pianoView = findViewById(R.id.pv);
        navigator = findViewById(R.id.navigator);
        overviewBar = findViewById(R.id.overview);
        String soundFontPath = extractSoundFont("instrument-0-0.sf2");
        hideSystemUI();
        soundbankPlayer = new SoundbankPlayer(soundFontPath);
        sidebar = findViewById(R.id.perfect_piano_sidebar);
        adjustSidebarWidth();

        CommonThings.setOnCommonThingsChanged(this);

        sidebar.post(() -> sidebar.setTranslationX(sidebar.getWidth()));

        pianoView.setPianoListener(new OnPianoListener() {
            @Override
            public void onPianoInitFinish() {
                Log.d("PianoView", "Piano initialization finished");
                pianoView.setVisibleKeys(14);
                VISIBLE_KEYS = pianoView.getVisibleWhiteKeyNum();
                overviewBar.setPianoView(pianoView);
                overviewBar.setKeyWidth(pianoView.getKeyWidth());
                overviewBar.setVisibleKeys(pianoView.getVisibleWhiteKeyNum());
                overviewBar.setLeftWhiteKeyIndex(pianoView.getLeftWhiteKeyNum());
                overviewBar.updateLayout();
                navigator.setPianoView(pianoView);
                navigator.resetArrowButtons();
            }

            @Override
            public void onPianoClick(Piano.PianoKeyType type, Piano.PianoVoice voice, int group, int positionOfGroup, int noteIndex) {

            }

            @Override
            public void onKeyDown(int noteIndex, int velocity) {
                if (sustainActive) {
                    soundbankPlayer.withSustain().playNote(noteIndex, velocity);
                } else {
                    soundbankPlayer.withoutSustain().playNote(noteIndex, velocity);
                }
            }

            @Override
            public void onKeyUp(int noteIndex) {
                soundbankPlayer.stopNote(noteIndex);
            }

        });

        pianoView.setOnScrollChangeListener(new PianoView.OnScrollChangeListener() {
            @Override
            public void onScrollChanged(int leftWhiteKeyNum) {
                overviewBar.setLeftWhiteKeyIndex(leftWhiteKeyNum);
                overviewBar.updateLayout();
            }
        });

        View customNav = findViewById(R.id.custom_nav);
        ImageView toggleButton = customNav.findViewById(R.id.menu_key);
        ImageView openExplorerButton = customNav.findViewById(R.id.fourth_right_key);
        ImageView playButton = customNav.findViewById(R.id.second_right_key);

        sustainPedal = customNav.findViewById(R.id.sixth_right_key);

        playButton.setOnClickListener((e) -> {
            if (this.midiStream == 0) {
                Toast.makeText(MainActivity.this, "Select a Midi First", Toast.LENGTH_LONG).show();
                return;
            }
            if (this.midiProcessor.isRunning()) {
                this.midiProcessor.stop();
            } else {
                this.midiProcessor.start(-1);
            }
        });
        customNav.findViewById(R.id.second_left_key).setOnClickListener((e) -> {
            if (this.midiStream == 0) {
                Toast.makeText(MainActivity.this, "Select a Midi First", Toast.LENGTH_LONG).show();
                return;
            }
            midiProcessor.reset();
            midiStream = 0;
            sustainPedal.setImageResource(R.drawable.action_bar_pedal_up);

            sustainActive = false;
        });

        openExplorerButton.setOnClickListener((e) -> {
            openFileExplorer();
        });

        toggleButton.setOnClickListener(v -> toggleSidebar());
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        initMidi();
    }

    private void initMidi() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_CODE_PERMISSION);
            }
        }
        BASS.BASS_Init(-1, 44100, 0);
    }

    @Override
    protected void onResume() {
        if (getRequestedOrientation() != ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        }
        super.onResume();
    }

    private void hideSystemUI() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                        View.SYSTEM_UI_FLAG_FULLSCREEN |
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        );

        getWindow().getDecorView().setOnSystemUiVisibilityChangeListener(
                new View.OnSystemUiVisibilityChangeListener() {
                    @Override
                    public void onSystemUiVisibilityChange(int visibility) {
                        if ((visibility & View.SYSTEM_UI_FLAG_FULLSCREEN) == 0) {
                            hideSystemUI();
                        }
                    }
                }
        );
    }

    private String extractSoundFont(String assetName) {
        File outFile = new File(getFilesDir(), assetName);
        if (!outFile.exists()) {
            try (InputStream is = getAssets().open("soundbank/" + assetName); FileOutputStream fos = new FileOutputStream(outFile)) {
                byte[] buffer = new byte[1024];
                int read;
                while ((read = is.read(buffer)) != -1) {
                    fos.write(buffer, 0, read);
                }
            } catch (IOException e) {
                e.printStackTrace();
                return null;
            }
        }
        return outFile.getAbsolutePath();
    }

    private void adjustSidebarWidth() {
        int screenSize;

        int orientation = getResources().getConfiguration().orientation;

        if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            screenSize = getResources().getDisplayMetrics().widthPixels;
        } else {
            screenSize = getResources().getDisplayMetrics().heightPixels;
        }

        int sidebarWidth = screenSize * 4 / 10;
        if (sidebarWidth < 160) {
            sidebarWidth = 160;
        }

        ViewGroup.LayoutParams params = sidebar.getLayoutParams();
        params.width = sidebarWidth;
        sidebar.setLayoutParams(params);
    }

    public void toggleSidebar() {
        if (sidebar.getWidth() <= 0 || findViewById(R.id.main_content).getWidth() <= 0) {
            sidebar.post(() -> toggleSidebar());
            return;
        }

        final int sidebarWidth = sidebar.getWidth();
        ValueAnimator sidebarAnimator;
        ValueAnimator contentAnimator;

        if (!isSidebarOpen) {
            sidebarAnimator = ValueAnimator.ofFloat(sidebarWidth, 0);
            contentAnimator = ValueAnimator.ofFloat(0, -sidebarWidth);
        } else {
            sidebarAnimator = ValueAnimator.ofFloat(0, sidebarWidth);
            contentAnimator = ValueAnimator.ofFloat(-sidebarWidth, 0);
        }

        sidebarAnimator.setDuration(200);
        sidebarAnimator.setInterpolator(new DecelerateInterpolator());
        sidebarAnimator.addUpdateListener(animation -> {
            float translationX = (float) animation.getAnimatedValue();
            sidebar.setTranslationX(translationX);
        });

        contentAnimator.setDuration(200);
        contentAnimator.setInterpolator(new DecelerateInterpolator());
        contentAnimator.addUpdateListener(animation -> {
            float translationX = (float) animation.getAnimatedValue();
            findViewById(R.id.main_content).setTranslationX(translationX);
        });

        sidebarAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                isSidebarOpen = !isSidebarOpen;
            }
        });

        sidebarAnimator.start();
        contentAnimator.start();
    }

    @Override
    public void ChangesPlus() {
        float keys = pianoView.getVisibleWhiteKeyNum();
        if (keys < 52) {
            pianoView.setVisibleKeys((keys + 1));
            overviewBar.setVisibleKeys(pianoView.getVisibleWhiteKeyNum());
            overviewBar.setKeyWidth(pianoView.getKeyWidth());
            overviewBar.setLeftWhiteKeyIndex(pianoView.getLeftWhiteKeyNum());
            overviewBar.updateLayout();
        }
    }

    @Override
    public void ChangesMinus() {
        float keys = pianoView.getVisibleWhiteKeyNum();
        if (keys > 6) {
            pianoView.setVisibleKeys((keys - 1));
            overviewBar.setVisibleKeys(pianoView.getVisibleWhiteKeyNum());
            overviewBar.setKeyWidth(pianoView.getKeyWidth());
            overviewBar.setLeftWhiteKeyIndex(pianoView.getLeftWhiteKeyNum());
            overviewBar.updateLayout();
        }
    }


    private void openFileExplorer() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("audio/midi");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, "Select MIDI File"), REQUEST_CODE_PICK_FILE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == REQUEST_CODE_PICK_FILE) {
            Uri uri = data.getData();
            if (uri != null) {
                readMidiFile(uri);
            } else {
                Toast.makeText(this, "File URI not found!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void readMidiFile(Uri midiUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(midiUri);
            if (inputStream == null) {
                Toast.makeText(this, "Failed to open MIDI file!", Toast.LENGTH_SHORT).show();
                return;
            }

            midiTempFile = new File(getCacheDir(), "temp_midi.mid");
            try (FileOutputStream outputStream = new FileOutputStream(midiTempFile)) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            }
            inputStream.close();

            this.midiFile = new MidiFile(midiTempFile);
            this.midiProcessor = new MidiProcessor(midiFile);
            this.midiProcessor.registerEventListener(this, NoteOn.class);
            this.midiProcessor.registerEventListener(this, NoteOff.class);
            this.midiProcessor.registerEventListener(this, Controller.class);
            this.midiProcessor.registerEventListener(this, Tempo.class);

            tempoArrayList = getAllBpm();

            String soundFontPath = extractSoundFont("instrument-0-0.sf2");
            if (soundFontPath == null) {
                Log.e("BASSMIDI", "Failed to extract SoundFont!");
                return;
            }

            soundFontHandle = BASSMIDI.BASS_MIDI_FontInit(soundFontPath, 0);
            if (soundFontHandle == 0) {
                Log.e("BASSMIDI", "Failed to load SoundFont!");
                return;
            }

            midiStream = BASSMIDI.BASS_MIDI_StreamCreate(2, 8388608, 0);
            if (midiStream == 0) {
                Log.e("BASSMIDI", "MIDI Stream Creation Failed!");
                return;
            }

            BASS_MIDI_FONT[] fonts = new BASS_MIDI_FONT[1];
            fonts[0] = new BASS_MIDI_FONT();
            fonts[0].font = soundFontHandle;
            fonts[0].preset = -1;
            fonts[0].bank = 0;
            BASSMIDI.BASS_MIDI_StreamSetFonts(midiStream, fonts, 1);

            Toast.makeText(this, "MIDI loaded successfully!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error reading MIDI file!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onEvent(int track, MidiEvent event, MidiEvent previousEvent, long timestamp) {
        if (event instanceof Controller controller) {
            if (controller.getControllerType() == 64) {
                sustainActive = controller.getValue() >= 64;

                if (!sustainActive) {
                    sustainPedal.setImageResource(R.drawable.action_bar_pedal_up);
                } else {
                    sustainPedal.setImageResource(R.drawable.action_bar_pedal_down);
                }
            }
        }
        if (event instanceof NoteOn noteOn) {
            int noteIndex = noteOn._noteIndex;
            double durationMs = MidiUtil.TicksToMs(0.0, midiProcessor.getCurrentTicks(), getAllBpm(), this.midiFile.getResolution());
            pianoView.touchKey(noteIndex + 21, noteOn.getVelocity(), (int) durationMs);
        }

        if (event instanceof NoteOff noteOff) {
            int noteIndex = noteOff._noteIndex;
            pianoView.releaseKey(noteIndex + 21);
        }

    }


    @Override
    public void onStart(boolean active, int track) {
    }

    @Override
    public void onStop(boolean active) {
    }

    private ArrayList<Tempo> getAllBpm() {
        ArrayList<Tempo> arrayList = new ArrayList<>();
        for (MidiTrack track : midiFile.getTracks()) {
            for (MidiEvent event : track.getEvents()) {
                if (event instanceof Tempo) {
                    arrayList.add(new Tempo(event.getTick(), event.getDelta(), ((Tempo) event).getMpqn()));
                }
            }
        }
        return arrayList;
    }
}