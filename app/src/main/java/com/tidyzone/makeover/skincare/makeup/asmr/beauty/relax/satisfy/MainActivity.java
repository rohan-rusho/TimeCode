package com.tidyzone.makeover.skincare.makeup.asmr.beauty.relax.satisfy;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private EditText inputDate, inputTime;
    private AppCompatButton btnConvertTimeCode, btnCopyTimeCode, btnShareTimeCode, btnResetTimeCode;
    private CardView resultCardTimeCode;
    private TextView textTimeCodeResult;
    private Calendar selectedDateTime = null;
    private String timeCodeResultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputDate = findViewById(R.id.inputDate);
        inputTime = findViewById(R.id.inputTime);
        btnConvertTimeCode = findViewById(R.id.btnConvertTimeCode);
        btnCopyTimeCode = findViewById(R.id.btnCopyTimeCode);
        btnShareTimeCode = findViewById(R.id.btnShareTimeCode);
        btnResetTimeCode = findViewById(R.id.btnResetTimeCode);
        resultCardTimeCode = findViewById(R.id.resultCardTimeCode);
        textTimeCodeResult = findViewById(R.id.textTimeCodeResult);

        inputDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        inputTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTimePicker();
            }
        });

        btnConvertTimeCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                convertToTimestamp();
            }
        });

        btnCopyTimeCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyTimeCodeResult();
            }
        });

        btnShareTimeCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareTimeCodeResult();
            }
        });

        btnResetTimeCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetAll();
            }
        });

        btnCopyTimeCode.setVisibility(View.GONE);
        btnShareTimeCode.setVisibility(View.GONE);
        resultCardTimeCode.setVisibility(View.GONE);
    }

    private void showDatePicker() {
        final Calendar now = Calendar.getInstance();
        int year = now.get(Calendar.YEAR);
        int month = now.get(Calendar.MONTH);
        int day = now.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, y, m, d) -> {
            if (selectedDateTime == null) selectedDateTime = Calendar.getInstance();
            selectedDateTime.set(Calendar.YEAR, y);
            selectedDateTime.set(Calendar.MONTH, m);
            selectedDateTime.set(Calendar.DAY_OF_MONTH, d);

            String formatted = String.format("%04d-%02d-%02d", y, m + 1, d);
            inputDate.setText(formatted);
        }, year, month, day);

        datePickerDialog.show();
    }

    private void showTimePicker() {
        final Calendar now = Calendar.getInstance();
        int hour = now.get(Calendar.HOUR_OF_DAY);
        int minute = now.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, h, m) -> {
            if (selectedDateTime == null) selectedDateTime = Calendar.getInstance();
            selectedDateTime.set(Calendar.HOUR_OF_DAY, h);
            selectedDateTime.set(Calendar.MINUTE, m);
            selectedDateTime.set(Calendar.SECOND, 0);
            selectedDateTime.set(Calendar.MILLISECOND, 0);

            String formatted = String.format("%02d:%02d", h, m);
            inputTime.setText(formatted);
        }, hour, minute, true);

        timePickerDialog.show();
    }

    private void convertToTimestamp() {
        if (selectedDateTime == null ||
                TextUtils.isEmpty(inputDate.getText().toString()) ||
                TextUtils.isEmpty(inputTime.getText().toString())) {
            timeCodeResultText = "Please select both date and time.";
            textTimeCodeResult.setText(timeCodeResultText);
            resultCardTimeCode.setVisibility(View.VISIBLE);
            btnCopyTimeCode.setVisibility(View.GONE);
            btnShareTimeCode.setVisibility(View.GONE);
            return;
        }

        long unixTimestamp = selectedDateTime.getTimeInMillis() / 1000L;
        timeCodeResultText = String.format("UNIX Timestamp:\n%d", unixTimestamp);

        textTimeCodeResult.setText(timeCodeResultText);
        resultCardTimeCode.setVisibility(View.VISIBLE);
        btnCopyTimeCode.setVisibility(View.VISIBLE);
        btnShareTimeCode.setVisibility(View.VISIBLE);
    }

    private void copyTimeCodeResult() {
        if (!TextUtils.isEmpty(timeCodeResultText)) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("TimeCode Result", timeCodeResultText);
            clipboard.setPrimaryClip(clip);
            showToast("Timestamp copied to clipboard");
        }
    }

    private void shareTimeCodeResult() {
        if (!TextUtils.isEmpty(timeCodeResultText)) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, timeCodeResultText);
            startActivity(Intent.createChooser(shareIntent, "Share Timestamp"));
        }
    }

    private void resetAll() {
        inputDate.setText("");
        inputTime.setText("");
        selectedDateTime = null;
        resultCardTimeCode.setVisibility(View.GONE);
        btnCopyTimeCode.setVisibility(View.GONE);
        btnShareTimeCode.setVisibility(View.GONE);
        timeCodeResultText = "";
    }

    private void showToast(String msg) {
        android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_SHORT).show();
    }
}