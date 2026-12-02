package tn.flous.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

public class ExpensesActivity extends Activity {
    private final Session data = Session.DATA;
    private TextView availableText;
    private EditText nameInput, amountInput;
    private RadioGroup categories;
    private ArrayAdapter<Session.Expense> adapter;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expenses);
        availableText = findViewById(R.id.availableText);
        nameInput = findViewById(R.id.expenseName);
        amountInput = findViewById(R.id.expenseAmount);
        categories = findViewById(R.id.categoryGroup);
        ListView list = findViewById(R.id.expenseList);
        String solde = getIntent().getStringExtra("solde");
        availableText.setText("Disponible : " + (solde == null ? Session.money(data.available()) : solde));
        // Une liste dynamique, alimentée directement par l'ArrayList du modèle.
        adapter = new ArrayAdapter<>(this, R.layout.row_expense, R.id.expenseRowText, data.expenses);
        list.setAdapter(adapter);
        list.setEmptyView(findViewById(R.id.emptyExpenses));
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        findViewById(R.id.addExpense).setOnClickListener(v -> addExpense());
        list.setOnItemClickListener((parent, view, position, id) -> {
            Session.Expense expense = adapter.getItem(position);
            if (expense == null) return;
            new AlertDialog.Builder(this)
                .setTitle("Supprimer la dépense ?")
                .setMessage(expense.name + " — " + Session.money(expense.amount) + "\nLe montant sera rendu au solde.")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    data.deleteExpense(expense);
                    refresh();
                    Toast.makeText(this, "Dépense supprimée", Toast.LENGTH_SHORT).show();
                }).show();
        });
    }
    @Override protected void onResume() { super.onResume(); refresh(); }
    private void addExpense() {
        String name = nameInput.getText().toString().trim();
        if (name.isEmpty()) { nameInput.setError("Saisissez un libellé."); return; }
        RadioButton selected = findViewById(categories.getCheckedRadioButtonId());
        if (selected == null) { Toast.makeText(this, "Choisissez une catégorie", Toast.LENGTH_SHORT).show(); return; }
        try {
            long amount = Session.parseAmount(amountInput.getText().toString());
            data.addExpense(name, amount, selected.getText().toString());
            nameInput.setText(""); amountInput.setText("");
            refresh();
            Toast.makeText(this, "Dépense ajoutée", Toast.LENGTH_SHORT).show();
        } catch (IllegalArgumentException ex) { amountInput.setError(ex.getMessage()); }
    }
    private void refresh() {
        adapter.notifyDataSetChanged();
        availableText.setText("Disponible : " + Session.money(data.available()));
    }
}
