package dika_dandika.mobprog.todolist;

import android.app.ProgressDialog;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import dika_dandika.mobprog.todolist.model.Todo;

public class EditTodoActivity extends AppCompatActivity {

    private EditText etTitle, etDescription;
    private CheckBox cbCompleted;
    private Button btnSave, btnCancel;

    private Todo currentTodo;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_todo);

        etTitle = findViewById(R.id.et_todo_title);
        etDescription = findViewById(R.id.et_todo_description);
        cbCompleted = findViewById(R.id.cb_todo_completed);
        btnSave = findViewById(R.id.btn_save_todo);
        btnCancel = findViewById(R.id.btn_cancel_todo);

        currentTodo = (Todo) getIntent().getSerializableExtra("todo");

        if (currentTodo != null) {
            etTitle.setText(currentTodo.title);
            etDescription.setText(currentTodo.description);
            cbCompleted.setChecked(currentTodo.isCompleted);
        } else {
            cbCompleted.setVisibility(View.GONE);
        }

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String title = etTitle.getText().toString();
                String description = etDescription.getText().toString();
                boolean isCompleted = cbCompleted.isChecked();

                new SaveTodoTask(title, description, isCompleted).execute();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private class SaveTodoTask extends AsyncTask<Void, Void, Boolean> {
        private final String title;
        private final String description;
        private final boolean isCompleted;
        private ProgressDialog progressDialog;
        private Exception error;

        SaveTodoTask(String title, String description, boolean isCompleted) {
            this.title = title;
            this.description = description;
            this.isCompleted = isCompleted;
        }

        @Override
        protected void onPreExecute() {
            progressDialog = ProgressDialog.show(EditTodoActivity.this, "Saving", "Please wait...", true);
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            try {
                String token = getSharedPreferences("auth", MODE_PRIVATE).getString("token", null);
                URL url;
                String method;

                if (currentTodo != null) {
                    url = new URL("https://todo.xynapse.cloud/api/todos/" + currentTodo.id);
                    method = "PUT";
                } else {
                    url = new URL("https://todo.xynapse.cloud/api/todos");
                    method = "POST";
                }

                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod(method);
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Authorization", "Bearer " + token);

                JSONObject body = new JSONObject();
                body.put("title", title);
                body.put("description", description);
                body.put("is_completed", isCompleted ? 1 : 0);

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body.toString().getBytes(StandardCharsets.UTF_8));
                }

                int responseCode = conn.getResponseCode();
                return responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED;
            } catch (Exception e) {
                error = e;
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            progressDialog.dismiss();
            if (success) {
                Toast.makeText(EditTodoActivity.this, "Todo saved successfully", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                String msg = "Failed to save todo.";
                if (error != null) {
                    msg += " Error: " + error.getMessage();
                }
                Toast.makeText(EditTodoActivity.this, msg, Toast.LENGTH_LONG).show();
            }
        }
    }
}
