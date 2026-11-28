package com.example.personalizatortekstu;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.graphics.ColorUtils;

public class MainActivity extends AppCompatActivity {

    private ImageView bgImage;
    private LinearLayout panel;
    private TextView tvText, tvAlphaLabel, tvAlphaLayout;
    private Button btnChangeText, btnChangeColor, btnChangeBg;
    private SwitchCompat switchNight;
    private SeekBar seekAlpha, seekAlphaL;

    private int[] images = {R.drawable.tlo1, R.drawable.tlo2, R.drawable.tlo3};
    private int[] colors;
    private String[] texts;
    private int[] styles = {Typeface.NORMAL, Typeface.BOLD, Typeface.ITALIC, Typeface.BOLD_ITALIC};

    private int imageIndex = 0;
    private int textIndex = 0;
    private int colorIndex = 0;
    private int textAlphaPercent = 100;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bgImage = findViewById(R.id.bgImage);
        panel = findViewById(R.id.panel);
        tvText = findViewById(R.id.tvText);
        tvAlphaLabel = findViewById(R.id.tvAlphaLabel);
        tvAlphaLayout = findViewById(R.id.tvAlphaLayout);
        btnChangeText = findViewById(R.id.btnChangeText);
        btnChangeColor = findViewById(R.id.btnChangeColor);
        btnChangeBg = findViewById(R.id.btnChangeBg);
        switchNight = findViewById(R.id.switchNight);
        seekAlpha = findViewById(R.id.seekAlpha);
        seekAlphaL = findViewById(R.id.seekAlphaL);

        texts = getResources().getStringArray(R.array.texts);
        colors = new int[]{
                getColor(R.color.text_color),
                getColor(R.color.text_opt2),
                getColor(R.color.text_opt3)
        };

        prefs = getSharedPreferences("prefs", MODE_PRIVATE);
        colorIndex = prefs.getInt("colorIndex", 0) % colors.length;

        if (savedInstanceState != null) {
            imageIndex = savedInstanceState.getInt("imageIndex", 0);
            textIndex = savedInstanceState.getInt("textIndex", 0);
        }

        // stan poczatkowy
        bgImage.setImageResource(images[imageIndex]);
        tvText.setText(texts[textIndex]);
        tvText.setTypeface(null, styles[textIndex % styles.length]);
        applyTextColor();

        // przelacznik zgodny z aktualnym trybem (przed ustawieniem listenera)
        int nightMask = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        switchNight.setChecked(nightMask == Configuration.UI_MODE_NIGHT_YES);

        btnChangeText.setOnClickListener(v -> {
            textIndex = (textIndex + 1) % texts.length;
            tvText.setText(texts[textIndex]);
            tvText.setTypeface(null, styles[textIndex % styles.length]);
        });

        btnChangeColor.setOnClickListener(v -> {
            colorIndex = (colorIndex + 1) % colors.length;
            prefs.edit().putInt("colorIndex", colorIndex).apply();
            applyTextColor();
        });

        btnChangeBg.setOnClickListener(v -> {
            imageIndex = (imageIndex + 1) % images.length;
            bgImage.setImageResource(images[imageIndex]);
        });

        switchNight.setOnCheckedChangeListener((buttonView, isChecked) ->
                AppCompatDelegate.setDefaultNightMode(isChecked
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO));

        seekAlpha.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textAlphaPercent = progress;
                applyTextColor();
                tvAlphaLabel.setText("Przezroczystość tekstu: " + progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        seekAlphaL.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int base = getColor(R.color.card_bg);
                int alpha = Color.alpha(base) * progress / 100;
                panel.setBackgroundColor(ColorUtils.setAlphaComponent(base, alpha));
                tvAlphaLayout.setText("Przezroczystość tła panelu: " + progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void applyTextColor() {
        int alpha = textAlphaPercent * 255 / 100;
        tvText.setTextColor(ColorUtils.setAlphaComponent(colors[colorIndex], alpha));
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("imageIndex", imageIndex);
        outState.putInt("textIndex", textIndex);
    }
}