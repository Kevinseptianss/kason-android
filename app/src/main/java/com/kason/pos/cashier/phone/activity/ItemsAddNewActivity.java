package com.kason.pos.cashier.phone.activity;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Switch;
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
import com.kason.pos.json.JsonItems;
import com.kason.pos.json.JsonReadData;
import com.kason.pos.json.JsonDetails;
import com.kason.pos.utility.KSFnc;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class ItemsAddNewActivity extends AppCompatActivity {




    private static final int PICK_IMAGE = 1;
    private static final int PICK_CAMERA = 2;
    Uri imageUri;
    ImageView ivProduct;
    ImageView ivGenerate;
    String sImage64;
    String sImage64Type;
    Switch swShowed;
    EditText etItemName;
    EditText etItemCategory;
    EditText etItemUnitMeasure;
    EditText etItemPrice;
    EditText etItemSKU;
    public static EditText etItemBarcode;

    String sOrigin;

    ImageView btnRandom;
    Button btnSaveItem;
    ImageView btnBarcode;

    Spinner spinner;
    Spinner spinner2;

    KSFnc ksFnc;
    Gson gson;

    ProgressDialog progressDialog;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_items_add_new);

        try {
            ksFnc = new KSFnc();
            gson = new Gson();
        } catch (Exception e) {
            e.printStackTrace();
        }


        Toolbar toolbar = findViewById(R.id.tbItemAddNew);
        setSupportActionBar(toolbar);
        View view = toolbar.getChildAt(1);
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        sImage64Type = "png";
        sImage64 = "";

        ivProduct = findViewById(R.id.ivProduct);
        ivGenerate = findViewById(R.id.btnGenerate);

        swShowed = findViewById(R.id.swShowed);

        etItemName = findViewById(R.id.etItemName);
        etItemCategory = findViewById(R.id.etItemCategory);
        etItemUnitMeasure = findViewById(R.id.etItemUnitMeasure);
        etItemPrice = findViewById(R.id.etItemPrice);
        etItemSKU = findViewById(R.id.etItemSKU);
        etItemBarcode = findViewById(R.id.etItemBarcode);
        spinner = findViewById(R.id.spCategory);
        spinner2 = findViewById(R.id.spUnitMeasure);

        btnRandom = findViewById(R.id.btnRandom);

        Bundle bundle = getIntent().getExtras();
        sOrigin = bundle.getString("com.kason.pos:sOrigin");

        btnSaveItem = findViewById(R.id.btnSaveItem);
        btnBarcode = findViewById(R.id.btnBarcode);

        ArrayList<String> sCategoryList = new ArrayList<String>();
        ArrayList<String> sUnitMeasureList = new ArrayList<String>();
        JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "items.ks"), JsonDataArray.class);
        for (int i = 0; i < jsonDataArray.data.length; i++) {
            JsonItems jsonItems = gson.fromJson(jsonDataArray.data[i], JsonItems.class);
            if (!sCategoryList.contains(jsonItems.category)) {
                sCategoryList.add(jsonItems.category);
            }
            if (!sUnitMeasureList.contains(jsonItems.unitmeasure)) {
                sUnitMeasureList.add(jsonItems.unitmeasure);
            }
        }
        Collections.sort(sCategoryList);
        Collections.sort(sUnitMeasureList);
        sCategoryList.add(0,"Add new category");
        sUnitMeasureList.add(0,"Add new unit measure");
        String[] msCategoryList = new String[sCategoryList.size()];
        String[] msUnitMeasureList = new String[sUnitMeasureList.size()];
        msCategoryList = sCategoryList.toArray(msCategoryList);
        msUnitMeasureList = sUnitMeasureList.toArray(msUnitMeasureList);

        ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, sCategoryList);
        ArrayAdapter<String> spinnerArrayAdapter2 = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, sUnitMeasureList);

        spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerArrayAdapter2.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(spinnerArrayAdapter);
        spinner2.setAdapter(spinnerArrayAdapter2);

        final String[] finalMsCategoryList = msCategoryList;
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (finalMsCategoryList[position].equals("Add new category")) {
                    etItemCategory.setVisibility(View.VISIBLE);
                    etItemCategory.setText("");
                } else {
                    etItemCategory.setVisibility(View.GONE);
                    etItemCategory.setText(finalMsCategoryList[position]);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        final String[] finalMsUnitMeasureList = msUnitMeasureList;
        spinner2.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (finalMsUnitMeasureList[position].equals("Add new unit measure")) {
                    etItemUnitMeasure.setVisibility(View.VISIBLE);
                    etItemUnitMeasure.setText("");
                } else {
                    etItemUnitMeasure.setVisibility(View.GONE);
                    etItemUnitMeasure.setText(finalMsUnitMeasureList[position]);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        etItemCategory.setVisibility(View.GONE);
        etItemUnitMeasure.setVisibility(View.GONE);

        if (sUnitMeasureList.contains("pcs")) {
            spinner2.setSelection(sUnitMeasureList.indexOf("pcs"));
            etItemUnitMeasure.setVisibility(View.GONE);
        }

        btnBarcode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), BarcodeScanner.class);
                intent.putExtra("com.kason.pos:sState", "ItemsAddNewActivity");
                startActivity(intent);
            }
        });

        btnRandom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etItemBarcode.setText(ksFnc.getRnd(getApplicationContext()));
            }
        });

        ivProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switch (which){
                            case DialogInterface.BUTTON_POSITIVE:
                                Intent iCamera = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                                if (iCamera.resolveActivity(getPackageManager()) != null) {
                                    startActivityForResult(iCamera, PICK_CAMERA);
                                }
                                break;

                            case DialogInterface.BUTTON_NEGATIVE:
                                Intent galery = new Intent();
                                galery.setType("image/*");
                                galery.setAction(Intent.ACTION_GET_CONTENT);
                                startActivityForResult(Intent.createChooser(galery, "Select Picture"), PICK_IMAGE);
                                break;

                            case DialogInterface.BUTTON_NEUTRAL:
                                sImage64 = "";
                                sImage64Type = "";
                                ivProduct.setImageResource(R.drawable.ic_addphotos);
                                break;
                        }
                    }
                };

                AlertDialog.Builder builder = new AlertDialog.Builder(v.getContext());
                if (sImage64.isEmpty()) {
                    builder.setMessage("Where you want select your image?")
                            .setPositiveButton("Camera", dialogClickListener)
                            .setNegativeButton("Gallery", dialogClickListener).show();
                } else {
                    builder.setMessage("Where you want select your image?")
                            .setNeutralButton("Remove", dialogClickListener)
                            .setPositiveButton("Camera", dialogClickListener)
                            .setNegativeButton("Gallery", dialogClickListener).show();
                }
            }
        });

        ivGenerate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etItemSKU.setText(ksFnc.GenerateSKU(etItemName.getText().toString()));
            }
        });

        btnSaveItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String sState = "0";

                if (etItemName.getText().toString().isEmpty()) {
                    sState = "1";
                }


                if (etItemCategory.getText().toString().isEmpty()) {
                    sState = "1";
                }

                if (etItemUnitMeasure.getText().toString().isEmpty()) {
                    sState = "1";
                }

                try {
                    JsonDataArray jsonDataArray1 = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "items.ks"), JsonDataArray.class);
                    for (int i = 0; i < jsonDataArray1.data.length; i++) {
                        JsonItems jsonItems = gson.fromJson(jsonDataArray1.data[i], JsonItems.class);
                        if (jsonItems.name.equals(etItemName.getText().toString())) {
                            sState = "2";
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                if (sState.equals("0")) {
                    showPDialog();
                    String sShowed = "";

                    if (swShowed.isChecked()) {
                        sShowed = "yes";
                    } else {
                        sShowed = "no";
                    }

                    String sCategory = "";
                    String sUnitmeasure = "";

                    TextView tvSpinner = (TextView)spinner.getSelectedView();
                    TextView tvSpinner2 = (TextView)spinner2.getSelectedView();

                    if (tvSpinner.getText().toString().equals("Add new category")) {
                        sCategory = etItemCategory.getText().toString();
                    } else {
                        sCategory = tvSpinner.getText().toString();
                    }

                    if (tvSpinner2.getText().toString().equals("Add new unit measure")) {
                        sUnitmeasure = etItemUnitMeasure.getText().toString();
                    } else {
                        sUnitmeasure = tvSpinner2.getText().toString();
                    }

                    JsonItems jsonItems = new JsonItems(
                            "",
                            etItemBarcode.getText().toString(),
                            sCategory,
                            sImage64,
                            sImage64Type,
                            etItemName.getText().toString(),
                            ksFnc.ConvertToInt(etItemPrice.getText().toString()),
                            sShowed,
                            etItemSKU.getText().toString(),
                            sUnitmeasure,
                            ""
                    );
                    InputNewItem(gson.toJson(jsonItems));
                }

                if (sState.equals("1")) {
                    Toast.makeText(getApplicationContext(), "Please fill all marked form! *", Toast.LENGTH_SHORT).show();
                }

                if (sState.equals("2")) {
                    Toast.makeText(getApplicationContext(), "Item name already exist!", Toast.LENGTH_SHORT).show();
                }

            }
        });

    }

    public void showPDialog() {
        this.progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
        progressDialog.setTitle("Please Wait");
        progressDialog.setMessage("Uploading your items!");
        progressDialog.show();
    }

    public void InputNewItem(final String sDataWeb) {
        final JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "details.ks"), JsonDataArray.class);
        final JsonDetails jsonDetails = gson.fromJson(jsonDataArray.data[0], JsonDetails.class);
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            if (response.equals("success")) {
                                GetItemList();
                            } else {
                                progressDialog.dismiss();
                                Toast.makeText(getApplicationContext(), "No Internet Connection!", Toast.LENGTH_LONG).show();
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
                params.put("state", "inputitems");
                params.put("email", jsonDetails.email);
                params.put("password", jsonDetails.password);
                params.put("data", sDataWeb);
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

    public void GetItemList() {
        JsonDataArray jsonDataArrayy = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "details.ks"), JsonDataArray.class);
        final JsonDetails jsonDetails = gson.fromJson(jsonDataArrayy.data[0], JsonDetails.class);
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        JsonReadData jsonReadData = gson.fromJson(response, JsonReadData.class);
                        JsonDataArray jsonDataArray = new JsonDataArray(jsonReadData.items);
                        ksFnc.WriteFile(getApplicationContext(),"items.ks", gson.toJson(jsonDataArray));
                        finish();
                        etItemName.setText("");
                        etItemCategory.setText("");
                        etItemPrice.setText("");
                        etItemSKU.setText("");
                        etItemBarcode.setText("");
                        etItemUnitMeasure.setText("");
                        spinner.setSelection(0);
                        spinner2.setSelection(0);
                        ivProduct.setImageResource(R.drawable.ic_addphotos);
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
                params.put("state", "getdataitems");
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



    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK) {
            imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
                byte[] byteArray = byteArrayOutputStream .toByteArray();
                sImage64 = Base64.encodeToString(byteArray, Base64.DEFAULT);
                ivProduct.setImageBitmap(bitmap);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (requestCode == PICK_CAMERA && resultCode == RESULT_OK) {
            try {
                Bitmap bitmap = (Bitmap) data.getExtras().get("data");
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
                byte[] byteArray = byteArrayOutputStream .toByteArray();
                sImage64 = Base64.encodeToString(byteArray, Base64.DEFAULT);
                ivProduct.setImageBitmap(bitmap);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
