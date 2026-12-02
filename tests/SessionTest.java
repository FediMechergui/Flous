package tn.flous.app;

public class SessionTest {
    static int checks = 0;
    static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
        checks++;
        System.out.println("OK - " + name);
    }
    static void reject(Runnable action, String name) {
        try { action.run(); } catch (IllegalArgumentException e) { check(true, name); return; }
        throw new AssertionError("Rejet attendu : " + name);
    }
    public static void main(String[] args) {
        Session s = new Session();
        check(s.available() == 0, "Solde initial nul");
        check(Session.parseAmount("12,345") == 12345, "Conversion exacte des millimes");
        check(Session.parseAmount("12.3") == 12300, "Point décimal accepté");
        check(Session.money(12500).equals("12,500 TND"), "Affichage français en TND");
        reject(() -> Session.parseAmount(""), "Montant vide rejeté");
        reject(() -> Session.parseAmount("-2"), "Montant négatif rejeté");
        reject(() -> Session.parseAmount("1,2345"), "Quatre décimales rejetées");
        reject(() -> Session.parseAmount("1e9"), "Notation scientifique rejetée");
        reject(() -> Session.parseAmount("999999999999999999999"), "Dépassement numérique rejeté");
        s.setBudget(150000);
        s.addExpense("Déjeuner", 12500, "Repas");
        s.addExpense("Taxi", 7000, "Trajet");
        check(s.spent() == 19500 && s.available() == 130500, "Calcul du solde après deux dépenses");
        reject(() -> s.addExpense("Achat", 130501, "Autre"), "Dépense supérieure au solde rejetée");
        reject(() -> s.addExpense("Achat", 0, "Autre"), "Dépense nulle rejetée");
        reject(() -> s.addExpense(" ", 100, "Autre"), "Libellé vide rejeté");
        reject(() -> s.setBudget(1000), "Montant de départ insuffisant rejeté");
        s.deleteExpense(s.expenses.get(0));
        check(s.available() == 143000, "Suppression restitue le montant");
        s.addExpense("Reste", 143000, "Autre");
        check(s.available() == 0, "Dépense égale au solde acceptée");
        reject(() -> s.addTask(" "), "Tâche vide rejetée");
        s.addTask("Faire les courses");
        check(!s.tasks.get(0).done, "Nouvelle tâche non cochée");
        s.tasks.get(0).done = true;
        check(s.tasks.get(0).done, "Tâche cochée");
        s.tasks.remove(0);
        check(s.tasks.isEmpty(), "Suppression de tâche");
        System.out.println(checks + " vérifications réussies.");
    }
}
