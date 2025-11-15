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

public class RegisterActivity extends AppCompatActivity {

    EditText etUsername, etPassword;
    Button btnRegister;
    TextView tvLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etUsername = findViewById(R.id.username);
        etPassword = findViewById(R.id.password);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);

        btnRegister.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                boolean isFailedValidation = false;
                if (etUsername.getText().toString().trim().length() < 3) {
                    etUsername.setError("Minimal 3 karakter");
                    isFailedValidation = true;
                }

                if (etPassword.getText().toString().trim().length() < 6) {
                    etPassword.setError("Minimal 6 karakter");
                    isFailedValidation = true;
                }

                if (!isFailedValidation) {
                    AsyncTaskRunnerRegister runner = new AsyncTaskRunnerRegister(etUsername.getText().toString().trim(),
                            etPassword.getText().toString().trim());
                    runner.execute();
                }
            }
        });

        tvLogin.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                finish();
            }
        });
    }

    private class AsyncTaskRunnerRegister extends AsyncTask<Void,Void, Boolean> {
        ProgressDialog progressDialog;
        String username, password;

        public AsyncTaskRunnerRegister(String u, String p) {
            this.username = u;
            this.password = p;
        }

        @Override
        protected void onPreExecute(){
            progressDialog = new ProgressDialog(RegisterActivity.this);
            progressDialog.setMessage("Please Wait");
            progressDialog.setCancelable(false);
            progressDialog.show();
        }

        @Override
        protected void onPostExecute(Boolean isSuccess){
            progressDialog.dismiss();
            if (!isSuccess) {
                Toast.makeText(RegisterActivity.this, "Error: Register Failed", Toast.LENGTH_SHORT).show();
                return;
            } else {
                Toast.makeText(RegisterActivity.this, "Register Success", Toast.LENGTH_SHORT).show();
                finish();
            }
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            boolean isSuccess;
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL("https://todo.xynapse.cloud/api/auth/register ").openConnection();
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

                int code = conn.getResponseCode();
                InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();

                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                    String line; while ((line = br.readLine()) != null) sb.append(line);
                }
                String raw = sb.toString();

                Log.d("API_DEBUG", "Response code: " + code);
                Log.d("API_DEBUG", "Response raw: " + raw);

                isSuccess = (code == HttpURLConnection.HTTP_OK ) || (code == HttpURLConnection.HTTP_CREATED);
            } catch (Exception e) {
                Log.d("API_DEBUG","Exception error: ",e);
                isSuccess = false;
            } finally {
                if (conn != null) conn.disconnect();
            }
            return isSuccess;
        }
    }
}