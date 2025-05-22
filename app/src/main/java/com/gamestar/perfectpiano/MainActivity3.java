package com.gamestar.perfectpiano;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;

import com.gamestar.perfectpiano.learn.LearnActivity;

import i3.ImageAdapter;


public class MainActivity3 extends AppCompatActivity implements AdapterView.OnItemClickListener {

    private static final int[] MENU_ICONS = {R.drawable.nav_learn_icon,
            R.drawable.nav_keyboard_icon,
            R.drawable.nav_mulitplayer_icon,
            R.drawable.nav_mulitplayer_connect,
            R.drawable.nav_found_icon,
            R.drawable.nav_filemanager_icon
    };

    public static final int[] J = {1, 2, 8, 3, 9, 5};

    private static final int[] MENU_TITLES = {R.string.nav_learn_play,
            R.string.nav_Piano,
            R.string.nav_multiplayer_game,
            R.string.nav_multiplayer_connect,
            R.string.nav_piano_zone,
            R.string.nav_file_manager
    };

    public static final int[] DRAWER_TITLES = {R.string.found_plugin,
            R.string.midi_device_manager_title,
            R.string.nav_explore,
            R.string.nav_menu_settings,
            R.string.menu_about
    };
    public static final int[] DRAWER_ICONS = {R.drawable.nav_menu_plugin,
            R.drawable.nav_device_manager,
            R.drawable.nav_sns,
            R.drawable.nav_settings,
            R.drawable.nav_menu_help
    };

    public static final int[] T = {2, 1, 13, 9, 10};

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.navigation_vertical_layout);
        refreshViews(getResources().getConfiguration());
    }

    private void initDrawer(int orientation) {
        drawerLayout = findViewById(R.id.draw_layout);
        Toolbar toolbar = findViewById(R.id.tl_custom);
        toolbar.setTitleTextColor(getResources().getColor(R.color.white));
        toolbar.setTitle(R.string.app_name);

        if (orientation == Configuration.ORIENTATION_PORTRAIT) {
            ListView listView = findViewById(R.id.lv_left_menu);
            FrameLayout frameLayout = (FrameLayout) LayoutInflater.from(this).inflate(R.layout.nav_menu_header_layout, null);
            listView.addHeaderView(frameLayout);
            listView.setAdapter(new f());
            ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
            drawerLayout.addDrawerListener(toggle);
            toggle.syncState();
        }
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        refreshViews(newConfig);
    }

    void refreshViews(Configuration newConfig) {
        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            setContentView(R.layout.activity_navigation_menu);
            initLandLayout();
            initDrawer(newConfig.orientation);
        } else {
            setContentView(R.layout.navigation_vertical_layout);
            initDrawer(newConfig.orientation);
            initVertLayout();
        }
    }

    private void initLandLayout() {
        GalleryFlow galleryFlow = findViewById(R.id.navigation_gallery);
        ImageAdapter galleryAdapter = new ImageAdapter(this, MENU_ICONS, MENU_TITLES, getResources().getDisplayMetrics().widthPixels);

        float spacing = getResources().getDimension(R.dimen.nav_item_space);
        galleryFlow.setFadingEdgeLength(0);
        galleryFlow.setSpacing((int) spacing);

        galleryFlow.setAnimationDuration(256);
        int length = MENU_ICONS.length;
        int initialSelection = 1073741823;

        while (initialSelection < 1073741823 + length) {
            if (initialSelection % length == 2) {
                break;
            } else {
                initialSelection++;
            }
        }

        if (initialSelection >= 1073741823 + length) {
            initialSelection = 2;
        }

        galleryFlow.setAdapter(galleryAdapter);
        galleryFlow.setSelection(initialSelection);
        galleryFlow.setOnItemClickListener(this);

    }

    private void initVertLayout() {
        NavigationVerticalGrideView navigationVerticalGrideView = findViewById(R.id.vertical_gridview);
        navigationVerticalGrideView.setResIdArray(MENU_TITLES, MENU_ICONS);
        navigationVerticalGrideView.setSelectListener(new NavigationVerticalGrideView.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                int action = MainActivity3.J[position % MENU_ICONS.length];
                handleNavigation(action);
            }
        });
    }

    @Override
    public void onItemClick(AdapterView<?> parent, android.view.View view, int position, long id) {
        // Handle navigation based on the item clicked.
        // In your original file, the click handling was based on f9963i (action IDs)
        // For example:
        int action = MainActivity3.J[position % MENU_ICONS.length];
        handleNavigation(action);
        drawerLayout.closeDrawers();
    }

    void handleNavigation(int action) {
        switch (action) {
            case 1:
                // Navigate to Learn Play
                startActivity(new Intent(MainActivity3.this, LearnActivity.class));
                break;
            case 2:
                // Navigate to Keyboard
                startActivity(new Intent(MainActivity3.this, MainActivity.class));
                break;
            case 3:
                // Navigate to Multiplayer Game
                break;
            case 5:
                // Navigate to File Manager
                break;
            case 8:
                // Navigate to Piano Zone
                break;
            case 9:
                // Handle Multiplayer Connect or similar action
                break;
            default:
                break;
        }
    }

    public class f extends BaseAdapter {
        public f() {
        }

        @Override // android.widget.Adapter
        public final int getCount() {
            return DRAWER_ICONS.length;
        }

        @Override // android.widget.Adapter
        public final Object getItem(int i10) {
            return i10;
        }

        @Override // android.widget.Adapter
        public final long getItemId(int i10) {
            return i10;
        }

        @Override // android.widget.Adapter
        public final View getView(int i10, View view, ViewGroup viewGroup) {
            LinearLayout linearLayout = (LinearLayout) view;
            MainActivity3 mainActivity3 = MainActivity3.this;
            if (linearLayout == null) {
                linearLayout = (LinearLayout) LayoutInflater.from(mainActivity3).inflate(R.layout.menu_item_view, (ViewGroup) null);
            }
            ImageView imageView = linearLayout.findViewById(R.id.item_icon);
            TextView textView = linearLayout.findViewById(R.id.item_title);
            int[] iArr = DRAWER_TITLES;
            int[] iArr2 = DRAWER_ICONS;
            if (iArr2 != null && iArr2.length == iArr.length) {
                imageView.setImageResource(iArr2[i10]);
            } else {
                imageView.setVisibility(View.GONE);
            }
            textView.setText(iArr[i10]);
            if (i10 == 2) {
                ImageView imageView2 = linearLayout.findViewById(R.id.item_red_point);
                imageView2.setVisibility(View.VISIBLE);
            }
            return linearLayout;
        }
    }
}