cd ~/KAIF-JARVIS

cat > app/src/main/java/com/kaif/jarvis/MainActivity.java <<'EOF'
package com.kaif.jarvis;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.animation.RotateAnimation;
import android.view.animation.LinearInterpolator;
import android.widget.*;
import android.content.Intent;
import android.speech.SpeechRecognizer;
import android.speech.RecognizerIntent;
import android.speech.RecognitionListener;
import android.speech.tts.TextToSpeech;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {

    TextView status, response, circle;
    TextToSpeech tts;
    SpeechRecognizer recognizer;
    Intent speechIntent;
    Handler handler = new Handler();
    boolean listening = false;
    boolean speaking = false;

    LinearLayout layout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(3,10,25));
        getWindow().setNavigationBarColor(Color.BLACK);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(25,30,25,30);
        layout.setBackgroundColor(Color.rgb(3,10,25));

        TextView heading = new TextView(this);
        heading.setText("KAIF JARVIS");
        heading.setTextSize(32);
        heading.setTextColor(Color.CYAN);
        heading.setGravity(Gravity.CENTER);

        TextView owner = new TextView(this);
        owner.setText("MY OWNER: KAIF");
        owner.setTextColor(Color.WHITE);
        owner.setTextSize(14);
        owner.setGravity(Gravity.CENTER);

        circle = new TextView(this);
        circle.setText("◉");
        circle.setTextSize(110);
        circle.setTextColor(Color.CYAN);
        circle.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setText("SYSTEM ONLINE");
        status.setTextSize(18);
        status.setTextColor(Color.GREEN);
        status.setGravity(Gravity.CENTER);

        response = new TextView(this);
        response.setTextColor(Color.WHITE);
        response.setTextSize(17);
        response.setGravity(Gravity.CENTER);
        response.setPadding(10,25,10,25);
        response.setText("Hello Sir! I am KAIF JARVIS.");

        Button start = new Button(this);
        start.setText("ACTIVATE JARVIS");
        start.setOnClickListener(v -> activate());

        layout.addView(heading);
        layout.addView(owner);
        layout.addView(circle);
        layout.addView(status);
        layout.addView(response);
        layout.addView(start);

        setContentView(layout);

        tts = new TextToSpeech(this, result -> {
            if(result == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("en","IN"));
                tts.setSpeechRate(1.0f);
                welcome();
            }
        });

        if(Build.VERSION.SDK_INT >= 23 &&
           checkSelfPermission(Manifest.permission.RECORD_AUDIO)
           != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[]{Manifest.permission.RECORD_AUDIO}, 101);
        }
    }

    private void welcome() {
        speak("Hello Sir, I am KAIF JARVIS. I was created by Kaif.");
    }

    private void activate() {
        if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)
           != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[]{Manifest.permission.RECORD_AUDIO},101);
            return;
        }

        if(!SpeechRecognizer.isRecognitionAvailable(this)) {
            response.setText("Speech recognition service is unavailable.");
            return;
        }

        if(recognizer != null) {
            recognizer.destroy();
        }

        recognizer = SpeechRecognizer.createSpeechRecognizer(this);

        speechIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        speechIntent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        speechIntent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE,
            "hi-IN");
        speechIntent.putExtra(
            RecognizerIntent.EXTRA_PARTIAL_RESULTS,true);

        recognizer.setRecognitionListener(new RecognitionListener() {

            public void onReadyForSpeech(Bundle params) {
                listening = true;
                status.setText("LISTENING...");
                circle.setTextColor(Color.CYAN);
            }

            public void onBeginningOfSpeech() {
                status.setText("HEARING YOUR VOICE...");
            }

            public void onRmsChanged(float rms) {}

            public void onBufferReceived(byte[] buffer) {}

            public void onEndOfSpeech() {
                status.setText("THINKING...");
            }

            public void onError(int error) {
                listening = false;
                if(!speaking) {
                    restartListening();
                }
            }

            public void onResults(Bundle results) {
                ArrayList<String> matches =
                    results.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION);

                if(matches != null && !matches.isEmpty()) {
                    handleCommand(matches.get(0));
                } else {
                    restartListening();
                }
            }

            public void onPartialResults(Bundle results) {}

            public void onEvent(int eventType, Bundle params) {}
        });

        startListening();
    }

    private void startListening() {
        if(recognizer == null || speaking) return;

        try {
            recognizer.startListening(speechIntent);
            status.setText("LISTENING...");
        } catch(Exception e) {
            restartListening();
        }
    }

    private void restartListening() {
        handler.postDelayed(() -> {
            if(recognizer != null && !speaking) {
                startListening();
            }
        },700);
    }

    private void handleCommand(String command) {
        String c = command.toLowerCase(Locale.ROOT);

        response.setText("You: " + command);

        if(c.contains("hello") || c.contains("हेलो")) {
            speak("Yes Sir. I am KAIF JARVIS. How can I help you?");
        }
        else if(c.contains("तुम कौन") || c.contains("who are you")) {
            speak("I am KAIF JARVIS, your personal AI assistant. I was created by Kaif.");
        }
        else if(c.contains("समय") || c.contains("time")) {
            String time = new java.text.SimpleDateFormat(
                "hh:mm a",Locale.getDefault())
                .format(new java.util.Date());
            speak("The time is " + time);
        }
        else if(c.contains("तारीख") || c.contains("date")) {
            String date = new java.text.SimpleDateFormat(
                "dd MMMM yyyy",Locale.getDefault())
                .format(new java.util.Date());
            speak("Today's date is " + date);
        }
        else {
            speak("Sir, I heard your question. My AI connection is being configured.");
        }
    }

    private void speak(String message) {
        response.setText(message);
        status.setText("SPEAKING...");
        speaking = true;

        if(tts != null) {
            tts.speak(message,TextToSpeech.QUEUE_FLUSH,null,"jarvis");
            handler.postDelayed(() -> {
                speaking = false;
                if(recognizer != null) restartListening();
                else status.setText("SYSTEM ONLINE");
            },2500);
        } else {
            speaking = false;
        }
    }

    @Override
    protected void onDestroy() {
        if(recognizer != null) recognizer.destroy();
        if(tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
EOF
