package tn.flous.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private final Session data = Session.DATA;
    private TextView balanceText, spentText;
    private EditText walletInput;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        balanceText = findViewById(R.id.balanceText);
        spentText = findViewById(R.id.spentText);
        walletInput = findViewById(R.id.walletInput);
        if (data.budget() != 0) walletInput.setText(java.math.BigDecimal.valueOf(data.budget(), 3).toPlainString().replace('.', ','));
        findViewById(R.id.saveWallet).setOnClickListener(v -> {
            try {
                data.setBudget(Session.parseAmount(walletInput.getText().toString()));
                refresh();
                Toast.makeText(this, "Montant enregistré", Toast.LENGTH_SHORT).show();
                walletInput.clearFocus();
            } catch (IllegalArgumentException ex) { walletInput.setError(ex.getMessage()); }
        });
        findViewById(R.id.openExpenses).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ExpensesActivity.class);
            intent.putExtra("solde", Session.money(data.available()));
            startActivity(intent);
        });
        findViewById(R.id.openTasks).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, TasksActivity.class);
            intent.putExtra("titre", "Mes tâches");
            startActivity(intent);
        });
    }
    @Override protected void onResume() { super.onResume(); refresh(); }
    private void refresh() {
        balanceText.setText(Session.money(data.available()));
        spentText.setText("Dépenses : " + Session.money(data.spent()));
    }
}
