package com.kason.pos.admin;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonPostTransaction;
import com.kason.pos.json.JsonReadData;
import com.kason.pos.json.JsonUserChild;
import com.kason.pos.json.JsonDetails;
import com.kason.pos.utility.KSFnc;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class DashboardAddNewUser extends AppCompatActivity {

    ProgressDialog progressDialog;
    Spinner spPosition;
    EditText etUsername;
    EditText etPassword;
    EditText etPIN;
    KSFnc ksFnc;
    Gson gson;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_new_user);
        spPosition = findViewById(R.id.spPosition);

        ksFnc = new KSFnc();
        gson = new Gson();

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this, R.array.user_position, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etPIN = findViewById(R.id.etPIN);
        spPosition.setAdapter(adapter);

        Toolbar toolbar = findViewById(R.id.tbUserNew);
        setSupportActionBar(toolbar);
        View view = toolbar.getChildAt(1);
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        Button btnSave = (Button) findViewById(R.id.btnSave);
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPDialog();
                final JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "details.ks"), JsonDataArray.class);
                final JsonDetails jsonDetails = gson.fromJson(jsonDataArray.data[0], JsonDetails.class);
                StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                        new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                try {
                                    if (response.equals("success")) {
                                        getDataAll();
                                    } else {
                                        progressDialog.dismiss();
                                        Toast.makeText(getApplicationContext(), response, Toast.LENGTH_LONG).show();
                                    }
                                } catch (Exception e) {
                                    progressDialog.dismiss();
                                    e.printStackTrace();
                                }
                            }
                        }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        progressDialog.dismiss();
                        Toast.makeText(getApplicationContext(), error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }) {
                    @Override
                    protected Map<String, String> getParams() throws AuthFailureError {
                        Map<String,String> params = new HashMap<>();
                        params.put("state", "inputuserchild");
                        params.put("email", jsonDetails.email);
                        params.put("password", jsonDetails.password);
                        params.put("parentid", jsonDetails.id);
                        params.put("username", etUsername.getText().toString());
                        params.put("passwordchild", etPassword.getText().toString());
                        params.put("pin", etPIN.getText().toString());
                        params.put("position", spPosition.getSelectedItem().toString().toLowerCase());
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
                Volley.newRequestQueue(getApplicationContext()).add(request);
            }
        });
    }

    public void getDataAll() {
        JsonDataArray jsonDataArrayy = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "details.ks"), JsonDataArray.class);
        final JsonDetails jsonDetails = gson.fromJson(jsonDataArrayy.data[0], JsonDetails.class);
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
                        finish();
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(getApplicationContext(), error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }) {
            @Override
            protected Map<String, String> getParams()  {
                Map<String,String> params = new HashMap<>();
                params.put("state", "getdataall");
                params.put("email", jsonDetails.email);
                params.put("password", jsonDetails.password);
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
        Volley.newRequestQueue(getApplicationContext()).add(request);

    }

    public void showPDialog() {
        this.progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
        progressDialog.setTitle("Please Wait");
        progressDialog.setMessage("Sending transaction!");
        progressDialog.show();
    }
}
