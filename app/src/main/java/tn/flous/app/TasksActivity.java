package tn.flous.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

public class TasksActivity extends Activity {
    private final Session data = Session.DATA;
    private ListView list;
    private EditText taskInput;
    private ArrayAdapter<Session.Task> adapter;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);
        taskInput = findViewById(R.id.taskInput);
        list = findViewById(R.id.taskList);
        TextView title = findViewById(R.id.tasksTitle);
        String receivedTitle = getIntent().getStringExtra("titre");
        if (receivedTitle != null) title.setText(receivedTitle);
        adapter = new ArrayAdapter<>(this, R.layout.row_task, R.id.taskRowText, data.tasks);
        list.setAdapter(adapter);
        list.setEmptyView(findViewById(R.id.emptyTasks));
        list.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        findViewById(R.id.addTask).setOnClickListener(v -> {
            try {
                data.addTask(taskInput.getText().toString());
                taskInput.setText("");
                refresh();
                Toast.makeText(this, "Tâche ajoutée", Toast.LENGTH_SHORT).show();
            } catch (IllegalArgumentException ex) { taskInput.setError(ex.getMessage()); }
        });
        list.setOnItemClickListener((parent, view, position, id) -> {
            Session.Task task = adapter.getItem(position);
            if (task != null) task.done = list.isItemChecked(position);
        });
        list.setOnItemLongClickListener((parent, view, position, id) -> {
            Session.Task task = adapter.getItem(position);
            if (task != null) new AlertDialog.Builder(this)
                .setTitle("Supprimer la tâche ?")
                .setMessage(task.name)
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    data.tasks.remove(task);
                    refresh();
                    Toast.makeText(this, "Tâche supprimée", Toast.LENGTH_SHORT).show();
                }).show();
            return true;
        });
    }
    @Override protected void onResume() { super.onResume(); refresh(); }
    private void refresh() {
        list.clearChoices();
        adapter.notifyDataSetChanged();
        for (int i = 0; i < data.tasks.size(); i++) list.setItemChecked(i, data.tasks.get(i).done);
    }
}
