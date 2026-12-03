package com.tapas.autoreply;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        SharedPreferences prefs =
            getSharedPreferences("config", MODE_PRIVATE);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 60, 40, 40);
        layout.setBackgroundColor(Color.parseColor("#101820"));

        TextView title = new TextView(this);
        title.setText("Tapas AI Auto Reply");
        title.setTextSize(26);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Smart WhatsApp Assistant");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);
        layout.addView(subtitle);

        Switch toggle = new Switch(this);
        toggle.setText("Auto Reply");
        toggle.setTextSize(20);
        toggle.setTextColor(Color.WHITE);
        toggle.setChecked(
            prefs.getBoolean("enabled", false)
        );

        toggle.setOnCheckedChangeListener((b, checked) ->
            prefs.edit().putBoolean("enabled", checked).apply()
        );

        layout.addView(toggle);

        EditText reply = new EditText(this);
        reply.setTextColor(Color.WHITE);
        reply.setHintTextColor(Color.GRAY);
        reply.setHint("Write your reply");
        reply.setText(
            prefs.getString("reply", "নমস্কার, বলুন 😊")
        );
        layout.addView(reply);

        Button save = new Button(this);
        save.setText("SAVE REPLY");

        save.setOnClickListener(v -> {
            prefs.edit()
                .putString("reply", reply.getText().toString())
                .apply();

            Toast.makeText(this,
                "Reply Saved",
                Toast.LENGTH_SHORT).show();
        });

        layout.addView(save);

        Button permission = new Button(this);
        permission.setText("ENABLE NOTIFICATION ACCESS");

        permission.setOnClickListener(v ->
            startActivity(new Intent(
                Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
            ))
        );

        layout.addView(permission);
        setContentView(layout);
    }
}

