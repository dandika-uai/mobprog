package dika_dandika.mobprog.todolist;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Serializable;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

import dika_dandika.mobprog.todolist.adapter.TodoAdapter;
import dika_dandika.mobprog.todolist.model.Helper;
import dika_dandika.mobprog.todolist.model.Todo;

public class HomeActivity extends AppCompatActivity implements TodoAdapter.OnItemInteractionListener {

    private static final int EDIT_TODO_REQUEST = 1;

    private RecyclerView rv;
    private final ArrayList<Todo> todoListData = new ArrayList<>();
    private TodoAdapter adapter;
    private Button btnLogout;
    private FloatingActionButton fabAddTodo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.home), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        rv = findViewById(R.id.rvTodos);
        btnLogout = findViewById(R.id.btnLogout);
        fabAddTodo = findViewById(R.id.fab_add_todo);

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TodoAdapter(todoListData, this);
        rv.setAdapter(adapter);

        new FetchTodosTask().execute();

        btnLogout.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                new AsyncTaskRunnerLogout().execute();
            }
        });

        fabAddTodo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, EditTodoActivity.class);
                startActivityForResult(intent, EDIT_TODO_REQUEST);
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == EDIT_TODO_REQUEST && resultCode == RESULT_OK) {
            refreshTodoList();
        }
    }

    @Override
    public void onEditClicked(Todo todo) {
        Intent intent = new Intent(this, EditTodoActivity.class);
        intent.putExtra("todo", (Serializable) todo);
        startActivityForResult(intent, EDIT_TODO_REQUEST);
    }

    @Override
    public void onDeleteClicked(Todo todo) {
        new DeleteTodoTask(todo).execute();
    }

    @Override
    public void onToggleStatusClicked(Todo todo) {
        new ToggleTodoStatusTask(todo).execute();
    }

    private void refreshTodoList() {
        new FetchTodosTask().execute();
    }

    private class FetchTodosTask extends AsyncTask<Void, Void, Boolean> {
        ProgressDialog progressDialog;
        Exception error;
        int code;
        String raw;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            progressDialog = new ProgressDialog(HomeActivity.this);
            progressDialog.setMessage("Please Wait");
            progressDialog.setCancelable(false);
            progressDialog.show();
        }

        @Override
        protected void onPostExecute(Boolean ok) {
            progressDialog.dismiss();
            if (ok) {
                adapter.notifyDataSetChanged();
            } else {
                String msg = (error != null) ? error.getMessage()
                        : ("Failed to load todos (code " + code + ")");
                Toast.makeText(HomeActivity.this, msg, Toast.LENGTH_LONG).show();
                Log.e("API_ERROR", "Load todos failed: " + msg);
            }
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            HttpURLConnection conn = null;
            try {
                String token = getSharedPreferences("auth", MODE_PRIVATE)
                        .getString("token", null);

                conn = (HttpURLConnection) new URL("https://todo.xynapse.cloud/api/todos").openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(15000);
                conn.setRequestProperty("Accept", "application/json");
                if (token != null) {
                    conn.setRequestProperty("Authorization", "Bearer " + token);
                }

                code = conn.getResponseCode();
                InputStream is = (code >= 200 && code < 300) ?
                        conn.getInputStream() : conn.getErrorStream();

                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                }
                raw = sb.toString();

                Log.d("API_DEBUG", "Todos code: " + code);
                Log.d("API_DEBUG", "Todos body: " + raw);

                if (code >= 200 && code < 300) {
                    JSONObject root = new JSONObject(raw);
                    JSONArray datas = root.optJSONArray("data");
                    if (datas != null) {
                        todoListData.clear();
                        for (int i = 0; i < datas.length(); i++) {
                            JSONObject o = datas.getJSONObject(i);
                            int id = o.optInt("id");
                            int userId = o.optInt("user_id");
                            String title = o.optString("title", "");
                            String desc = o.optString("description", "");
                            boolean done = o.optBoolean("is_completed", false);

                            todoListData.add(new Todo(id, userId, title, desc, done));
                        }
                        Log.d("API_DEBUG", "Length todoListData: " + todoListData.size());
                        return true;
                    }
                }
                return false;

            } catch (Exception e) {
                error = e;
                return false;
            } finally {
                if (conn != null) conn.disconnect();
            }
        }
    }

    private class AsyncTaskRunnerLogout extends AsyncTask<Void, Void, Boolean> {
        ProgressDialog progressDialog;

        @Override
        protected void onPreExecute() {
            progressDialog = new ProgressDialog(HomeActivity.this);
            progressDialog.setMessage("Please Wait");
            progressDialog.setCancelable(false);
            progressDialog.show();
        }

        @Override
        protected void onPostExecute(Boolean isSuccess) {
            progressDialog.dismiss();
            if (!isSuccess) {
                Toast.makeText(HomeActivity.this, "Error: Logout failed", Toast.LENGTH_SHORT).show();
            } else {
                getSharedPreferences("auth", MODE_PRIVATE).edit().putString("token", null).apply();
                finish();
            }
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            Helper r = new Helper();
            HttpURLConnection conn = null;
            try {
                String token = getSharedPreferences("auth", MODE_PRIVATE)
                        .getString("token", null);

                conn = (HttpURLConnection) new URL("https://todo.xynapse.cloud/api/auth/logout").openConnection();
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(15000);
                conn.setRequestProperty("Authorization", "Bearer " + token);
                conn.setDoOutput(true);

                int status = conn.getResponseCode();
                Log.d("API_DEBUG", "Response code: " + status);
                return status == HttpURLConnection.HTTP_OK;
            } catch (Exception e) {
                r.error = e;
            } finally {
                if (conn != null) conn.disconnect();
            }
            return false;
        }
    }

    private class DeleteTodoTask extends AsyncTask<Void, Void, Boolean> {
        private final Todo todo;
        private ProgressDialog progressDialog;
        private Exception error;

        DeleteTodoTask(Todo todo) {
            this.todo = todo;
        }

        @Override
        protected void onPreExecute() {
            progressDialog = ProgressDialog.show(HomeActivity.this, "Deleting", "Please wait...", true);
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            try {
                String token = getSharedPreferences("auth", MODE_PRIVATE).getString("token", null);
                URL url = new URL("https://todo.xynapse.cloud/api/todos/" + todo.id);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("DELETE");
                conn.setRequestProperty("Authorization", "Bearer " + token);

                int responseCode = conn.getResponseCode();
                return responseCode == HttpURLConnection.HTTP_NO_CONTENT || responseCode == HttpURLConnection.HTTP_OK;
            } catch (Exception e) {
                error = e;
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            progressDialog.dismiss();
            if (success) {
                Toast.makeText(HomeActivity.this, "Todo deleted successfully", Toast.LENGTH_SHORT).show();
                refreshTodoList();
            } else {
                String msg = "Failed to delete todo.";
                if (error != null) {
                    msg += " Error: " + error.getMessage();
                }
                Toast.makeText(HomeActivity.this, msg, Toast.LENGTH_LONG).show();
            }
        }
    }

    private class ToggleTodoStatusTask extends AsyncTask<Void, Void, Boolean> {
        private final Todo todo;
        private ProgressDialog progressDialog;
        private Exception error;

        ToggleTodoStatusTask(Todo todo) {
            this.todo = todo;
        }

        @Override
        protected void onPreExecute() {
            progressDialog = ProgressDialog.show(HomeActivity.this, "Updating", "Please wait...", true);
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            try {
                String urlEndpoint = "https://todo.xynapse.cloud/api/todos/" + todo.id + "/mark-complete";
                if (todo.isCompleted){
                    urlEndpoint = "https://todo.xynapse.cloud/api/todos/" + todo.id + "/mark-incomplete";
                }

                String token = getSharedPreferences("auth", MODE_PRIVATE).getString("token", null);
                URL url = new URL(urlEndpoint);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Authorization", "Bearer " + token);

                int responseCode = conn.getResponseCode();
                return responseCode == HttpURLConnection.HTTP_OK;
            } catch (Exception e) {
                error = e;
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            progressDialog.dismiss();
            if (success) {
                Toast.makeText(HomeActivity.this, "Todo status updated", Toast.LENGTH_SHORT).show();
                refreshTodoList();
            } else {
                String msg = "Failed to update todo status.";
                if (error != null) {
                    msg += " Error: " + error.getMessage();
                }
                Toast.makeText(HomeActivity.this, msg, Toast.LENGTH_LONG).show();
            }
        }
    }
}
