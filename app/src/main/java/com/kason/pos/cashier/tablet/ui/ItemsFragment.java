package com.kason.pos.cashier.tablet.ui;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.cashier.phone.activity.BarcodeScanner;
import com.kason.pos.cashier.NavigationActivity;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonDetails;
import com.kason.pos.json.JsonItems;
import com.kason.pos.json.JsonReadData;
import com.kason.pos.utility.KSFnc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class ItemsFragment extends Fragment {

    private static final int PICK_IMAGE = 1;
    private static final int PICK_CAMERA = 2;
    View root, vMenu;
    ListView lvItemList;
    Button btnAddNew, btnSaveItem;
    ImageView btnBarcode, ivProduct, ivGenerate, btnRandom;
    Parcelable statelv;
    KSFnc ksFnc;
    Gson gson;
    Spinner spCategoryFragment, spinner, spinner2;
    int iLvItemList;
    public static SearchView searchView;
    Toolbar tbItemAddNew;
    LinearLayout llBtnAddItem;
    Switch swShowed;
    EditText etItemName, etItemCategory, etItemUnitMeasure, etItemPrice, etItemSKU, etItemBarcode;
    String sImage64, sImage64Type;
    ProgressDialog progressDialog;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        final View root = inflater.inflate(R.layout.uifragment_tablet_item, container, false);
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
//----------------------------Function List Items------------------------------------
        vMenu = root.findViewById(R.id.vMenu2);
        tbItemAddNew = root.findViewById(R.id.tbItemAddNew);
        lvItemList = root.findViewById(R.id.lvListItemTab);
        btnAddNew = root.findViewById(R.id.btnAddItem);
        iLvItemList = 10;
        ksFnc = new KSFnc();
        gson = new Gson();
        spCategoryFragment = root.findViewById(R.id.spCategoryFragment);

        ksFnc.SetAdapterItemList(getContext(), lvItemList, iLvItemList, "", "");

        llBtnAddItem = root.findViewById(R.id.llBtnAddItem);

        llBtnAddItem.setVisibility(View.GONE);

        tbItemAddNew.setVisibility(View.GONE);

        vMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ((NavigationActivity)getActivity()).OpenMenu();
            }
        });

        lvItemList.setOnScrollListener(new AbsListView.OnScrollListener() {
            private int currentVisibleItemCount;
            private int currentScrollState;
            private int currentFirstVisibleItem;
            private int totalItem;
            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {
                this.currentScrollState = scrollState;
                this.isScrollCompleted();
            }

            @Override
            public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                this.currentFirstVisibleItem = firstVisibleItem;
                this.currentVisibleItemCount = visibleItemCount;
                this.totalItem = totalItemCount;
            }
            private void isScrollCompleted() {
                if (totalItem - currentFirstVisibleItem == currentVisibleItemCount
                        && this.currentScrollState == SCROLL_STATE_IDLE) {
                    iLvItemList += 10;
                    ksFnc.SetAdapterItemList(getContext(), lvItemList, iLvItemList, spCategoryFragment.getSelectedItem().toString(), "");
                }
            }
        });

        searchView = (SearchView) root.findViewById(R.id.svSearch);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String s) {
                ksFnc.SetAdapterItemList(getContext(), lvItemList, 10, spCategoryFragment.getSelectedItem().toString(), s);
                hideKeyboardFrom(getActivity());
                return true;
            }

            @Override
            public boolean onQueryTextChange(String s) {
                if (s.isEmpty()) {
                    ksFnc.SetAdapterItemList(getContext(), lvItemList, 10, spCategoryFragment.getSelectedItem().toString(), s);
                }
                return true;
            }
        });

        btnBarcode = root.findViewById(R.id.btnBarcode);
        btnBarcode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), BarcodeScanner.class);
                intent.putExtra("com.kason.pos:sState", "ItemsFragment");
                startActivity(intent);
            }
        });


        ArrayList<String> sCategoryList = new ArrayList<String>();
        JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getContext(), "items.ks"), JsonDataArray.class);
        for (int i = 0; i < jsonDataArray.data.length; i++) {
            JsonItems jsonItems = gson.fromJson(jsonDataArray.data[i], JsonItems.class);
            if (!sCategoryList.contains(jsonItems.category)) {
                sCategoryList.add(jsonItems.category);
            }
        }
        Collections.sort(sCategoryList);
        sCategoryList.add(0, "All category");
        String[] msCategoryList = new String[sCategoryList.size()];
        msCategoryList = sCategoryList.toArray(msCategoryList);
        final String[] finalMsCategoryList = msCategoryList;
        spCategoryFragment.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (finalMsCategoryList[position].equals("All category")) {
                    iLvItemList = 10;
                    ksFnc.SetAdapterItemList(getContext(), lvItemList, iLvItemList, spCategoryFragment.getSelectedItem().toString(), searchView.getQuery().toString());
                } else {
                    iLvItemList = 10;
                    ksFnc.SetAdapterItemList(getContext(), lvItemList, iLvItemList, spCategoryFragment.getSelectedItem().toString(), searchView.getQuery().toString());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(getContext(), android.R.layout.simple_spinner_item, sCategoryList);
        spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategoryFragment.setAdapter(spinnerArrayAdapter);
//-------------------------------------------End Function List Item-------------------------------------------------

//-------------------------------------------Start Function Add Item-------------------------------------------------

        sImage64Type = "png";
        sImage64 = "";
        ivProduct = root.findViewById(R.id.ivProduct);
        ivGenerate = root.findViewById(R.id.btnGenerate);
        swShowed = root.findViewById(R.id.swShowed);
        etItemName = root.findViewById(R.id.etItemName);
        etItemCategory = root.findViewById(R.id.etItemCategory);
        etItemUnitMeasure = root.findViewById(R.id.etItemUnitMeasure);
        etItemPrice = root.findViewById(R.id.etItemPrice);
        etItemSKU = root.findViewById(R.id.etItemSKU);
        etItemBarcode = root.findViewById(R.id.etItemBarcode);
        spinner = root.findViewById(R.id.spCategory);
        spinner2 = root.findViewById(R.id.spUnitMeasure);
        btnRandom = root.findViewById(R.id.btnRandom);
        btnSaveItem = root.findViewById(R.id.btnSaveItem);
        btnBarcode = root.findViewById(R.id.btnBarcode);

        ArrayList<String> sCategoryListt = new ArrayList<String>();
        ArrayList<String> sUnitMeasureList = new ArrayList<String>();
        JsonDataArray jsonDataArrayy = gson.fromJson(ksFnc.ReadFile(getContext(), "items.ks"), JsonDataArray.class);
        for (int i = 0; i < jsonDataArrayy.data.length; i++) {
            JsonItems jsonItems = gson.fromJson(jsonDataArrayy.data[i], JsonItems.class);
            if (!sCategoryListt.contains(jsonItems.category)) {
                sCategoryListt.add(jsonItems.category);
            }
            if (!sUnitMeasureList.contains(jsonItems.unitmeasure)) {
                sUnitMeasureList.add(jsonItems.unitmeasure);
            }
        }
        Collections.sort(sCategoryListt);
        Collections.sort(sUnitMeasureList);
        sCategoryListt.add(0,"Add new category");
        sUnitMeasureList.add(0,"Add new unit measure");
        String[] msCategoryListt = new String[sCategoryListt.size()];
        String[] msUnitMeasureList = new String[sUnitMeasureList.size()];
        msCategoryListt = sCategoryListt.toArray(msCategoryListt);
        msUnitMeasureList = sUnitMeasureList.toArray(msUnitMeasureList);

        ArrayAdapter<String> spinnerArrayAdapterr = new ArrayAdapter<String>(getActivity(), android.R.layout.simple_spinner_item, sCategoryListt);
        ArrayAdapter<String> spinnerArrayAdapter2 = new ArrayAdapter<String>(getActivity(), android.R.layout.simple_spinner_item, sUnitMeasureList);

        spinnerArrayAdapterr.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerArrayAdapter2.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(spinnerArrayAdapterr);
        spinner2.setAdapter(spinnerArrayAdapter2);

        final String[] finalMsCategoryListt = msCategoryListt;
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (finalMsCategoryListt[position].equals("Add new category")) {
                    etItemCategory.setVisibility(View.VISIBLE);
                    etItemCategory.setText("");
                } else {
                    etItemCategory.setVisibility(View.GONE);
                    etItemCategory.setText(finalMsCategoryListt[position]);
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
                Intent intent = new Intent(getContext(), BarcodeScanner.class);
                intent.putExtra("com.kason.pos:sState", "ItemsAddNewActivity");
                startActivity(intent);
            }
        });

        btnRandom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etItemBarcode.setText(ksFnc.getRnd(getContext()));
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
                                if (iCamera.resolveActivity(getActivity().getPackageManager()) != null) {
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
                    JsonDataArray jsonDataArray1 = gson.fromJson(ksFnc.ReadFile(getContext(), "items.ks"), JsonDataArray.class);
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
                    Toast.makeText(getContext(), "Please fill all marked form! *", Toast.LENGTH_SHORT).show();
                }

                if (sState.equals("2")) {
                    Toast.makeText(getContext(), "Item name already exist!", Toast.LENGTH_SHORT).show();
                }

            }
        });

//---------------------------------------------- END FUNCTION ADD ITEM ----------------------------------------------------------

        return root;
    }

    public void showPDialog() {
        this.progressDialog = new ProgressDialog(getActivity());
        progressDialog.setCancelable(false);
        progressDialog.setTitle("Please Wait");
        progressDialog.setMessage("Uploading your items!");
        progressDialog.show();
    }

    public void InputNewItem(final String sDataWeb) {
        final JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getContext(), "details.ks"), JsonDataArray.class);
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
                                Toast.makeText(getContext(), "No Internet Connection!", Toast.LENGTH_LONG).show();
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
                Toast.makeText(getContext(), error.getMessage(), Toast.LENGTH_SHORT).show();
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
        Volley.newRequestQueue(getActivity()).add(request);
    }

    public void GetItemList() {
        JsonDataArray jsonDataArrayy = gson.fromJson(ksFnc.ReadFile(getContext(), "details.ks"), JsonDataArray.class);
        final JsonDetails jsonDetails = gson.fromJson(jsonDataArrayy.data[0], JsonDetails.class);
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        JsonReadData jsonReadData = gson.fromJson(response, JsonReadData.class);
                        JsonDataArray jsonDataArray = new JsonDataArray(jsonReadData.items);
                        ksFnc.WriteFile(getContext(),"items.ks", gson.toJson(jsonDataArray));
                        ksFnc.SetAdapterItemList(getContext(), lvItemList, iLvItemList, "", "");
                        progressDialog.dismiss();

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(getContext(), error.getMessage(), Toast.LENGTH_SHORT).show();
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
        Volley.newRequestQueue(getActivity()).add(request);
    }

    public static void hideKeyboardFrom(Activity activity) {
        try {
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(activity.getCurrentFocus().getWindowToken(), 0);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Override
    public void onResume() {
        super.onResume();
        String sLastText = searchView.getQuery().toString();
        ksFnc.SetAdapterItemList(getContext(), lvItemList, iLvItemList, spCategoryFragment.getSelectedItem().toString(), sLastText);
        searchView.setQuery(sLastText, false);
        searchView.clearFocus();
    }
}
