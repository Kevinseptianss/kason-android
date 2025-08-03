package com.kason.pos.admin.details;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.google.gson.internal.$Gson$Preconditions;
import com.kason.pos.R;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonDetails;
import com.kason.pos.json.JsonExpenses;
import com.kason.pos.json.JsonReadData;
import com.kason.pos.utility.KSFnc;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class ExpenseViewActivity extends AppCompatActivity {

    Gson gson;
    KSFnc ksFnc;
    ProgressDialog progressDialog;

    Button btnSaveEX;
    Button btnDeleteEX;
    EditText etNameEX;
    EditText etPriceEX;
    EditText etNoteEX;
    ImageView ivBackNP;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_view);

        final String sID = getIntent().getExtras().getString("com.kason.pos:sID");
        gson = new Gson();
        ksFnc = new KSFnc();

        btnSaveEX = findViewById(R.id.btnEditEX);
        btnDeleteEX = findViewById(R.id.btnDeleteEX);
        etNameEX = findViewById(R.id.etNameEX);
        etPriceEX = findViewById(R.id.etPriceEX);
        etNoteEX = findViewById(R.id.etNoteEX);
        ivBackNP = findViewById(R.id.ivBackNP);

        ivBackNP.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        Calendar c = Calendar.getInstance();
        final int iDay = c.get(Calendar.DAY_OF_MONTH);
        final int iMonth = c.get(Calendar.MONTH);
        final int iYear = c.get(Calendar.YEAR);

        final Button btnDate = findViewById(R.id.btnDateEX);

        btnDate.setText(iYear + "-" + (iMonth + 1) + "-" + iDay);

        btnDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                DatePickerDialog dpd = new DatePickerDialog(ExpenseViewActivity.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        btnDate.setText(year + "-" + (month + 1) + "-" + dayOfMonth);
                    }
                }, iYear, iMonth, iDay);
                dpd.show();
            }
        });

        JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "expenses.ks"), JsonDataArray.class);
        for (int i = 0; i < jsonDataArray.data.length; i++) {
            JsonExpenses jsonExpenses = gson.fromJson(jsonDataArray.data[i], JsonExpenses.class);
            if (jsonExpenses.id.equals(sID)) {
                btnDate.setText(jsonExpenses.date);
                etNameEX.setText(jsonExpenses.name);
                etPriceEX.setText(String.valueOf(jsonExpenses.price));
                etNoteEX.setText(jsonExpenses.notes);
            }
        }

        btnSaveEX.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPDialog();
                JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "details.ks"), JsonDataArray.class);
                final JsonDetails jsonDetails = gson.fromJson(jsonDataArray.data[0], JsonDetails.class);
                StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                        new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                if (response.equals("success")) {
                                    GetDataAll();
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
                        params.put("state", "editexpenses");
                        params.put("email", jsonDetails.email);
                        params.put("password", jsonDetails.password);
                        params.put("ided", sID);
                        params.put("name", etNameEX.getText().toString());
                        params.put("price", etPriceEX.getText().toString());
                        params.put("notes", etNoteEX.getText().toString());
                        params.put("date", btnDate.getText().toString());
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

    public void GetDataAll() {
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
        this.progressDialog = new ProgressDialog(ExpenseViewActivity.this);
        progressDialog.setCancelable(false);
        progressDialog.setMessage("Please wait!");
        progressDialog.show();
    }
}