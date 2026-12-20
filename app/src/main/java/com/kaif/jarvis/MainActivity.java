package com.kaif.jarvis;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.content.pm.PackageManager;
import android.Manifest;
import android.content.ActivityNotFoundException;
import java.util.ArrayList;
import java.util.Locale;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MainActivity extends Activity {

    TextView status, response;
    TextToSpeech tts;
    LinearLayout layout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(3, 10, 25));
        getWindow().setNavigationBarColor(Color.BLACK);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(25, 30, 25, 30);
        layout.setBackgroundColor(Color.rgb(3, 10, 25));

        TextView heading = new TextView(this);
        heading.setText("KAIF JARVIS");
        heading.setTextSize(32);
        heading.setTextColor(Color.CYAN);
        heading.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("YOUR PERSONAL AI ASSISTANT");
        subtitle.setTextColor(Color.WHITE);
        subtitle.setTextSize(12);
        subtitle.setGravity(Gravity.CENTER);

        TextView circle = new TextView(this);
        circle.setText("◉");
        circle.setTextSize(100);
        circle.setTextColor(Color.CYAN);
        circle.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setText("SYSTEM ONLINE");
        status.setTextColor(Color.GREEN);
        status.setTextSize(17);
        status.setGravity(Gravity.CENTER);

        response = new TextView(this);
        response.setText("Hello Sir! I am KAIF JARVIS.");
        response.setTextColor(Color.WHITE);
        response.setTextSize(17);
        response.setGravity(Gravity.CENTER);
        response.setPadding(10, 25, 10, 25);

        Button listen = new Button(this);
        listen.setText("START LISTENING");

        listen.setOnClickListener(v -> listenCommand());

        layout.addView(heading);
        layout.addView(subtitle);
        layout.addView(circle);
        layout.addView(status);
        layout.addView(response);
        layout.addView(listen);

        setContentView(layout);

        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("en", "IN"));
            }
        });
    }

    private void speak(String message) {
        response.setText(message);
        if (tts != null) {
            tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis");
        }
    }

    private void listenCommand() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[]{Manifest.permission.RECORD_AUDIO}, 101);
            return;
        }

        try {
            Intent intent = new Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "en-IN");
            intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Hello Sir, I am listening");

            startActivityForResult(intent, 102);
            status.setText("LISTENING...");
        } catch (ActivityNotFoundException e) {
            speak("Voice recognition is not available.");
        }
    }

    @Override
    protected void onActivityResult(int requestCode,
            int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 102 && resultCode == RESULT_OK
                && data != null) {
            ArrayList<String> results =
                data.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS);

            if (results != null && !results.isEmpty()) {
                handleCommand(results.get(0));
            }
        }
    }

    private void handleCommand(String command) {
        String c = command.toLowerCase(Locale.ROOT);

        if (c.contains("time") || c.contains("समय")) {
            String time = new SimpleDateFormat(
                "hh:mm a", Locale.getDefault()).format(new Date());
            speak("The time is " + time);
        }
        else if (c.contains("date")) {
            String date = new SimpleDateFormat(
                "dd MMMM yyyy", Locale.getDefault()).format(new Date());
            speak("Today's date is " + date);
        }
        else if (c.contains("camera")) {
            speak("Opening camera.");
            openApp("com.android.camera2");
        }
        else if (c.contains("whatsapp")) {
            speak("Opening WhatsApp.");
            openApp("com.whatsapp");
        }
        else if (c.contains("youtube")) {
            speak("Opening YouTube.");
            openApp("com.google.android.youtube");
        }
        else if (c.contains("hello") || c.contains("jarvis")) {
            speak("Yes Sir. How can I help you?");
        }
        else {
            speak("Sorry Sir, I did not understand.");
        }

        status.setText("SYSTEM ONLINE");
    }

    private void openApp(String packageName) {
        Intent launch = getPackageManager()
            .getLaunchIntentForPackage(packageName);

        if (launch != null) {
            startActivity(launch);
        } else {
            speak("Sorry Sir, app not found.");
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
