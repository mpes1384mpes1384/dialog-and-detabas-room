package com.example.a3;

import android.app.Dialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    AppDatabase db;

    ArrayList<String> items;
    ArrayAdapter<String> adapter;

    Handler handler = new Handler(Looper.getMainLooper());
    Runnable dialogRunnable;

    boolean isDialogShowing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ListView listView = findViewById(R.id.listView);

        db = AppDatabase.getInstance(this);

        items = new ArrayList<>();
        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                items
        );
        listView.setAdapter(adapter);

        loadData();

        dialogRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isDialogShowing) {
                    showDialog();
                }
                handler.postDelayed(this, 3000);
            }
        };

        handler.postDelayed(dialogRunnable, 3000);
    }

    private void showDialog() {
        if (isDialogShowing) return;

        isDialogShowing = true;

        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_add);
        dialog.setCancelable(false);

        EditText edtText = dialog.findViewById(R.id.edtText);
        Button btnSave = dialog.findViewById(R.id.btnSave);

        btnSave.setOnClickListener(v -> {
            String text = edtText.getText().toString().trim();

            if (!text.isEmpty()) {
                ItemEntity item = new ItemEntity();
                item.text = text;

                db.itemDao().insert(item);
                items.add(text);
                adapter.notifyDataSetChanged();
            }

            dialog.dismiss();
        });

        dialog.setOnDismissListener(d -> isDialogShowing = false);

        dialog.show();
    }

    private void loadData() {
        List<ItemEntity> data = db.itemDao().getAll();
        for (ItemEntity item : data) {
            items.add(item.text);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(dialogRunnable);
    }
}
