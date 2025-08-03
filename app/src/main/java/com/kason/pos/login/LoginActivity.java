package com.kason.pos.login;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.admin.DashboardActivity;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonPostState;
import com.kason.pos.json.JsonPostStateEmail;
import com.kason.pos.json.JsonReadData;
import com.kason.pos.json.JsonSetting;
import com.kason.pos.json.JsonUserInfo;
import com.kason.pos.json.JsonDetails;
import com.kason.pos.setup.SetupSelectDevice;
import com.kason.pos.signup.SignupActivity;
import com.kason.pos.utility.KSFnc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {
    Button btnLogin;
    EditText etUsername, etPassword;
    TextView tvSignUp;
    TextView tvAnnouncer;
    ProgressDialog progressDialog;
    ImageView btnVisible;
    String passVisible;
    KSFnc ksFnc;
    Gson gson;
    public static final int REQUEST_ID_MULTIPLE_PERMISSIONS = 1;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ksFnc = new KSFnc();
        gson = new Gson();
        ksFnc.loadLang(getApplicationContext());
        setContentView(R.layout.activity_login);
        passVisible = "0";

        btnLogin = (Button) findViewById(R.id.btnLogin);
        btnVisible = (ImageView) findViewById(R.id.btnVisible);
        tvSignUp = findViewById(R.id.tvSignup);
        tvAnnouncer = findViewById(R.id.tvAnnouncer);

        Intent intent = getIntent();
        String sEmail = intent.getStringExtra("com.kason.id.email");
        String sAnnouncer = intent.getStringExtra("com.kason.id.announcer");
        try {
            if (!sAnnouncer.isEmpty()) {
                tvAnnouncer.setText(sAnnouncer);
                tvAnnouncer.setVisibility(View.VISIBLE);
                tvAnnouncer.setTextColor(Color.GREEN);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }



        etUsername = (EditText) findViewById(R.id.etUsername);
        etPassword = (EditText) findViewById(R.id.etPassword);
        etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        final TextView tvLanguage = findViewById(R.id.tvlanguage);

//        try {
//            if (!sEmail.isEmpty()) {
//                etUsername.setText(sEmail);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }


        tvSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
                startActivity(intent);
            }
        });

        tvLanguage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                KSFnc ksFnc = new KSFnc();
                if (tvLanguage.getText().toString().equals("English")) {
                    ksFnc.saveLanguage(getApplicationContext(), "in");
                    recreate();
                }

                if (tvLanguage.getText().toString().equals("Indonesia")) {
                    ksFnc.saveLanguage(getApplicationContext(), "en");
                    recreate();
                }
            }
        });


        SharedPreferences pref = getSharedPreferences("Setting", MODE_PRIVATE);
        String slanguage = pref.getString("Lang", "");

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
            if (!checkAndRequestPermissions()) {
                finish();
                System.exit(0);
            } else {
                try {
                    hideKeyboardFrom();
                    showPDialog();
                    checkLogin(etUsername.getText().toString(), etPassword.getText().toString());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            }
        });

        btnVisible.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (passVisible.equals("0")) {
                    btnVisible.setImageResource(R.drawable.ic_visible_y);
                    etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PERSON_NAME);
                    passVisible = "1";
                } else {
                    btnVisible.setImageResource(R.drawable.ic_visible_n);
                    etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    passVisible = "0";
                }
            }
        });

        if (checkAndRequestPermissions()) { }

        if (ksFnc.CheckFile(getApplicationContext(), "details.ks")) {
            JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "details.ks"), JsonDataArray.class);
            JsonDetails jsonDetails = gson.fromJson(jsonDataArray.data[0], JsonDetails.class);
            if (jsonDetails.position.equals("cashier")) {
                intent = new Intent(LoginActivity.this, SetupSelectDevice.class);
                startActivity(intent);
                finish();
            } else {
                intent = new Intent(LoginActivity.this, DashboardActivity.class);
                startActivity(intent);
                finish();
            }
        }


    }

    public void showPDialog() {
        this.progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
        progressDialog.setTitle("Please Wait");
        progressDialog.setMessage("Login in to your account...");
        progressDialog.show();
    }

    private void checkLogin(final String sEmail, final String sPassword) {
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        if (response.equals("exist")) {
                            getdataall(sEmail, sPassword);
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(getApplicationContext(), error.getMessage(), Toast.LENGTH_SHORT).show();
                progressDialog.dismiss();
            }
        }) {
            @Override
            protected Map<String, String> getParams()  {
                Map<String,String> params = new HashMap<>();
                params.put("state", "checklogin");
                params.put("email", sEmail);
                params.put("password", sPassword);
                return params;
            }
        };
        request.setRetryPolicy(new RetryPolicy() {
            @Override
            public int getCurrentTimeout() {
                return 30000;
            }

            @Override
            public int getCurrentRetryCount() {
                return 30000;
            }

            @Override
            public void retry(VolleyError error) throws VolleyError {

            }
        });
        Volley.newRequestQueue(this).add(request);
    }

    private void getdataall(final String sEmail, final String sPassword) {
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        JsonReadData jsonReadData = gson.fromJson(response, JsonReadData.class);
                        JsonDataArray jsonDataArray = new JsonDataArray(jsonReadData.transactions);
                        ksFnc.WriteFile(getApplicationContext(),"transactions.ks", gson.toJson(jsonDataArray));
                        jsonDataArray = new JsonDataArray(jsonReadData.items);
                        ksFnc.WriteFile(getApplicationContext(),"items.ks", gson.toJson(jsonDataArray));
                        jsonDataArray = new JsonDataArray(jsonReadData.details);
                        ksFnc.WriteFile(getApplicationContext(),"details.ks", gson.toJson(jsonDataArray));
                        jsonDataArray = new JsonDataArray(jsonReadData.stocks);
                        ksFnc.WriteFile(getApplicationContext(),"stocks.ks", gson.toJson(jsonDataArray));
                        jsonDataArray = new JsonDataArray(jsonReadData.staffs);
                        ksFnc.WriteFile(getApplicationContext(),"staffs.ks", gson.toJson(jsonDataArray));
                        jsonDataArray = new JsonDataArray(jsonReadData.expenses);
                        ksFnc.WriteFile(getApplicationContext(),"expenses.ks", gson.toJson(jsonDataArray));
                        progressDialog.dismiss();
                        JsonDataArray jsonDataArray2 = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "details.ks"), JsonDataArray.class);
                        JsonDetails jsonDetails = gson.fromJson(jsonDataArray2.data[0], JsonDetails.class);
                        if (jsonDetails.position.contains("cashier")) {
                            Intent intent = new Intent(LoginActivity.this, SetupSelectDevice.class);
                            startActivity(intent);
                            finish();
                        } else {
                            Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                            startActivity(intent);
                            finish();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                progressDialog.dismiss();
            }
        }) {
            @Override
            protected Map<String, String> getParams()  {
                Map<String,String> params = new HashMap<>();
                params.put("state", "getdataall");
                params.put("email", sEmail);
                params.put("password", sPassword);
                return params;
            }
        };
        request.setRetryPolicy(new RetryPolicy() {
            @Override
            public int getCurrentTimeout() {
                return 30000;
            }

            @Override
            public int getCurrentRetryCount() {
                return 30000;
            }

            @Override
            public void retry(VolleyError error) throws VolleyError {

            }
        });
        Volley.newRequestQueue(this).add(request);
    }


//    --------------------------------------OLD--------------------------------------------------------------------------------

    public  boolean checkAndRequestPermissions() {
        int permitInternet = ContextCompat.checkSelfPermission(this, Manifest.permission.INTERNET);
        int permitBluetooth = ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH);
        int permitCamera = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA);
        int permitStorage = ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE);

        List<String> listPermissionsNeeded = new ArrayList<>();
        if (permitInternet != PackageManager.PERMISSION_GRANTED) {
            listPermissionsNeeded.add(Manifest.permission.INTERNET);
        }
        if (permitBluetooth != PackageManager.PERMISSION_GRANTED) {
            listPermissionsNeeded.add(Manifest.permission.BLUETOOTH);
        }
        if (permitCamera != PackageManager.PERMISSION_GRANTED) {
            listPermissionsNeeded.add(Manifest.permission.CAMERA);
        }
        if (permitStorage != PackageManager.PERMISSION_GRANTED) {
            listPermissionsNeeded.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }
        if (!listPermissionsNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(this, listPermissionsNeeded.toArray(new String[listPermissionsNeeded.size()]),REQUEST_ID_MULTIPLE_PERMISSIONS);
            return false;
        }
        return true;
    }

    public void hideKeyboardFrom() {
        try {
            View view = this.getCurrentFocus();
            if (view != null) {
                InputMethodManager imm = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
