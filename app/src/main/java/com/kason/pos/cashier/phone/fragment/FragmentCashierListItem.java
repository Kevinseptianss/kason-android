package com.kason.pos.cashier.phone.fragment;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.kason.pos.R;
import com.kason.pos.cashier.phone.activity.BarcodeScanner;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonDetails;
import com.kason.pos.json.JsonItems;
import com.kason.pos.json.JsonReadData;
import com.kason.pos.json.JsonReadGrandTotal;
import com.kason.pos.utility.KSFnc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class FragmentCashierListItem extends Fragment {
    ListView lvItemList;
    ImageView btnBarcode;
    SwipeRefreshLayout srlItemList;
    View root;
    KSFnc ksFnc;
    Gson gson;
    Spinner spCategory;
    boolean bCategory;
    int iLvItemMenu;
    private View rootView;
    public static SearchView searchView;

    private static FragmentCashierListItem instance;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        root = inflater.inflate(R.layout.fragment_cashier_listitem, container, false);
        instance = this;

        try {
            ksFnc = new KSFnc();
            gson = new Gson();
        } catch (Exception e) {
            e.printStackTrace();
        }


        lvItemList = (ListView) root.findViewById(R.id.lvListItemTab);
        spCategory = root.findViewById(R.id.spCategoryListItems);

        iLvItemMenu = 10;
        bCategory = false;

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
                    iLvItemMenu += 10;
                    if (!bCategory) {
                        ksFnc.SetAdapterItemMenu(getContext(), lvItemList, iLvItemMenu, spCategory.getSelectedItem().toString(), searchView.getQuery().toString(), true, false, "");
                    } else {
                        ksFnc.SetAdapterItemMenu(getContext(), lvItemList, iLvItemMenu, spCategory.getSelectedItem().toString(), searchView.getQuery().toString(), true, false, "");
                    }

                }
            }
        });

        RefreshCategory();

        searchView = root.findViewById(R.id.svSearch);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String s) {
                ksFnc.SetAdapterItemMenu(getContext(), lvItemList, iLvItemMenu, spCategory.getSelectedItem().toString(), s, true, false, "");
                hideKeyboardFrom(getActivity());
                return true;
            }

            @Override
            public boolean onQueryTextChange(String s) {
                if (s.isEmpty()) {
                    ksFnc.SetAdapterItemMenu(getContext(), lvItemList, iLvItemMenu, spCategory.getSelectedItem().toString(), "", true, false, "");
                }
                return true;
            }
        });

        btnBarcode = root.findViewById(R.id.btnBarcode);
        btnBarcode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), BarcodeScanner.class);
                intent.putExtra("com.kason.pos:sState", "FragmentCashierListItem");
                startActivity(intent);
            }
        });

        srlItemList = root.findViewById(R.id.srlItemList);
        srlItemList.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                JsonDataArray jsonDataArrayy = gson.fromJson(ksFnc.ReadFile(getContext(), "details.ks"), JsonDataArray.class);
                final JsonDetails jsonDetails = gson.fromJson(jsonDataArrayy.data[0], JsonDetails.class);
                StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                        new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                JsonReadData jsonReadData = gson.fromJson(response, JsonReadData.class);
                                JsonDataArray jsonDataArray = new JsonDataArray(jsonReadData.items);
                                ksFnc.WriteFile(getContext(),"items.ks", gson.toJson(jsonDataArray));
                                iLvItemMenu = 10;
                                ksFnc.SetAdapterItemMenu(getContext(), lvItemList, iLvItemMenu, spCategory.getSelectedItem().toString(), searchView.getQuery().toString(), true, false, "");
                                RefreshCategory();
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
                Volley.newRequestQueue(getContext()).add(request);
            }
        });



        GetButtonPay();
        return root;
    }


    public static FragmentCashierListItem getInstance() {
        return instance;
    }

    @Override
    public void onResume() {
        super.onResume();
        GetButtonPay();
        String sLastText = searchView.getQuery().toString();
        ksFnc.SetAdapterItemMenu(getContext(), lvItemList, iLvItemMenu, spCategory.getSelectedItem().toString(), searchView.getQuery().toString(), true, false, "");
        searchView.setQuery(sLastText, false);
        searchView.clearFocus();
    }

    public void RefreshCategory() {
        ArrayList<String> sCategoryList = new ArrayList<String>();
        JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getContext(), "items.ks"), JsonDataArray.class);
        for (int i = 0; i < jsonDataArray.data.length; i++) {
            JsonItems jsonItems = null;
            try {
                jsonItems = gson.fromJson(jsonDataArray.data[i], JsonItems.class);
            } catch (Exception e) {
                Toast.makeText(getContext(), jsonDataArray.data[i], Toast.LENGTH_LONG).show();
            }

            if (!sCategoryList.contains(jsonItems.category)) {
                sCategoryList.add(jsonItems.category);
            }
        }
        Collections.sort(sCategoryList);
        sCategoryList.add(0, "All category");
        String[] msCategoryList = new String[sCategoryList.size()];
        msCategoryList = sCategoryList.toArray(msCategoryList);
        final String[] finalMsCategoryList = msCategoryList;
        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (finalMsCategoryList[position].equals("All category")) {
                    iLvItemMenu = 10;
                    ksFnc.SetAdapterItemMenu(getContext(), lvItemList, iLvItemMenu, spCategory.getSelectedItem().toString(), searchView.getQuery().toString(), true, false, "");
                    bCategory = false;
                } else {
                    iLvItemMenu = 10;
                    ksFnc.SetAdapterItemMenu(getContext(), lvItemList, iLvItemMenu, spCategory.getSelectedItem().toString(), searchView.getQuery().toString(), true, false, "");
                    bCategory = true;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(getContext(), android.R.layout.simple_spinner_item, sCategoryList);
        spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(spinnerArrayAdapter);
        try {
            srlItemList.setRefreshing(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void GetButtonPay() {
        int iGrandTotal = 0;
        int iTax = 0;
        int iService = 0;
        try {
            if (ksFnc.CheckFile(getContext(), "grandtotal.ks")) {
                String[] sReadGT = ksFnc.ReadFile(getContext(),"grandtotal.ks").split("\n");
                for (int i = 0; i < sReadGT.length; i++) {

                    Gson gson = new Gson();
                    JsonReadGrandTotal jsonReadGrandTotal = gson.fromJson(sReadGT[i], JsonReadGrandTotal.class);
                    if (jsonReadGrandTotal.itemdiscount > 0) {
                        int iDiscount = 0;
                        if (jsonReadGrandTotal.itemdiscount < 100) {
                            double d = Double.valueOf(jsonReadGrandTotal.itemprice * jsonReadGrandTotal.qty) * (Double.valueOf(jsonReadGrandTotal.itemdiscount) / 100.00);
                            iDiscount = (int) d;
                        } else {
                            iDiscount = jsonReadGrandTotal.itemdiscount;
                        }
                        iGrandTotal += (jsonReadGrandTotal.itemprice * jsonReadGrandTotal.qty);
                        iGrandTotal -= iDiscount;
                    } else {
                        iGrandTotal += (jsonReadGrandTotal.itemprice * jsonReadGrandTotal.qty);
                    }
                }

                JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getContext(), "details.ks"), JsonDataArray.class);
                for (int i = 0; i < jsonDataArray.data.length; i++) {
                    JsonDetails jsonDetails = gson.fromJson(jsonDataArray.data[i], JsonDetails.class);
                    if (jsonDetails.shopservice != 0) {
                        double d = Double.valueOf(iGrandTotal) * (Double.valueOf(jsonDetails.shopservice) / 100.00);
                        int iServiceDouble = (int) d;
                        iService = iServiceDouble;
                    }
                    if (jsonDetails.shoptax != 0) {
                        double d = Double.valueOf(iGrandTotal + iService) * (Double.valueOf(jsonDetails.shoptax)  / 100.00);
                        int iTaxDouble = (int) d;
                        iTax = iTaxDouble;
                    }
                    iGrandTotal = iGrandTotal + iService + iTax;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void hideKeyboardFrom(Activity activity) {
        try {
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(activity.getCurrentFocus().getWindowToken(), 0);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
