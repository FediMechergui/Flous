package tn.flous.app;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

/** Modèle simple en mémoire, partagé par les trois activités. */
final class Session {
    private long budget;
    final ArrayList<Expense> expenses = new ArrayList<>();
    final ArrayList<Task> tasks = new ArrayList<>();
    static final Session DATA = new Session();

    long budget() { return budget; }
    long spent() {
        long total = 0;
        for (Expense expense : expenses) total += expense.amount;
        return total;
    }
    long available() { return budget - spent(); }
    void setBudget(long amount) {
        if (amount < spent()) throw new IllegalArgumentException("Le montant doit couvrir les dépenses déjà enregistrées.");
        budget = amount;
    }
    void addExpense(String name, long amount, String category) {
        if (name.trim().isEmpty()) throw new IllegalArgumentException("Saisissez un libellé.");
        if (amount <= 0) throw new IllegalArgumentException("Le montant doit être supérieur à zéro.");
        if (amount > available()) throw new IllegalArgumentException("Solde insuffisant pour cette dépense.");
        if (category.trim().isEmpty()) throw new IllegalArgumentException("Choisissez une catégorie.");
        expenses.add(new Expense(name.trim(), amount, category));
    }
    void deleteExpense(Expense expense) { expenses.remove(expense); }
    void addTask(String name) {
        if (name.trim().isEmpty()) throw new IllegalArgumentException("Saisissez une tâche.");
        tasks.add(new Task(name.trim()));
    }
    static long parseAmount(String value) {
        String clean = value.trim().replace(',', '.');
        if (!clean.matches("[0-9]+(\\.[0-9]{1,3})?"))
            throw new IllegalArgumentException("Saisissez un montant valide (3 décimales maximum).");
        try {
            long amount = new BigDecimal(clean).movePointRight(3).longValueExact();
            if (amount > 999_999_999_999L) throw new ArithmeticException();
            return amount;
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Montant trop élevé.");
        }
    }
    static String money(long millimes) {
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.FRANCE);
        formatter.setMinimumFractionDigits(3);
        formatter.setMaximumFractionDigits(3);
        formatter.setRoundingMode(RoundingMode.UNNECESSARY);
        return formatter.format(BigDecimal.valueOf(millimes, 3)) + " TND";
    }
    static final class Expense {
        final String name, category;
        final long amount;
        Expense(String name, long amount, String category) {
            this.name = name; this.amount = amount; this.category = category;
        }
        @Override public String toString() { return name + "  ·  " + money(amount) + "\n" + category; }
    }
    static final class Task {
        final String name;
        boolean done;
        Task(String name) { this.name = name; }
        @Override public String toString() { return name; }
    }
}
