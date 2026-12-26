package com.mana3rdward.tatapudi;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private LinearLayout root;
    private SharedPreferences prefs;
    private EditText nameInput, phoneInput, detailsInput;
    private Spinner categorySpinner;
    private final String[] categories = {"రోడ్లు", "డ్రైనేజీ", "వీధి దీపాలు", "తాగునీరు", "చెత్త సమస్య", "ఇతర సమస్య"};

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("ward_data", MODE_PRIVATE);
        showHome();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density); }
    private TextView text(String s, int size, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size);
        t.setTextColor(0xFF172554); t.setPadding(dp(4), dp(8), dp(4), dp(8));
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }
    private Button button(String label) {
        Button b = new Button(this); b.setText(label); return b;
    }
    private EditText edit(String hint, int lines) {
        EditText e = new EditText(this); e.setHint(hint); e.setTextSize(16);
        e.setPadding(dp(12), dp(8), dp(12), dp(8));
        if (lines > 1) { e.setMinLines(lines); e.setGravity(Gravity.TOP); }
        return e;
    }
    private void setup(String title) {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(24));
        root.setBackgroundColor(0xFFF8FAFC);
        scroll.addView(root); setContentView(scroll);
        TextView heading = text(title, 23, true);
        heading.setGravity(Gravity.CENTER);
        heading.setTextColor(0xFF0F3D75);
        root.addView(heading);
        TextView sub = text("మీ సమస్య – మా బాధ్యత", 16, true);
        sub.setGravity(Gravity.CENTER); root.addView(sub);
        View line = new View(this); line.setBackgroundColor(0xFFCBD5E1);
        root.addView(line, new LinearLayout.LayoutParams(-1, dp(1)));
    }
    private void showHome() {
        setup("మన 3వ వార్డు – తాతపూడి");
        root.addView(text("స్వాగతం! మీ వార్డులోని సమస్యను ఇక్కడ నమోదు చేయండి.", 17, false));
        root.addView(text("మీ పేరు", 15, true)); nameInput = edit("మీ పేరు నమోదు చేయండి", 1); root.addView(nameInput);
        root.addView(text("మొబైల్ నంబర్", 15, true)); phoneInput = edit("మీ ఫోన్ నంబర్", 1); phoneInput.setInputType(3); root.addView(phoneInput);
        root.addView(text("సమస్య రకం", 15, true));
        categorySpinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        categorySpinner.setAdapter(adapter); root.addView(categorySpinner);
        root.addView(text("సమస్య వివరాలు", 15, true)); detailsInput = edit("మీ సమస్యను వివరంగా రాయండి", 4); root.addView(detailsInput);
        Button send = button("WhatsApp ద్వారా ఫిర్యాదు పంపండి"); root.addView(send);
        send.setOnClickListener(v -> submit());
        Button admin = button("Admin – ఈ ఫోన్‌లో సేవ్ చేసిన ఫిర్యాదులు"); root.addView(admin);
        admin.setOnClickListener(v -> showAdmin());
        root.addView(text("గమనిక: ఈ ప్రారంభ వెర్షన్ ఫిర్యాదు వివరాలను ఈ ఫోన్‌లో సేవ్ చేసి WhatsApp ద్వారా పంపుతుంది. అన్ని ఫోన్ల మధ్య సమకాలీకరణ, Admin push notifications కోసం సర్వర్/Firebase కనెక్షన్ తదుపరి దశలో ఏర్పాటు చేయాలి.", 13, false));
    }
    private void submit() {
        String name = nameInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String details = detailsInput.getText().toString().trim();
        String category = categorySpinner.getSelectedItem().toString();
        if (name.isEmpty() || details.isEmpty()) {
            Toast.makeText(this, "దయచేసి పేరు మరియు సమస్య వివరాలు నమోదు చేయండి", Toast.LENGTH_LONG).show(); return;
        }
        String id = "W3-" + (System.currentTimeMillis() % 1000000);
        try {
            JSONArray arr = new JSONArray(prefs.getString("complaints", "[]"));
            JSONObject item = new JSONObject();
            item.put("id", id); item.put("name", name); item.put("phone", phone);
            item.put("category", category); item.put("details", details); item.put("status", "కొత్త ఫిర్యాదు");
            arr.put(item); prefs.edit().putString("complaints", arr.toString()).apply();
            String message = "Mana 3rd Ward – Tatapudi%0Aఫిర్యాదు ID: " + id +
                "%0Aపేరు: " + name + "%0Aఫోన్: " + phone +
                "%0Aసమస్య: " + category + "%0Aవివరాలు: " + details;
            String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.toString());
            // Ward contact supplied by the user earlier; WhatsApp uses country code 91.
            Uri uri = Uri.parse("https://wa.me/919121460311?text=" + encoded);
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);
            Toast.makeText(this, "ఫిర్యాదు సేవ్ అయింది. WhatsAppలో Send నొక్కండి. ID: " + id, Toast.LENGTH_LONG).show();
            detailsInput.setText("");
        } catch (Exception e) {
            Toast.makeText(this, "ఫిర్యాదు సిద్ధం చేయడంలో సమస్య వచ్చింది", Toast.LENGTH_LONG).show();
        }
    }
    private void showAdmin() {
        setup("Admin Dashboard");
        Button back = button("← Home"); root.addView(back); back.setOnClickListener(v -> showHome());
        JSONArray arr;
        try { arr = new JSONArray(prefs.getString("complaints", "[]")); }
        catch (Exception e) { arr = new JSONArray(); }
        root.addView(text("ఈ ఫోన్‌లో సేవ్ చేసిన ఫిర్యాదులు: " + arr.length(), 17, true));
        if (arr.length() == 0) root.addView(text("ఇంకా ఫిర్యాదులు లేవు.", 16, false));
        for (int i = arr.length()-1; i >= 0; i--) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            String info = o.optString("id") + "\n" + o.optString("category") +
                "\n" + o.optString("name") + " (" + o.optString("phone") + ")" +
                "\n" + o.optString("details") + "\nస్థితి: " + o.optString("status");
            TextView card = text(info, 15, false);
            card.setBackgroundColor(0xFFE2E8F0); card.setPadding(dp(12), dp(12), dp(12), dp(12));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.setMargins(0, dp(8), 0, dp(8));
            root.addView(card, lp);
        }
        root.addView(text("ఇది స్థానిక డాష్‌బోర్డ్ మాత్రమే. ప్రజల ఫోన్ల నుంచి వచ్చే ఫిర్యాదులు ఒకే చోట కనిపించాలంటే ఆన్‌లైన్ డేటాబేస్ మరియు Admin login కలపాలి.", 13, false));
    }
}
