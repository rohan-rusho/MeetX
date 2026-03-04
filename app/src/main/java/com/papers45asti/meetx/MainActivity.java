package com.papers45asti.meetx;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editTextStart, editTextEnd;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextStart = findViewById(R.id.editTextStart);
        editTextEnd = findViewById(R.id.editTextEnd);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Meeting time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateMeetingTime();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateMeetingTime() {
        String startStr = editTextStart.getText().toString().trim();
        String endStr = editTextEnd.getText().toString().trim();

        if (startStr.isEmpty() || endStr.isEmpty()) {
            Toast.makeText(this, "Enter start and end time.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Parse times as HH:mm
            String[] startParts = startStr.split(":");
            String[] endParts = endStr.split(":");

            if (startParts.length != 2 || endParts.length != 2) {
                resultText = "Enter times in HH:mm format.";
                textResult.setText(resultText);
                btnCopy.setVisibility(View.GONE);
                btnShare.setVisibility(View.GONE);
                return;
            }

            int startHour = Integer.parseInt(startParts[0]);
            int startMinute = Integer.parseInt(startParts[1]);
            int endHour = Integer.parseInt(endParts[0]);
            int endMinute = Integer.parseInt(endParts[1]);

            if (startHour < 0 || startHour > 23 || startMinute < 0 || startMinute > 59 ||
                    endHour < 0 || endHour > 23 || endMinute < 0 || endMinute > 59) {
                resultText = "Invalid time values.";
                textResult.setText(resultText);
                btnCopy.setVisibility(View.GONE);
                btnShare.setVisibility(View.GONE);
                return;
            }

            int startTotal = startHour * 60 + startMinute;
            int endTotal = endHour * 60 + endMinute;

            int diff = endTotal - startTotal;
            if (diff < 0) {
                // If end is on the next day
                diff += 24 * 60;
            }

            int hours = diff / 60;
            int minutes = diff % 60;

            resultText = String.format(Locale.US, "Meeting time: %d hour%s %d minute%s",
                    hours, hours == 1 ? "" : "s", minutes, minutes == 1 ? "" : "s");

            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

        } catch (Exception e) {
            Toast.makeText(this, "Input valid times in HH:mm.", Toast.LENGTH_SHORT).show();
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("MeetX Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextStart.setText("");
        editTextEnd.setText("");
        resultText = "";
        textResult.setText("Meeting time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}