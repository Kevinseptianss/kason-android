package com.kason.pos.admin;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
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
import com.kason.pos.json.JsonPostState;
import com.kason.pos.json.JsonPostTransaction;
import com.kason.pos.json.JsonReadData;
import com.kason.pos.json.JsonStaffs;
import com.kason.pos.json.JsonUserChild;
import com.kason.pos.json.JsonUserInfo;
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

public class DashboardEditUser extends AppCompatActivity {

    ProgressDialog progressDialog;
    String sData;
    EditText etUsername;
    EditText etPassword;
    EditText etPIN;
    TextView tvPosition;
    Button btnSave;
    Button btnDelete;
    Gson gson;
    KSFnc ksFnc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard_edit_user);

        Bundle bundle = getIntent().getExtras();
        sData = bundle.getString("com.kason.pos:sName");

        ksFnc = new KSFnc();
        gson = new Gson();

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etPIN = findViewById(R.id.etPIN);
        tvPosition = findViewById(R.id.tvPosition);

        Toolbar toolbar = findViewById(R.id.tbUserEdit);
        setSupportActionBar(toolbar);
        View view = toolbar.getChildAt(1);
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "staffs.ks"), JsonDataArray.class);
        for (int i = 0; i < jsonDataArray.data.length; i++) {
            try {
                JsonStaffs jsonStaffs = gson.fromJson(jsonDataArray.data[i], JsonStaffs.class);
                if (jsonStaffs.username.equals(sData)) {
                    etUsername.setText(jsonStaffs.username);
                    etPassword.setText(jsonStaffs.password);
                    etPIN.setText(jsonStaffs.pin);
                    tvPosition.setText(jsonStaffs.position);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPDialog("Editing User");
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
                        params.put("state", "edituserchild");
                        params.put("email", jsonDetails.email);
                        params.put("password", jsonDetails.password);
                        params.put("username", etUsername.getText().toString());
                        params.put("passwordchild", etPassword.getText().toString());
                        params.put("pin", etPIN.getText().toString());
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

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switch (which){
                            case DialogInterface.BUTTON_POSITIVE:
                                showPDialog("Deleting your item!");
                                try {

                                    Gson gson = new Gson();
                                    JsonPostTransaction jsonPostTransaction;
                                    JsonDetails jsonUserInfo = gson.fromJson(LoadFile("dat1.ks"), JsonDetails.class);
                                    jsonPostTransaction = new JsonPostTransaction("deleteuserchild", jsonUserInfo.email, jsonUserInfo.password, jsonUserInfo.id, etUsername.getText().toString());

                                    String JsonEnc2 = gson.toJson(jsonPostTransaction);
                                    EditUserChild(JsonEnc2);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                break;

                            case DialogInterface.BUTTON_NEGATIVE:
                                break;
                        }
                    }
                };

                AlertDialog.Builder builder = new AlertDialog.Builder(v.getContext());
                builder.setMessage("Are you sure want delete this user?")
                        .setPositiveButton("Yes", dialogClickListener)
                        .setNegativeButton("No", dialogClickListener).show();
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

    public void EditUserChild(final String sData) {
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            if (response.equals("success")) {

                                Gson gson = new Gson();
                                JsonUserInfo jsonUserInfo = gson.fromJson(sData, JsonUserInfo.class);
                                JsonPostState jsonPostState;
                                jsonPostState = new JsonPostState("getcashieremail", jsonUserInfo.username, jsonUserInfo.password, jsonUserInfo.parentid);
                                String JsonEnc2 = gson.toJson(jsonPostState);
                                GetCashier(JsonEnc2);
                            } else {
                                progressDialog.dismiss();
                                Toast.makeText(getApplicationContext(), response, Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(getApplicationContext(), error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String,String> params = new HashMap<>();
                params.put("dat", sData);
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

    public void GetCashier(final String sData) {
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            WriteFile("customer.ks",response);
                            progressDialog.dismiss();
                            finish();
                        } catch (Exception e) {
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
                params.put("dat", sData);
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

    public void showPDialog(String sMessage) {
        this.progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
        progressDialog.setTitle("Please Wait");
        progressDialog.setMessage(sMessage);
        progressDialog.show();
    }

    public String LoadFile(String sFileName) {
        FileInputStream fis = null;
        String sData = "";
        try {
            fis = openFileInput(sFileName);
            InputStreamReader isr = new InputStreamReader(fis);
            BufferedReader br = new BufferedReader(isr);
            StringBuilder sb = new StringBuilder();
            String text;

            while ((text = br.readLine()) != null) {
                sb.append(text).append("\n");
            }

            sData = sb.toString();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return sData;
    }

    public void WriteFile(String sFileName,String sData) {
        File filee = getFileStreamPath(sFileName);
        if (filee.exists()) {
            File dir = getFilesDir();
            File file = new File(dir, sFileName);
            boolean deleted = file.delete();
        }

        FileOutputStream fos = null;
        try {
            fos = openFileOutput(sFileName, Context.MODE_PRIVATE);
            fos.write(sData.getBytes());
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
