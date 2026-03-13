package bpsu_cs2c.bagtashjp.midtermcalc;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;

public class ResultActivity extends AppCompatActivity {
    TextView resultView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_result);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        resultView = findViewById(R.id.resultView);
        DecimalFormat df = new DecimalFormat("0.##");
        resultView.setText(df.format(CalculatorActivity.theAnswer));

        Button toHome = findViewById(R.id.toHomeBtn);
        Button toCalc = findViewById(R.id.toCalcBtn);
        toHome.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
        toCalc.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, CalculatorActivity.class);
            startActivity(intent);
            finish();
        });
    }
}