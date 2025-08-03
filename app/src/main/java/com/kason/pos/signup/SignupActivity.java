package com.kason.pos.signup;

import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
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
import com.kason.pos.R;
import com.kason.pos.json.JsonSignupData;
import com.kason.pos.json.JsonStoreInfo;
import com.kason.pos.login.LoginActivity;
import com.kason.pos.utility.KSFnc;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class SignupActivity extends AppCompatActivity {
    ProgressDialog pd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        final KSFnc ksFnc = new KSFnc();
        final Gson gson = new Gson();

        TextView tvClose = findViewById(R.id.tvClose);

        pd = new ProgressDialog(SignupActivity.this);

        final EditText etStoreName = findViewById(R.id.etStoreNameSU);
        final EditText etEmail = findViewById(R.id.etEmailSU);
        final EditText etPhone = findViewById(R.id.etPhoneNumberSU);
        final EditText etProvince = findViewById(R.id.etProviceSU);
        final EditText etCity = findViewById(R.id.etCitySU);
        final EditText etAddress = findViewById(R.id.etAddressSU);
        final EditText etZip = findViewById(R.id.etZipSU);
        final EditText etPassword = findViewById(R.id.etPasswordSU);
        final EditText etPasswordConf = findViewById(R.id.etPasswordConfirmSU);

        Button btnSignup = findViewById(R.id.btnSignup);

        tvClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pd.setMessage("Please Wait....");
                pd.show();

                if (!etPassword.getText().toString().equals(etPasswordConf.getText().toString())) {
                    Toast.makeText(getApplicationContext(), "Password didn't match!", Toast.LENGTH_LONG).show();
                    pd.hide();
                    return;
                }
                if (etStoreName.getText().toString().isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Fill Store Name", Toast.LENGTH_LONG).show();
                    pd.hide();
                    return;
                }
                if (etEmail.getText().toString().isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Fill E-Mail!", Toast.LENGTH_LONG).show();
                    pd.hide();
                    return;
                }
                if (etPhone.getText().toString().isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Fill Phone Number", Toast.LENGTH_LONG).show();
                    pd.hide();
                    return;
                }

                if (etStoreName.getText().toString().length() < 3) {
                    Toast.makeText(getApplicationContext(), "Fill Store Name", Toast.LENGTH_LONG).show();
                    pd.hide();
                    return;
                }
                if (!etEmail.getText().toString().contains("@")) {
                    Toast.makeText(getApplicationContext(), "Please fill proper email!", Toast.LENGTH_LONG).show();
                    pd.hide();
                    return;
                }
                if (etPhone.getText().toString().length() < 10) {
                    Toast.makeText(getApplicationContext(), "Please fill proper Phone Number", Toast.LENGTH_LONG).show();
                    pd.hide();
                    return;
                }
                if (etPhone.getText().toString().length() > 12) {
                    Toast.makeText(getApplicationContext(), "Please fill proper Phone Number", Toast.LENGTH_LONG).show();
                    pd.hide();
                    return;
                }
                Random r = new Random();
                int iOtp = r.nextInt(9999 - 1000) + 1000;
                JsonSignupData jsonSignupData = new JsonSignupData(
                        etEmail.getText().toString(),
                        etPassword.getText().toString(),
                        "free",
                        "0000-00-00",
                        etStoreName.getText().toString(),
                        "Indonesia",
                        etCity.getText().toString(),
                        etProvince.getText().toString(),
                        etAddress.getText().toString(),
                        etZip.getText().toString(),
                        etPhone.getText().toString(),
                        0,
                        0,
                        0,
                        "Terima Kasih, Datang Kembali",
                        "",
                        iOtp
                        );

                ksFnc.WriteFile(getApplicationContext(), "signupdata.ks", gson.toJson(jsonSignupData));
                StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                        new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                if (response.equals("success")) {
                                    Intent intent = new Intent(getApplicationContext(), EmailOtpActivity.class);
                                    startActivity(intent);
                                    finish();
                                } else {
                                    pd.dismiss();
                                    Toast.makeText(getApplicationContext(), response, Toast.LENGTH_LONG).show();
                                }
                            }
                        }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        pd.setMessage(error.getMessage());
                    }
                }) {
                    @Override
                    protected Map<String, String> getParams() {
                        Map<String, String> params = new HashMap<>();
                        params.put("state", "sendotp");
                        params.put("recipient", etEmail.getText().toString());
                        params.put("otp", String.valueOf(iOtp));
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