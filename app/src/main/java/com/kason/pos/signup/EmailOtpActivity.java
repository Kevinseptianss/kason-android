package com.kason.pos.signup;

import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.kason.pos.MainActivity;
import com.kason.pos.R;
import com.kason.pos.json.JsonSignupData;
import com.kason.pos.login.LoginActivity;
import com.kason.pos.utility.KSFnc;

import java.util.HashMap;
import java.util.Map;

public class EmailOtpActivity extends AppCompatActivity {

    ProgressDialog pd;
    EditText etOTP;
    Button btnConfirm;
    JsonSignupData jsonSignupData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_email_otp);
        Gson gson = new Gson();
        KSFnc ksFnc = new KSFnc();
        jsonSignupData = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "signupdata.ks"), JsonSignupData.class);
        final String sOTP = String.valueOf(jsonSignupData.emailotp);
        String sEmail = jsonSignupData.email;
        etOTP = findViewById(R.id.etOTP);
        TextView tvEmail = findViewById(R.id.tvEmail);
        btnConfirm = findViewById(R.id.btnConfirm);

        tvEmail.setText(sEmail);

        etOTP.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (etOTP.getText().toString().equals(sOTP)) {
                    btnConfirm.setEnabled(true);
                } else {
                    btnConfirm.setEnabled(false);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        btnConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                        new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                if (response.equals("success")) {
                                    ksFnc.DeleteFile(getApplicationContext(), "signupdata.ks");
                                    Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
                                    intent.putExtra("com.kason.id.announcer", "Daftar akun baru sukses silahkan login");
                                    startActivity(intent);
                                    finish();
                                }
                                if (response.equals("failed")) {
                                    pd.dismiss();
                                    Toast.makeText(getApplicationContext(), "Maaf tidak boisa mendaftarkan email kamu hubungi 087831100001", Toast.LENGTH_LONG).show();
                                } else {
                                    pd.dismiss();
                                    Toast.makeText(getApplicationContext(), response, Toast.LENGTH_LONG).show();
                                }
                            }
                        }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(getApplicationContext(), error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }) {
                    @Override
                    protected Map<String, String> getParams() {
                        Map<String, String> params = new HashMap<>();
                        params.put("state", "signupnewuser");
                        params.put("email", jsonSignupData.email);
                        params.put("password", jsonSignupData.password);
                        params.put("status", jsonSignupData.status);
                        params.put("exp", jsonSignupData.exp);
                        params.put("shopname", jsonSignupData.shopname);
                        params.put("shopstate", jsonSignupData.shopstate);
                        params.put("shopcity", jsonSignupData.shopcity);
                        params.put("shopprovince", jsonSignupData.shopprovince);
                        params.put("shopaddress", jsonSignupData.shopaddress);
                        params.put("shopzipcode", jsonSignupData.shopzipcode);
                        params.put("shopphone", jsonSignupData.shopphone);
                        params.put("shoptax", String.valueOf(jsonSignupData.shoptax));
                        params.put("shoptaxonline", String.valueOf(jsonSignupData.shoptaxonline));
                        params.put("shopservice", String.valueOf(jsonSignupData.shopservice));
                        params.put("shopnote", jsonSignupData.shopnote);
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
                        Toast.makeText(getApplicationContext(), "Tidak ada koneksi internet", Toast.LENGTH_LONG).show();
                    }
                });
                Volley.newRequestQueue(getApplicationContext()).add(request);
            }
        });
    }
}