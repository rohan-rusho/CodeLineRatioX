package com.atrhd77wjf.codelineratiox;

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

    private EditText editTextCode, editTextComment;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextCode = findViewById(R.id.editTextCode);
        editTextComment = findViewById(R.id.editTextComment);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Ratio will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateRatio();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateRatio() {
        String codeStr = editTextCode.getText().toString().trim();
        String commentStr = editTextComment.getText().toString().trim();

        if (codeStr.isEmpty() || commentStr.isEmpty()) {
            Toast.makeText(this, "Enter code lines and comment lines.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double codeLines = Double.parseDouble(codeStr);
            double commentLines = Double.parseDouble(commentStr);

            if (codeLines < 0 || commentLines < 0) {
                resultText = "Both values must be ≥ 0.";
            } else if (codeLines == 0 && commentLines == 0) {
                resultText = "Ratio is undefined for all zero input.";
            } else if (commentLines == 0) {
                resultText = "Code : Comment = ∞ : 0";
            } else {
                // Reduce ratio to simplest integer form if possible
                int gcd = gcd((int)Math.round(codeLines), (int)Math.round(commentLines));
                int c = (int)Math.round(codeLines);
                int com = (int)Math.round(commentLines);
                if (gcd > 0) {
                    c = c / gcd;
                    com = com / gcd;
                }
                resultText = String.format(Locale.US, "Code : Comment = %d : %d", c, com);
            }

            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Input valid numbers only.", Toast.LENGTH_SHORT).show();
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    // Euclidean algorithm
    private int gcd(int a, int b) {
        if (b == 0) return Math.abs(a);
        return gcd(b, a % b);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("CodeLineRatioX Result", resultText);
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
        editTextCode.setText("");
        editTextComment.setText("");
        resultText = "";
        textResult.setText("Ratio will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}