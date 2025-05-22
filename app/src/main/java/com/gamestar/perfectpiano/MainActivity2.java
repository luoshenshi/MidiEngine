package com.gamestar.perfectpiano;

import static com.gamestar.perfectpiano.CommonThings.VISIBLE_KEYS;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.chengtao.pianoview.entity.Piano;
import com.chengtao.pianoview.listener.OnPianoListener;
import com.chengtao.pianoview.view.PianoView;
import com.gamestar.opengl.GameSurfaceView;
import com.gamestar.opengl.components.SpriteImageCache;
import com.gamestar.opengl.components.SurfaceProxy;
import com.gamestar.perfectpiano.keyboard.Navigator;
import com.gamestar.perfectpiano.keyboard.OverviewBar;
import com.gamestar.perfectpiano.keyboard.PerfectPianoSidebar;
import com.gamestar.perfectpiano.learn.DropAreaInterface;
import com.gamestar.perfectpiano.learn.DropProgressBar;
import com.gamestar.perfectpiano.learn.LearnDropArea;
import com.gamestar.perfectpiano.midiengine.event.NoteEvent;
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
import com.gamestar.perfectpiano.learn.DropScene;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;

import h5.IRecordOut;
import w3.LearnNote;
import w3.LearnNoteHelper;

public class MainActivity2 extends AppCompatActivity implements CommonThings.OnCommonThingsChanged, MidiEventListener, LearnNoteHelper {
    private PianoView pianoView;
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
    public DropAreaInterface dropAreaInterface;
    private SoundbankPlayer soundbankPlayer;
    ImageView sustainPedal;
    private DropScene dropScene;
    public MidiProcessor.TrackType trackType = MidiProcessor.TrackType.DOUBLE_HANDS;
    public DropAreaInterface.PlayMode playMode = DropAreaInterface.PlayMode.BOTH;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);
        View pianoV = findViewById(R.id.piano);
        pianoView = pianoV.findViewById(R.id.piano_view);
        // Make UI full-screen
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        View rootView = findViewById(android.R.id.content);
        rootView.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            int height = rootView.getHeight();
            if (height > 0) {
                ViewGroup.LayoutParams params = pianoView.getLayoutParams();
                params.height = height; // Stretch PianoView to full screen
                pianoView.setLayoutParams(params);
            }
        });
        String soundFontPath = extractSoundFont("instrument-0-0.sf2");
        hideSystemUI();
        dropScene = new DropScene(this, this, false, pianoView) {
            @Override
            public boolean onNotePlayed(LearnNote learnNote) {
                return true;
            }

            @Override
            public void onMissedNote(int noteIndex, int intensity) {

            }

            @Override
            public void seekTo(long j2) {

            }

            @Override
            public void updateMarkerPosition(Marker markerVar) {

            }

            @Override
            public DropProgressBar createProgressBar() {
                return new DropProgressBar(MainActivity2.this);
            }

            @Override
            public boolean shouldEnableSurfaceRendering() {
                return false;
            }

            @Override
            public boolean shouldAutoScrollNotes() {
                return true;
            }
        };
        this.dropAreaInterface = new LearnDropArea(this, this, pianoView);
        this.dropAreaInterface.changePlayMode(DropAreaInterface.PlayMode.BOTH);
        dropScene.changePlayMode(DropAreaInterface.PlayMode.BOTH);
        SpriteImageCache.addImageCache(this, "images.plist");
        GameSurfaceView gameSurfaceView = new GameSurfaceView(this);
        SurfaceProxy surfaceProxy = new SurfaceProxy(this);
        surfaceProxy.pushScene(dropScene);
        gameSurfaceView.setProxy(surfaceProxy);


        LinearLayout layout = findViewById(R.id.learn_top_layout);
        layout.addView(gameSurfaceView);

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

        View customNav = findViewById(R.id.custom_nav);
        ImageView toggleButton = customNav.findViewById(R.id.menu_key);

        sustainPedal = customNav.findViewById(R.id.sixth_right_key);

        customNav.findViewById(R.id.second_left_key).setOnClickListener((e) -> {
            if (this.midiStream == 0) {
                Toast.makeText(MainActivity2.this, "Select a Midi First", Toast.LENGTH_LONG).show();
                return;
            }
            midiProcessor.reset();
            midiStream = 0;
            sustainPedal.setImageResource(R.drawable.action_bar_pedal_up);

            sustainActive = false;
        });

        toggleButton.setOnClickListener(v -> toggleSidebar());

        String midiSong = getIntent().getStringExtra("mid_song");

        if (midiSong == null || midiSong.isEmpty()) {
            Toast.makeText(this, "No MIDI file provided", Toast.LENGTH_LONG).show();
            Log.e("MIDI-Loader", "No MIDI file provided in intent!");
            finish();
            return;
        }

        Log.d("MIDI-Loader", "Loading MIDI: " + midiSong);

        // Load the MIDI file from assets
        File midiFile = copyMidiFromAssets(midiSong);
        if (midiFile == null || !midiFile.exists()) {
            Toast.makeText(this, "Failed to load MIDI file: " + midiSong, Toast.LENGTH_LONG).show();
            Log.e("MIDI-Loader", "MIDI file does not exist: " + midiSong);
            finish();
            return;
        }

        Log.d("MIDI-Loader", "MIDI File ready, attempting to read...");

        // Read the copied MIDI file
        readMidiFile(Uri.fromFile(midiFile));
    }

    private File copyMidiFromAssets(String fileName) {
        File outputFile = new File(getCacheDir(), fileName);
        try (InputStream is = getAssets().open("learning/" + fileName + ".mid"); FileOutputStream fos = new FileOutputStream(outputFile)) {
            byte[] buffer = new byte[1024];
            int length;
            while ((length = is.read(buffer)) != -1) {
                fos.write(buffer, 0, length);
            }
            return outputFile;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    void startPlayingMidi() {
        // Ensure a MIDI file is selected before playing
        if (this.midiStream == 0) {
            Toast.makeText(MainActivity2.this, "Select a MIDI First", Toast.LENGTH_LONG).show();
            return;
        }

        // Start or stop the MIDI processor
        if (this.midiProcessor.isRunning()) {
            this.midiProcessor.stop();
        } else {
            this.midiProcessor.start(-1);
        }

        // Update UI and playback settings
        dropScene.mainHandler.sendEmptyMessage(101);
        this.dropAreaInterface.pausePlayback();
        dropScene.resumeSurfaceRendering();
        dropScene.toggleMidiProcessing(true);
        dropScene.adjustPlaybackSpeed(3000);

        // Reset playback position
        this.dropAreaInterface.seekTo(0L);
        this.dropAreaInterface.updateMarkerPosition(DropAreaInterface.Marker.Position.START_A);

        // Adjust play mode for DOUBLE_HANDS track type
        if (trackType == MidiProcessor.TrackType.DOUBLE_HANDS) {
            if (this.playMode == DropAreaInterface.PlayMode.BOTH || this.playMode == DropAreaInterface.PlayMode.RIGHT) {
                this.playMode = DropAreaInterface.PlayMode.LEFT;
            } else {
                this.playMode = DropAreaInterface.PlayMode.BOTH;
            }
        }

        // Apply the updated play mode
        this.dropAreaInterface.changePlayMode(this.playMode);
        dropScene.changePlayMode(this.playMode);
    }

    private void hideSystemUI() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);

        getWindow().getDecorView().setOnSystemUiVisibilityChangeListener(visibility -> {
            if ((visibility & View.SYSTEM_UI_FLAG_FULLSCREEN) == 0) {
                hideSystemUI();
            }
        });
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        initMidi();
    }

    @SuppressLint("ObsoleteSdkInt")
    private void initMidi() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_CODE_PERMISSION);
            }
        }
        BASS.BASS_Init(-1, 44100, 0);
    }

    @Override
    public void onResume() {
        if (getRequestedOrientation() != ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        }
        super.onResume();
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
            sidebar.post(this::toggleSidebar);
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
            CommonThings.VISIBLE_KEYS = keys + 1;
            CommonThings.KEY_WIDTH = pianoView.getKeyWidth();  // Update key width
            pianoView.setVisibleKeys(CommonThings.VISIBLE_KEYS);
            dropScene.recalculateSceneLayout();  // Recalculate note scaling
            dropScene.onZoom(dropScene.currentScrollX, 0);  // Ensure scrolling updates
            pianoView.scroll((dropScene.currentScrollX / (52 * dropScene.keyWidth - dropScene.getRect().getWidth())) * 100f);
            dropScene.mainHandler.sendEmptyMessage(103);  // Force renderer refresh
        }
    }


    @Override
    public void ChangesMinus() {
        float keys = pianoView.getVisibleWhiteKeyNum();
        if (keys > 6) {
            CommonThings.VISIBLE_KEYS = keys - 1;  // Update global visible keys
            pianoView.setVisibleKeys(CommonThings.VISIBLE_KEYS);

            // Update DropScene key width and re-render
            dropScene.recalculateSceneLayout();  // Recalculate note scaling
            dropScene.onZoom(dropScene.currentScrollX, 0);  // Ensure scrolling updates
            pianoView.scroll((dropScene.currentScrollX / (52 * dropScene.keyWidth - dropScene.getRect().getWidth())) * 100f);
            dropScene.mainHandler.sendEmptyMessage(103);  // Force renderer refresh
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

            trackType = midiProcessor.mTrackType;
            this.dropAreaInterface.setMidiProcessor(midiProcessor);
            startPlayingMidi();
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

            long fallingNoteDelay = 3000; // Adjust based on falling speed in h.java

            runOnUiThread(() -> new Handler().postDelayed(() -> {
                pianoView.touchKey(noteIndex + 21, noteOn.getVelocity(), (int) durationMs);
            }, fallingNoteDelay));

        }

        if (event instanceof NoteOff noteOff) {
            int noteIndex = noteOff._noteIndex;

            long fallingNoteDelay = 3000; // Adjust based on falling speed in h.java

            runOnUiThread(() -> new Handler().postDelayed(() -> {
                pianoView.releaseKey(noteIndex + 21);
            }, fallingNoteDelay));

        }

        if (event instanceof NoteEvent) {
            dropScene.processNoteEvent((NoteEvent) event, previousEvent);
        }

    }

    @Override
    public void onStart(boolean z10, int i10) {

    }

    @Override
    public void onStop(boolean z10) {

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

    @Override
    public double getCurrentTicks() {
        return 0;
    }

    @Override
    public void jumpToTime(double d3) {

    }

    @Override
    public boolean isRecordingEnabled() {
        return false;
    }

    @Override
    public IRecordOut getRecordOutput() {
        return null;
    }

    @Override
    public int getRecordingDuration() {
        return 0;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dropScene.resumePlayback();
        dropScene.release();
        dropScene.restore();
        midiProcessor.reset();
    }
}