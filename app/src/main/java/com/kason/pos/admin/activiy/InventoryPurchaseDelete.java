package com.kason.pos.admin.activiy;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.View;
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
import com.kason.pos.R;
import com.kason.pos.json.JsonPostStateEmail;
import com.kason.pos.json.JsonPostTransactionEmail;
import com.kason.pos.json.JsonDetails;
import com.kason.pos.utility.KSFnc;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class InventoryPurchaseDelete extends AppCompatActivity {

    EditText etPassword;
    ImageView ivBack;
    String sPurchaseSelected;
    KSFnc ksFnc;
    Gson gson;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory_purchase_delete);

        etPassword = findViewById(R.id.etPassword);
        ivBack = findViewById(R.id.ivBack);
        ksFnc = new KSFnc();
        gson = new Gson();
        Bundle getItemName = getIntent().getExtras();
        sPurchaseSelected = getItemName.getString("com.kason.pos:sSelectedPurchase");

        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        etPassword.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if ((event.getAction() == KeyEvent.ACTION_DOWN) && (keyCode == KeyEvent.KEYCODE_ENTER)) {
                    ksFnc.showPDialog(InventoryPurchaseDelete.this, "Please Wait...");
                    try {
                        JsonDetails jsonDetails = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "details.ks"), JsonDetails.class);
                        if (jsonDetails.password.equals(etPassword.getText().toString())) {
                            JsonPostTransactionEmail jsonPostTransactionEmail = new JsonPostTransactionEmail("voidpurchase", jsonDetails.email, jsonDetails.password, jsonDetails.id, sPurchaseSelected);
                            String JsonEnc = gson.toJson(jsonPostTransactionEmail);
                            VoidPurchase(JsonEnc);
                        } else {
                            etPassword.setInputType(InputType.TYPE_CLASS_TEXT);
                            Toast.makeText(getApplicationContext(), "Wrong Password! Try Again", Toast.LENGTH_LONG).show();
                            ksFnc.hideProgressDialog(InventoryPurchaseDelete.this);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    return true;
                }
                return false;
            }
        });
    }


    public void VoidPurchase(final String sData) {
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        ksFnc.setProgressDialogMessage(InventoryPurchaseDelete.this, response);
                        if (response.equals("success")) {
                            File filee = getFileStreamPath("stockinput.ks");
                            if (filee.exists()) {
                                File dir = getFilesDir();
                                File file = new File(dir, "stockinput.ks");
                                boolean deleted = file.delete();
                            }
                            filee = getFileStreamPath("PurchaseAutoSave.ks");
                            if (filee.exists()) {
                                File dir = getFilesDir();
                                File file = new File(dir, "PurchaseAutoSave.ks");
                                boolean deleted = file.delete();
                            }
                            try {
                                Gson gson = new Gson();
                                JsonDetails jsonDetails = gson.fromJson(ksFnc.ReadFile(getApplicationContext(),"details.ks"), JsonDetails.class);
                                JsonPostStateEmail jsonPostStateEmail = new JsonPostStateEmail("getstockemail", jsonDetails.email, jsonDetails.password, jsonDetails.id);
                                String JsonEnc2 = gson.toJson(jsonPostStateEmail);
                                GetStockEmail(JsonEnc2);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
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

    public void GetStockEmail(final String sData) {
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        ksFnc.WriteFile(getApplicationContext(), "dat8.ks", response);

                        finish();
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
}