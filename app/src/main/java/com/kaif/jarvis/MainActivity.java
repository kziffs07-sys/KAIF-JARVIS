
package com.kaif.jarvis;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.speech.*;
import android.speech.tts.TextToSpeech;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.content.pm.PackageManager;
import android.widget.*;
import java.util.*;
import java.text.SimpleDateFormat;

public class MainActivity extends Activity {

    LinearLayout root, body, messages;
    EditText input;
    TextToSpeech tts;
    SpeechRecognizer recognizer;
    SharedPreferences prefs;
    ArrayList<String> history = new ArrayList<>();

    final int BG = Color.rgb(4,12,29);
    final int CYAN = Color.rgb(0,220,255);
    final int WHITE = Color.WHITE;
    final int BLUE = Color.rgb(12,45,75);

    String currentMode = "General AI";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(Color.BLACK);

        prefs = getSharedPreferences("KAIF_JARVIS", MODE_PRIVATE);
        loadHistory();

        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("en","IN"));
            }
        });

        home();
    }

    TextView label(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(12,13,12,13);
        return t;
    }

    Button btn(String s, Runnable r) {
        Button b = new Button(this);
        b.setText(s);
        b.setTextColor(WHITE);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(BLUE));
        b.setOnClickListener(v -> r.run());
        return b;
    }

    EditText edit(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setHintTextColor(Color.LTGRAY);
        e.setTextColor(WHITE);
        e.setPadding(12,12,12,12);
        return e;
    }

    void screen(String title) {
        root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(14,12,14,12);
        root.setBackgroundColor(BG);

        root.addView(label("KAIF JARVIS",27,CYAN));
        root.addView(label(title,17,WHITE));

        ScrollView scroll = new ScrollView(this);
        body = new LinearLayout(this);
        body.setOrientation(1);
        scroll.addView(body);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));

        LinearLayout nav = new LinearLayout(this);
        String[] names = {"HOME","CHAT","TOOLS","MORE"};
        Runnable[] actions = {
            () -> home(),
            () -> chat(),
            () -> tools(),
            () -> more()
        };

        for(int i=0;i<names.length;i++) {
            final int x=i;
            nav.addView(btn(names[i],actions[x]),
                new LinearLayout.LayoutParams(0,-2,1));
        }

        root.addView(nav);
        setContentView(root);
    }

    void home() {
        screen("PERSONAL AI ASSISTANT");

        body.addView(label("◉",95,CYAN));
        body.addView(label("SYSTEM ONLINE",19,Color.GREEN));
        body.addView(label("MY OWNER: KAIF",17,WHITE));
        body.addView(label(
            "Hello Sir! Welcome to KAIF JARVIS.",
            19,CYAN));

        String[] names = {
            "AI CHAT","VOICE ASSISTANT","IMAGE STUDIO",
            "PDF READER","DOCUMENT WRITER","TRANSLATOR",
            "MATH SOLVER","STUDY MODE","CODING ASSISTANT",
            "INTERNET SEARCH","PHONE CONTROL",
            "NOTES","REMINDERS","SETTINGS","ABOUT OWNER"
        };

        Runnable[] actions = {
            () -> chat(),
            () -> voice(),
            () -> imageStudio(),
            () -> pdfReader(),
            () -> documentWriter(),
            () -> translator(),
            () -> calculator(),
            () -> study(),
            () -> coding(),
            () -> webSearch(),
            () -> tools(),
            () -> notes(),
            () -> reminder(),
            () -> settings(),
            () -> about()
        };

        for(int i=0;i<names.length;i++) {
            final int x=i;
            body.addView(btn(names[x],actions[x]));
        }
    }

    void chat() {
        screen("AI CHAT");

        Spinner modes = new Spinner(this);
        String[] options = {
            "General AI","Study Mode","Coding",
            "Writing","Translation","Math"
        };
        modes.setAdapter(new ArrayAdapter<String>(
            this,android.R.layout.simple_spinner_dropdown_item,
            options));
        modes.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(
                    android.widget.AdapterView<?> a) {}
                public void onItemSelected(
                    android.widget.AdapterView<?> a,
                    View v,int p,long id) {
                    currentMode=options[p];
                }
            });
        body.addView(modes);

        messages = new LinearLayout(this);
        messages.setOrientation(1);
        body.addView(messages);

        input = edit("Ask KAIF JARVIS anything...");
        body.addView(input);

        body.addView(btn("SEND MESSAGE",() -> {
            String q=input.getText().toString().trim();
            if(!q.isEmpty()) {
                addMessage("YOU: "+q);
                input.setText("");
                respond(q);
            }
        }));

        body.addView(btn("NEW CHAT",() -> {
            messages.removeAllViews();
            addMessage("New chat started.");
        }));

        body.addView(btn("VOICE INPUT",() -> voice()));

        body.addView(btn("CHAT HISTORY",() -> chatHistory()));

        addMessage("KAIF JARVIS: Hello Sir!");
    }

    void addMessage(String s) {
        if(messages!=null) messages.addView(label(s,16,WHITE));
    }

    void respond(String q) {
        String x=q.toLowerCase(Locale.ROOT);
        String answer;

        if(x.contains("hello") || x.contains("hi")) {
            answer="Hello Sir! How can I help you?";
        } else if(x.contains("who are you")) {
            answer="I am KAIF JARVIS, created by Kaif.";
        } else if(x.contains("time")) {
            answer="Time: "+new SimpleDateFormat(
                "hh:mm a",Locale.getDefault()).format(new Date());
        } else if(x.contains("date")) {
            answer="Date: "+new SimpleDateFormat(
                "dd MMMM yyyy",Locale.getDefault()).format(new Date());
        } else {
            answer="Your question was received. The connected AI answer service is not configured yet.";
        }

        addMessage("JARVIS: "+answer);
        history.add("YOU: "+q);
        history.add("JARVIS: "+answer);
        saveHistory();
        speak(answer);
    }

    void chatHistory() {
        screen("CHAT HISTORY");
        for(String s:history) body.addView(label(s,15,WHITE));
        body.addView(btn("CLEAR HISTORY",() -> {
            history.clear();
            saveHistory();
            chatHistory();
        }));
    }

    void loadHistory() {
        String saved=prefs.getString("history","");
        if(!saved.isEmpty()) {
            history.addAll(Arrays.asList(saved.split("\n")));
        }
    }

    void saveHistory() {
        StringBuilder s=new StringBuilder();
        for(String item:history) s.append(item).append("\n");
        prefs.edit().putString("history",s.toString()).apply();
    }

    void voice() {
        if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)
            !=PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{
                android.Manifest.permission.RECORD_AUDIO},10);
            return;
        }

        if(!SpeechRecognizer.isRecognitionAvailable(this)) {
            speak("Voice recognition is unavailable.");
            return;
        }

        if(recognizer!=null) recognizer.destroy();
        recognizer=SpeechRecognizer.createSpeechRecognizer(this);

        Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"hi-IN");

        recognizer.setRecognitionListener(new RecognitionListener() {
            public void onReadyForSpeech(Bundle b) {}
            public void onBeginningOfSpeech() {}
            public void onRmsChanged(float r) {}
            public void onBufferReceived(byte[] b) {}
            public void onEndOfSpeech() {}
            public void onError(int e) {
                speak("Please try voice input again.");
            }
            public void onResults(Bundle b) {
                ArrayList<String> a=b.getStringArrayList(
                    SpeechRecognizer.RESULTS_RECOGNITION);
                if(a!=null && !a.isEmpty()) {
                    chat();
                    addMessage("YOU: "+a.get(0));
                    respond(a.get(0));
                }
            }
            public void onPartialResults(Bundle b) {}
            public void onEvent(int e,Bundle b) {}
        });
        recognizer.startListening(i);
    }

    void speak(String s) {
        if(tts!=null) tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,"KAIF");
    }

    void imageStudio() {
        screen("IMAGE STUDIO");
        body.addView(label(
            "Select an image from your phone.",
            16,WHITE));
        body.addView(btn("SELECT IMAGE",() -> {
            Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.setType("image/*");
            i.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(i,20);
        }));
        body.addView(label(
            "AI generation and editing require an authorized image service connection.",
            14,Color.LTGRAY));
    }

    void pdfReader() {
        screen("PDF READER");
        body.addView(btn("SELECT PDF",() -> {
            Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.setType("application/pdf");
            i.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(i,21);
        }));
        body.addView(label(
            "PDF selection is available. AI document analysis requires a connected service.",
            14,WHITE));
    }

    void documentWriter() {
        screen("DOCUMENT WRITER");
        EditText title=edit("Document title");
        EditText content=edit("Write your document here...");
        content.setMinLines(6);
        body.addView(title);
        body.addView(content);
        body.addView(btn("SHARE DOCUMENT",() -> {
            Intent i=new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_TEXT,
                title.getText()+"\n"+content.getText());
            startActivity(Intent.createChooser(i,"Share document"));
        }));
    }

    void translator() {
        screen("TRANSLATOR");
        EditText source=edit("Enter text to translate");
        body.addView(source);
        body.addView(btn("SEARCH TRANSLATION",() -> {
            webQuery("Translate "+source.getText().toString());
        }));
    }

    void calculator() {
        screen("MATH SOLVER");
        EditText a=edit("First number");
        EditText b=edit("Second number");
        body.addView(a);
        body.addView(b);
        TextView result=label("Result appears here",20,CYAN);
        body.addView(result);

        String[] ops={"+","-","×","÷"};
        for(String op:ops) {
            body.addView(btn(op,() -> {
                try {
                    double n=Double.parseDouble(a.getText().toString());
                    double m=Double.parseDouble(b.getText().toString());
                    double r=0;
                    if(op.equals("+")) r=n+m;
                    if(op.equals("-")) r=n-m;
                    if(op.equals("×")) r=n*m;
                    if(op.equals("÷")) r=n/m;
                    result.setText("Result: "+r);
                } catch(Exception e) {
                    result.setText("Enter valid numbers.");
                }
            }));
        }
    }

    void study() {
        screen("STUDY MODE");
        body.addView(label(
            "Study topics, notes and learning resources.",
            16,WHITE));
        body.addView(btn("SEARCH STUDY TOPIC",() ->
            webQuery("Educational explanation")));
        body.addView(btn("MATH SOLVER",() -> calculator()));
        body.addView(btn("CODING LESSONS",() -> coding()));
    }

    void coding() {
        screen("CODING ASSISTANT");
        EditText q=edit("Ask a programming question");
        body.addView(q);
        body.addView(btn("SEARCH CODING HELP",() ->
            webQuery("Programming tutorial "+q.getText())));
        body.addView(label(
            "Code answers from an AI service are not connected yet.",
            14,Color.LTGRAY));
    }

    void webSearch() {
        screen("INTERNET SEARCH");
        EditText q=edit("What do you want to search?");
        body.addView(q);
        body.addView(btn("SEARCH",() ->
            webQuery(q.getText().toString())));
    }

    void webQuery(String q) {
        Intent i=new Intent(Intent.ACTION_WEB_SEARCH);
        i.putExtra("query",q);
        safeStart(i);
    }

    void tools() {
        screen("PHONE CONTROL");

        body.addView(btn("OPEN CAMERA",() ->
            safeStart(new Intent("android.media.action.IMAGE_CAPTURE"))));

        body.addView(btn("OPEN WHATSAPP",() ->
            openApp("com.whatsapp")));

        body.addView(btn("OPEN YOUTUBE",() ->
            openApp("com.google.android.youtube")));

        body.addView(btn("OPEN PHONE DIALER",() ->
            safeStart(new Intent(Intent.ACTION_DIAL))));

        body.addView(btn("OPEN SETTINGS",() ->
            safeStart(new Intent(android.provider.Settings.ACTION_SETTINGS))));

        body.addView(btn("DEVICE INFORMATION",() ->
            new AlertDialog.Builder(this)
                .setTitle("DEVICE")
                .setMessage("Android version: "+
                    android.os.Build.VERSION.RELEASE)
                .setPositiveButton("OK",null).show()));
    }

    void openApp(String pkg) {
        Intent i=getPackageManager().getLaunchIntentForPackage(pkg);
        if(i!=null) safeStart(i);
        else speak("Application not installed.");
    }

    void notes() {
        screen("QUICK NOTES");
        EditText note=edit("Write your note");
        note.setMinLines(5);
        body.addView(note);
        body.addView(btn("SAVE NOTE",() -> {
            prefs.edit().putString("note",
                note.getText().toString()).apply();
            speak("Note saved.");
        }));
        body.addView(btn("LOAD NOTE",() ->
            note.setText(prefs.getString("note",""))));
    }

    void reminder() {
        screen("REMINDERS");
        EditText title=edit("Reminder title");
        body.addView(title);
        body.addView(btn("CREATE REMINDER",() -> {
            Intent i=new Intent(Intent.ACTION_INSERT);
            i.setData(android.provider.CalendarContract.Events.CONTENT_URI);
            i.putExtra(android.provider.CalendarContract.Events.TITLE,
                title.getText().toString());
            safeStart(i);
        }));
    }

    void more() {
        screen("MORE FEATURES");
        body.addView(btn("CALCULATOR",() -> calculator()));
        body.addView(btn("NOTES",() -> notes()));
        body.addView(btn("REMINDERS",() -> reminder()));
        body.addView(btn("STUDY MODE",() -> study()));
        body.addView(btn("IMAGE STUDIO",() -> imageStudio()));
        body.addView(btn("PDF READER",() -> pdfReader()));
        body.addView(btn("DOCUMENT WRITER",() -> documentWriter()));
        body.addView(btn("TRANSLATOR",() -> translator()));
        body.addView(btn("CODING ASSISTANT",() -> coding()));
    }

    void settings() {
        screen("SETTINGS");
        body.addView(btn("TEST VOICE",() ->
            speak("Hello Sir. I am KAIF JARVIS.")));
        body.addView(btn("STOP VOICE",() -> {
            if(tts!=null) tts.stop();
            if(recognizer!=null) recognizer.cancel();
        }));
        body.addView(btn("CLEAR CHAT HISTORY",() -> {
            history.clear();
            saveHistory();
            speak("Chat history cleared.");
        }));
        body.addView(btn("ABOUT OWNER",() -> about()));
    }

    void about() {
        screen("ABOUT OWNER");
        body.addView(label("KAIF JARVIS",26,CYAN));
        body.addView(label("MY OWNER: KAIF",20,WHITE));
        body.addView(label(
            "Created by Kaif.\nYour personal assistant.",
            17,WHITE));
    }

    void safeStart(Intent i) {
        try {
            startActivity(i);
        } catch(Exception e) {
            speak("This feature is not available.");
        }
    }

    @Override
    protected void onDestroy() {
        if(recognizer!=null) recognizer.destroy();
        if(tts!=null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
