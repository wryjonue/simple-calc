package bpsu_cs2c.bagtashjp.midtermcalc;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;

public class CalculatorActivity extends AppCompatActivity {
    public static double theAnswer = 0;
    Button nb0, nb1, nb2, nb3, nb4, nb5, nb6, nb7, nb8, nb9;
    Button[] numButtons;
    Button opPlus, opMinus, opTimes, opDiv, opMod, opEquals;
    Button[] opButtons;
    TextView resultPreview;
    String num1 = "";
    String num2 = "";
    String op = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_calc);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        nb0 = findViewById(R.id.num0);
        nb1 = findViewById(R.id.num1);
        nb2 = findViewById(R.id.num2);
        nb3 = findViewById(R.id.num3);
        nb4 = findViewById(R.id.num4);
        nb5 = findViewById(R.id.num5);
        nb6 = findViewById(R.id.num6);
        nb7 = findViewById(R.id.num7);
        nb8 = findViewById(R.id.num8);
        nb9 = findViewById(R.id.num9);
        opPlus = findViewById(R.id.opPlus);
        opMinus = findViewById(R.id.opMinus);
        opTimes = findViewById(R.id.opTimes);
        opDiv = findViewById(R.id.opDiv);
        opMod = findViewById(R.id.opMod);
        opEquals = findViewById(R.id.opEquals);
        resultPreview = findViewById(R.id.previewText);
        numButtons = new Button[]{
                nb0, nb1, nb2, nb3, nb4, nb5, nb6, nb7, nb8, nb9
        };
        opButtons = new Button[]{
                opPlus, opMinus, opTimes, opDiv, opMod, opEquals
        };
        for (Button b : numButtons) {
            b.setOnClickListener(v -> {
                String number = ((Button) v).getText().toString();
                Log.d("Calculator", "Number pressed: " + number);
                switch (mode){
                    case MODE_BLANK, MODE_NEG -> {
                        num1 = num1 + number;
                        mode = MODE_NUM;
                    }
                    case MODE_NUM -> {
                        num1 = num1 + number;
                    }
                    case MODE_OP, MODE_OPNEG, MODE_MATCH -> {
                        num2 = num2 + number;
                        mode = MODE_MATCH;
                    }
                }
                updateMode();
            });
        }
        for (Button b : opButtons) {
            if (b == opEquals) continue;
            if (b == opMinus) continue;
            b.setOnClickListener(v -> {
                String operation = ((Button) v).getText().toString();
                Log.d("Calculator", "Operation pressed: " + operation);
                switch (mode){
                    case MODE_NUM, MODE_OP -> {
                        op = operation;
                        mode = MODE_OP;
                    }
                    case MODE_MATCH -> {
                        DecimalFormat df = new DecimalFormat("0.##");
                        num1 = df.format(calculate());
                        op = operation;
                        num2 = "";
                        mode = MODE_OP;
                    }
                }

                updateMode();
            });
        }
        opMinus.setOnClickListener(v -> {
            Log.d("Calculator", "Minus pressed");
            switch (mode) {
                case MODE_BLANK -> {
                    num1 = "-";
                    mode = MODE_NEG;
                }
                case MODE_NUM -> {
                    op = "-";
                    mode = MODE_OP;
                }
                case MODE_OP -> {
                    num2 = "-";
                    mode = MODE_OPNEG;
                }
                case MODE_MATCH -> {
                    DecimalFormat df = new DecimalFormat("0.##");
                    num1 = df.format(calculate());
                    op = "-";
                    num2 = "";
                    mode = MODE_OP;
                }
            }
            updateMode();
        });
        opEquals.setOnClickListener(v -> {
            mode = MODE_BLANK;
            theAnswer = calculate();
            num1 = "";
            num2 = "";
            op = "";
            updateMode();
            Intent intent = new Intent(CalculatorActivity.this, ResultActivity.class);
            startActivity(intent);
        });
        updateMode();
    }

    @Override
    protected void onStart() {
        super.onStart();
        updateMode();
    }

    int mode = 0;
    final int MODE_BLANK = 0;   // Canvas have no value, so 0 and equals is off.
    final int MODE_NEG = 1;     // User pressed minus before any number, so only numbers are on
    final int MODE_NUM = 2;     // User pressed a number, so everything is turned on aside from equals.
    final int MODE_OP = 3;      // User pressed an operation, equal is off because it's incomplete.
    final int MODE_OPNEG = 4;    // User pressed minus after an operation
    final int MODE_MATCH = 5;   // There are complete pair of operands and operators, so equals is on, but user can still type number, so numbers are on.
    private void enableNumsButtons(boolean enable) {
        for (Button b : numButtons) {
            b.setEnabled(enable);
        }
    }
    private void enableOpButtons(boolean enable) {
        for (Button b : opButtons) {
            b.setEnabled(enable);
        }
    }
    private void updateMode() {
        enableOpButtons(false);
        enableNumsButtons(false);
        switch (mode) {
            case MODE_BLANK:
                enableOpButtons(false);  // Can't start with + / *
                opMinus.setEnabled(true); // Can start with - (for negative numbers)
                enableNumsButtons(true);  // Allow 0-9 to start the first number
                opEquals.setEnabled(false);
                break;
            case MODE_NEG, MODE_OPNEG:
                enableOpButtons(false);
                enableNumsButtons(true);
                break;
            case MODE_NUM:
                enableOpButtons(true);
                enableNumsButtons(true);
                opEquals.setEnabled(false);
                break;
            case MODE_OP:
                enableOpButtons(false);
                opMinus.setEnabled(true);
                enableNumsButtons(true);
                opEquals.setEnabled(false);
                break;
            case MODE_MATCH:
                enableOpButtons(true);
                enableNumsButtons(true);
        }
        updatePreview();
    }
    private void updatePreview() {
        resultPreview.setText(num1 + " " + op + "  " + num2);
    }
    private double calculate() {
        double n1 = Double.parseDouble(num1);
        double n2 = Double.parseDouble(num2);
        return switch (op) {
            case "+" -> n1 + n2;
            case "-" -> n1 - n2;
            case "*" -> n1 * n2;
            case "/" -> n1 / n2;
            case "%" -> n1 % n2;
            default -> 0;
        };
    }
}

