package com.example.urlmanage;


import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "url_prefs";
    private static final String KEY_URLS = "urls";

    private SharedPreferences prefs;
    private ArrayList<String> urls;
    private ArrayAdapter<String> adapter;
    private ListView listView;
    private Button btnAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        listView = findViewById(R.id.listViewUrls);
        btnAdd = findViewById(R.id.btnAdd);

        urls = loadUrls();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, urls);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String url = urls.get(position);
                if (!url.startsWith("http://") && !url.startsWith("https://")) {
                    url = "https://" + url;
                }
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(intent);
            }
        });

        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, final int position, long id) {
                final CharSequence[] options = {"ویرایش", "حذف", "لغو"};
                AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                builder.setTitle("انتخاب عملیات")
                        .setItems(options, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                if (which == 0) {
                                    showInputDialog(position);
                                } else if (which == 1) {
                                    urls.remove(position);
                                    adapter.notifyDataSetChanged();
                                    saveUrls();
                                } else {
                                    dialog.dismiss();
                                }
                            }
                        });
                builder.show();
                return true;
            }
        });

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showInputDialog(-1);
            }
        });
    }

    private void showInputDialog(final int index) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(index >= 0 ? "ویرایش آدرس" : "افزودن آدرس جدید");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        if (index >= 0) {
            input.setText(urls.get(index));
        }
        builder.setView(input);

        builder.setPositiveButton("ذخیره", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String url =input.getText().toString().trim();
                if (url.isEmpty()) return;
                if (index >= 0) {
                    urls.set(index, url);
                } else {
                    urls.add(url);
                }
                adapter.notifyDataSetChanged();
                saveUrls();
            }
        });

        builder.setNegativeButton("انصراف", null);
        builder.show();
    }

    private void saveUrls() {
        JSONArray jsonArray = new JSONArray();
        for (String url : urls) {
            jsonArray.put(url);
        }
        prefs.edit().putString(KEY_URLS, jsonArray.toString()).apply();
    }

    private ArrayList<String> loadUrls() {
        ArrayList<String> list = new ArrayList<>();
        String data = prefs.getString(KEY_URLS, null);
        if (data != null) {
            try {
                JSONArray jsonArray = new JSONArray(data);
                for (int i = 0; i < jsonArray.length(); i++) {
                    list.add(jsonArray.getString(i));
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return list;
    }
}