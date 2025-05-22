package com.gamestar.perfectpiano.learn;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;
import com.gamestar.perfectpiano.R;

import java.io.IOException;
import java.io.InputStream;

import com.gamestar.perfectpiano.Adapters.*;

import java.util.ArrayList;

public class LearnActivity extends AppCompatActivity {

    private TabLayout tabLayout;
    private ViewPager viewPager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.viewpager_tab_main);

        setupToolbar();
        setupViewPager();

        loadAlbumArtFromAssets("default_album_art.png");
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Learn Songs");
        }
    }

    private void setupViewPager() {
        tabLayout = findViewById(R.id.tabs);
        viewPager = findViewById(R.id.viewpager);

        ViewPagerAdapter adapter = new ViewPagerAdapter(getSupportFragmentManager());
        adapter.addFragment(new SongListFragment(), "Songs");
        adapter.addFragment(new FavoriteSongsFragment(), "Favorites");

        viewPager.setAdapter(adapter);
        tabLayout.setupWithViewPager(viewPager);
    }

    private void loadAlbumArtFromAssets(String fileName) {
        try (InputStream inputStream = getAssets().open(fileName)) {
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            // Set this bitmap to an ImageView if needed
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
