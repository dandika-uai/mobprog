package dika_dandika.mobprog.todolist;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import dika_dandika.mobprog.todolist.model.Helper;

public class MainActivity extends AppCompatActivity {

    EditText etUsername, etPassword;
    Button btnLogin;
    TextView tvRegister;

    @Override
    protected void onResume() {
        super.onResume();

        etUsername.setText("");
        etPassword.setText("");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etUsername = findViewById(R.id.username);
        etPassword = findViewById(R.id.password);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        btnLogin.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                AsyncTaskRunnerLogin runner = new AsyncTaskRunnerLogin(etUsername.getText().toString().trim(),
                        etPassword.getText().toString().trim());
                runner.execute();
            }
        });

        tvRegister.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                Intent i = new Intent(MainActivity.this, RegisterActivity.class);
                startActivity(i);
            }
        });
    }

    private class AsyncTaskRunnerLogin extends AsyncTask<Void,Void, Helper> {
        ProgressDialog progressDialog;
        String text, username, password;

        public AsyncTaskRunnerLogin(String u, String p) {
            this.username = u;
            this.password = p;
        }

        @Override
        protected void onPreExecute(){
            progressDialog = new ProgressDialog(MainActivity.this);
            progressDialog.setMessage("Please Wait");
            progressDialog.setCancelable(false);
            progressDialog.show();
        }

        @Override
        protected void onPostExecute(Helper h){
            progressDialog.dismiss();
            if (h.error != null) {
                Toast.makeText(MainActivity.this, "Error: "+ h.error.getMessage(), Toast.LENGTH_SHORT).show();
                return;
            }

            if (h.code == 200 && h.body != null) {
                String token = h.body.optString("token", "");
                if (token.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Login gagal", Toast.LENGTH_SHORT).show();
                } else {
                    getSharedPreferences("auth", MODE_PRIVATE).edit().putString("token", token).apply();
                    Toast.makeText(MainActivity.this, "Login success", Toast.LENGTH_SHORT).show();

                    Intent i = new Intent(MainActivity.this, HomeActivity.class);
                    i.putExtra("username", username);
                    startActivity(i);
                }
            } else {
                Toast.makeText(MainActivity.this, "Login gagal", Toast.LENGTH_SHORT).show();
            }
        }

        @Override
        protected Helper doInBackground(Void... voids) {
            Helper r = new Helper();
            HttpURLConnection conn = null;
            try {
                Log.d("API_DEBUG", "Request username + password: " + username + " | " + password);

                conn = (HttpURLConnection) new URL("https://todo.xynapse.cloud/api/auth/login").openConnection();
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(15000);
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setRequestProperty("Accept", "application/json");
                conn.setDoOutput(true);

                JSONObject body = new JSONObject();
                body.put("username", username);
                body.put("password", password);

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body.toString().getBytes(StandardCharsets.UTF_8));
                }

                r.code = conn.getResponseCode();
                InputStream is = (r.code >= 200 && r.code < 300) ? conn.getInputStream() : conn.getErrorStream();

                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                    String line; while ((line = br.readLine()) != null) sb.append(line);
                }
                r.raw = sb.toString();

                try { r.body = new JSONObject(r.raw); } catch (Exception ignore) {}

                Log.d("API_DEBUG", "Response code: " + r.code);
                Log.d("API_DEBUG", "Response body: " + r.body);
                Log.d("API_DEBUG", "Response raw: " + r.raw);
                Log.d("API_DEBUG","Response token: " + r.body.optString("token", null));

            } catch (Exception e) {
                r.error = e;
            } finally {
                if (conn != null) conn.disconnect();
            }
            return r;
        }
    }
}