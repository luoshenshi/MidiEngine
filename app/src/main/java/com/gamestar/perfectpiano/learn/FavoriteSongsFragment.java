package com.gamestar.perfectpiano.learn;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gamestar.perfectpiano.Adapters.SongAdapter;
import com.gamestar.perfectpiano.MainActivity2;
import com.gamestar.perfectpiano.MainActivity3;
import com.gamestar.perfectpiano.R;

import java.util.ArrayList;

public class FavoriteSongsFragment extends Fragment {

    private RecyclerView recyclerView;
    private ArrayList<SongItem> songList;
    private Button start_button;
    private String clickedSong;

    // Predefined MIDI files (from y.java)
    public static final String[] MIDI_FILES = {"We Wish You a Merry Christmas.mid", "Auld Lang Syne.mid", "Happy Birthday.mid", "Bridal Chorus-Wagner.mid", "Polish Folk Song.mid", "Red River Valley-Canadian Folk Song.mid", "My Darling Clementine-US Folk Song.mid", "Silent Night(Both Hand)-Josef Mohr.mid", "Edelweiss-Richard Rodgers.mid", "Lullaby-Franz Seraphicus Peter Schubert.mid", "Lullaby-Johannes Brahms.mid", "Amazing Grace-James.P.Carrell, David S.Clayton.mid", "Ode to Joy-Beethoven.mid", "If You're Happy and You Know It-Japanese Folk Song.mid", "London Bridge-Britain Folk Song.mid", "Sakura-Japan Folk Song.mid", "Twinkle Twinkle Little Star.mid", "Fur Elise-Beethoven.mid", "Jingle Bells-James Pierpont.mid", "Super Mario Theme-Unkonw.mid", "Harry Potter's Theme-John Williams.mid", "Green Sleeves-English folk song.mid", "Scarborough Fair-Britain Folk Song.mid", "Four Swans-Pyotr llyich Tchaikovsky.mid", "Five Hundred Miles-The Brothers Four.mid", "Butterfly lovers.mid", "Traumerei-Robert Schumann.mid", "Humoreske-Antonin Lepold Dvorak.mid", "Happy Birthday Partita in D.mid", "Jehovah is Love.mid", "Katusha-Russian Folk Song.mid", "A Time For Us(Romeo and Juliet Theme)-Nino Rota.mid", "Moon River-Henry Mancini.mid", "Take Me Home Country Road-John Denver.mid", "Love Story-Andy Williams.mid", "Sound of Silence-Simon & Garfunkel.mid", "Sealed With A Kiss-Brian Hyland.mid", "Eyes On Me(Final Fantasy Theme)-Faye Wong.mid", "Doraemon.mid", "Innocent(Castle in the sky, both hands)-Joe Hisaishi.mid", "Kiss The Rain(Full)-Yiruma.mid", "Canon in D-Johann Pachelbel.mid", "Turkish March-Mozart.mid", "Alla Turca(Both Hands, Crazy Piano)-Mozart.mid", "Minuet-Bach.mid", "Nocturne-Chopin.mid", "Minuet in G Major-Beethoven.mid", "Moonlight Sonata-Beethoven.mid", "Le Nozze di Figaro-Mozart.mid", "Serenade-Franz Schubert.mid", "Symphony Fate No.1-Beethoven.mid", "Eine Kleine Nachtmusik-Mozart.mid", "Can Can-Jacques Offenbach.mid", "Santa Lucia-Italy Folk Song.mid", "The yankees minor-American folk songs.mid", "Souvenirs d'enfance(Childhood Memories, Right hand)-Richard Clayderman.mid", "Triste Coeur(Sad Heart, Right Hand)-Richard Clayderman.mid", "Triste Coeur(Sad Heart, Both Hands)-Richard Clayderman.mid", "Ballade pour Adeline(Ballad for Adeline, Right Hand).mid", "Ballade pour Adeline(Ballad for Adeline, Both Hands)-Richard Clayderman.mid", "Mariage D'amour(Dreaming wedding)-Richard Clayderman.mid", "A Comme Amour('L' for Love, Both Hands)-Richard Clayderman.mid", "Don't Cry For Me, Argentina(Right Hand)-Andrew Lloyd Webber.mid", "Don't Cry For Me, Argentina(Both Hands)-Andrew Lloyd Webber.mid"};

    public static final String[] IMAGE_PATHS = {"album/easy/we_wish_you_a_merry_christmas.jpg", "album/easy/auld_lang_syne.jpg", "album/easy/happy_birthday.jpg", "album/easy/bridal_chorus.jpg", "album/easy/Polish Folk Song.jpg", "album/easy/Red River Valley.jpg", "album/easy/My Darling Clementine.jpg", "album/easy/Slient Night.jpg", "album/easy/Edelweiss.jpg", "album/easy/Lullaby 1.jpg", "album/easy/Lullaby 2.jpg", "album/easy/Amazing Grace.jpg", "album/easy/Ode to Joy.jpg", "album/easy/If You Are Happy And You Know It.jpg", "album/easy/London Bridge.jpg", "album/easy/Sakura.jpg", "album/medium/Twinkle-Twinkle-Little-Star.jpg", "album/medium/Fur-Elise.jpg", "album/medium/Jingle-Bells.jpg", "album/hard/Super-Mario-Theme.jpg", "album/medium/Harry-Potter's-Theme.jpg", "album/medium/Green-Sleeves.jpg", "album/medium/Scarborough-Fair.jpg", "album/medium/Four-Swans.jpg", "album/medium/Five-Hundred-Miles.jpg", "album/medium/The-Butterfly-Lovers.jpg", "album/medium/Traumerei.jpg", "album/medium/Humoreske.jpg", "album/medium/Happy-Birthday-in-D.jpg", "album/medium/Jehovah-is-Love.jpg", "album/medium/Katusha.jpg", "album/medium/A-Time-for-Us.jpg", "album/medium/Moon-River.jpg", "album/hard/Take-Me-Home-Country-Roads.jpg", "album/medium/Love-Story.jpg", "album/hard/Sounds-Of-Silence.jpg", "album/medium/Sealed-with-a-Kiss-.jpg", "album/medium/Eyes-On-Me.jpg", "album/medium/Doraemon.jpg", "album/medium/Innocent(castle-in-the-sky).jpg", "album/medium/Kiss-The-Rain.jpg", "album/hard/Canon-In-D.jpg", "album/hard/Turkish-March.jpg", "album/hard/Alla-Turca.jpg", "album/hard/Minuet.jpg", "album/hard/Nocturne.jpg", "album/hard/Minuet-in-G-Major.jpg", "album/hard/Moonlight-Sonata.jpg", "album/hard/Le-nozze-di-Figaro.jpg", "album/hard/Serenade.jpg", "album/hard/Symphony-No.-1.jpg", "album/hard/Eine-kleine-Nachtmusik.jpg", "album/hard/Can-Can.jpg", "album/hard/Santa-Lucia.jpg", "album/hard/The-Yankees-Minor.jpg", "album/hard/Childhood-Memories.jpg", "album/hard/Sad-Heart.jpg", "album/hard/Sad-Heart.jpg", "album/hard/Ballad-for-Adeline.jpg", "album/hard/Ballad-for-Adeline.jpg", "album/hard/Dreaming-Wedding.jpg", "album/hard/A-comme-amour-(L-for-Love).jpg", "album/hard/Don't-Cry-For-Me-Argentina.jpg", "album/hard/Don't-Cry-For-Me-Argentina.jpg"};

    public static final String[] SONG_NAME = {
            // From f10546g
            "We Wish You a Merry Christmas", "Auld Lang Syne - Scotland Folk Song", "Happy Birthday",
            "Bridal Chorus - Wagner", "Polish Folk Song", "Red River Valley - Canadian Folk Song",
            "My Darling Clementine - US Folk Song", "Silent Night - Josef Mohr", "Edelweiss - Richard Rodgers",
            "Lullaby - Franz Seraphicus Peter Schubert", "Lullaby - Johannes Brahms",
            "Amazing Grace - James P. Carrell, David S. Clayton", "Ode to Joy - Beethoven",
            "If You're Happy and You Know It - Japanese Folk Song", "London Bridge - Britain Folk Song",
            "Sakura - Japan folk song",

            // From f10547h
            "Twinkle Twinkle Little Star", "Fur Elise - Beethoven", "Jingle Bells - James Pierpont",
            "Super Mario Theme - Unknown", "Harry Potter's Theme - John Williams",
            "Green Sleeves - English folk song", "Scarborough Fair - Britain Folk Song",
            "Four Swans - Pyotr Ilyich Tchaikovsky", "Five Hundred Miles - The Brothers Four",
            "Butterfly lovers", "Traumerei - Robert Schumann", "Humoreske - Antonín Leopold Dvořák",
            "happy birthday partita in D", "Jehovah is Love", "Katusha - Russian Folk Song",
            "A Time For Us(Romeo and Juliet Theme) - Nino Rota", "Moon River - Henry Mancini",
            "Take Me Home Country Road - John Denver", "Love Story - Andy Williams",
            "Sound of Silence - Simon & Garfunkel", "Sealed With A Kiss - Brian Hyland",
            "Eyes On Me(Final Fantasy Theme) - Faye Wong", "夢をかなえてドラえもん - 吉川ひなの",
            "Innocent(Castle in the sky, both hands) - Joe Hisaishi", "Kiss The Rain(Full) - YIRUMA",

            // From f10548i
            "Canon in D - Johann Pachelbel", "Turkish March - Mozart", "Alla Turca(Phone Performance Test) - Mozart",
            "Minuet - Bach", "Nocturne - Chopin", "Minuet in G Major - Beethoven",
            "Moonlight Sonata - Beethoven", "Le Nozze di Figaro - Mozart", "Serenade - Franz Schubert",
            "Symphony Fate No.1 - Beethoven", "Eine kleine Nachtmusik - Mozart", "Can Can - Jacques Offenbach",
            "Santa Lucia - Italy Folk Song", "The Yankees Minor - American folk songs",
            "Souvenirs d'enfance(Childhood Memories, Easy Version) - Richard Clayderman",
            "Triste Coeur(Sad Heart, Easy Version) - Richard Clayderman", "Triste Coeur(Sad Heart) - Richard Clayderman",
            "Ballade pour Adeline(Ballad for Adeline, Easy Version) - Richard Clayderman",
            "Ballade pour Adeline(Ballad for Adeline) - Richard Clayderman",
            "Mariage D'amour(Dreaming Wedding) - Richard Clayderman",
            "A Comme Amour(\"L\" for Love) - Richard Clayderman",
            "Don't Cry For Me, Argentina(Easy Version) - Andrew Lloyd Webber",
            "Don't Cry For Me, Argentina - Andrew Lloyd Webber"
    };


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favorite_songs, container, false);

        recyclerView = view.findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        songList = loadSongs();
        SongAdapter adapter = new SongAdapter(songList, getContext(), songName -> {
            clickedSong = songName; // Update selected song
            showCustomDialog();
        });

        recyclerView.setAdapter(adapter);
        return view;
    }

    private ArrayList<SongItem> loadSongs() {
        ArrayList<SongItem> songs = new ArrayList<>();

        for (int i = 0; i < MIDI_FILES.length; i++) {
            String songName = MIDI_FILES[i].replace(".mid", "");
            String imagePath = IMAGE_PATHS[i];
            String artist = SONG_NAME[i];
            songs.add(new SongItem(songName, imagePath, artist));
        }

        return songs;
    }

    void showCustomDialog() {
        AlertDialog.Builder dialog = new AlertDialog.Builder(getContext());
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View dialogView;
        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {
            dialogView = inflater.inflate(R.layout.learnmode_launcher_dialog_layout, null);
        } else {
            dialogView = inflater.inflate(R.layout.learnmode_launcher_dialog_layout_vartical, null);
        }
        dialog.setView(dialogView);
        AlertDialog alertDialog = dialog.create();
        alertDialog.show();

        Button start_button = dialogView.findViewById(R.id.start_button);
        start_button.setOnClickListener(view -> {
            if (clickedSong != null) {
                Intent intent = new Intent(getContext(), MainActivity2.class);
                intent.putExtra("mid_song", clickedSong);
                startActivity(intent);
                alertDialog.dismiss(); // Close dialog after starting activity
            }
        });
    }
}