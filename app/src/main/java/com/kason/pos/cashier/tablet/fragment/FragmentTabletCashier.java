package com.kason.pos.cashier.tablet.fragment;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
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
import com.kason.pos.R;
import com.kason.pos.cashier.phone.activity.BasketActivity;
import com.kason.pos.cashier.tablet.rvadapter.RvMainItem;
import com.kason.pos.json.JsonCustomer;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonDetails;
import com.kason.pos.json.JsonItems;
import com.kason.pos.json.JsonReadData;
import com.kason.pos.json.JsonReadGrandTotal;
import com.kason.pos.json.JsonSaveList;
import com.kason.pos.utility.KSFnc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class FragmentTabletCashier extends Fragment implements RvMainItem.OnClickItemListener {

    View root;
    KSFnc ksFnc;
    Gson gson;
    ListView lvListItemTab, lvListBasket;
    Button btnPay;
    Button btnSaveListTablet;
    SwipeRefreshLayout srlItemList;
    Spinner spCategory;
    public static SearchView searchView;
    boolean bCategory;
    int iLvItemMenu;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        root = inflater.inflate(R.layout.fragment_tablet_cashier, container, false);

        ksFnc = new KSFnc();
        gson = new Gson();
        iLvItemMenu = 10;
        bCategory = false;

        lvListItemTab = root.findViewById(R.id.lvListItemTab);
        lvListBasket = root.findViewById(R.id.lvBasketItem);
        btnPay = root.findViewById(R.id.btnPay);
        srlItemList = root.findViewById(R.id.srlItemList);
        spCategory = root.findViewById(R.id.spCategory);
        searchView = root.findViewById(R.id.svSearchItem);
        btnSaveListTablet = root.findViewById(R.id.btnSaveListTablet);


        RefreshCategory();

        ksFnc.SetAdapterItemTablet(
                getContext(),
                getActivity(),
                lvListItemTab,
                lvListBasket,
                btnPay,
                iLvItemMenu,
                spCategory.getSelectedItem().toString(),
                searchView.getQuery().toString());

        btnSaveListTablet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!ksFnc.CheckFile(getContext(), "grandtotal.ks")) {
                    Toast.makeText(getContext(), "Please input some items first!", Toast.LENGTH_LONG).show();
                } else {
                    final AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(),R.style.Theme_AppCompat_Dialog_Alert);
                    final View cutomlayout = getLayoutInflater().inflate(R.layout.alertdialog_savelist_name, null);
                    builder.setView(cutomlayout);
                    builder.setTitle("Input Savelist Name");
                    builder.setPositiveButton("Save", null);
                    builder.setNegativeButton("Cancel", null);
                    final AlertDialog alert = builder.create();
                    alert.show();

                    Button positiveButton = alert.getButton(AlertDialog.BUTTON_POSITIVE);
                    positiveButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            EditText etSaveListName = cutomlayout.findViewById(R.id.etSavelistName);
                            if (etSaveListName.getText().toString().isEmpty()) {
                                Toast.makeText(getContext(), "Please input name for savelist!", Toast.LENGTH_LONG).show();
                            } else {
                                try {
                                    ArrayList<String> sItemID = new ArrayList<String>();
                                    ArrayList<String> sItemName = new ArrayList<String>();
                                    ArrayList<Integer> sItemQty = new ArrayList<Integer>();
                                    ArrayList<String> sItemNote = new ArrayList<String>();
                                    ArrayList<Integer> sItemPrice = new ArrayList<Integer>();
                                    ArrayList<Integer> sItemDiscount = new ArrayList<Integer>();
                                    ArrayList<String> sItemUnit = new ArrayList<String>();
                                    ArrayList<String> sItemSKU = new ArrayList<String>();
                                    ArrayList<String> sItemCategory = new ArrayList<String>();

                                    String[] sGT = ksFnc.ReadFile(getContext(), "grandtotal.ks").split("\n");
                                    for (int i = 0; i < sGT.length; i++) {
                                        JsonReadGrandTotal jsonReadGrandTotal = gson.fromJson(sGT[i], JsonReadGrandTotal.class);
                                        sItemID.add(jsonReadGrandTotal.itemid);
                                        sItemName.add(jsonReadGrandTotal.itemname);
                                        sItemQty.add(jsonReadGrandTotal.qty);
                                        sItemNote.add(jsonReadGrandTotal.itemnote);
                                        sItemPrice.add(jsonReadGrandTotal.itemprice);
                                        sItemDiscount.add(jsonReadGrandTotal.itemdiscount);
                                        sItemUnit.add(jsonReadGrandTotal.itemunit);
                                        sItemSKU.add(jsonReadGrandTotal.itemsku);
                                        sItemCategory.add(jsonReadGrandTotal.itemcategory);
                                    }
                                    String[] msItemID = new String[sItemID.size()];
                                    String[] msItemName = new String[sItemName.size()];
                                    Integer[] msItemQty = new Integer[sItemQty.size()];
                                    String[] msItemNote = new String[sItemNote.size()];
                                    Integer[] msItemPrice = new Integer[sItemPrice.size()];
                                    Integer[] msItemDiscount = new Integer[sItemDiscount.size()];
                                    String[] msItemUnit = new String[sItemUnit.size()];
                                    String[] msItemSKU = new String[sItemSKU.size()];
                                    String[] msItemCategory = new String[sItemCategory.size()];

                                    msItemID = sItemID.toArray(msItemID);
                                    msItemName = sItemName.toArray(msItemName);
                                    msItemQty = sItemQty.toArray(msItemQty);
                                    msItemNote = sItemNote.toArray(msItemNote);
                                    msItemPrice = sItemPrice.toArray(msItemPrice);
                                    msItemDiscount = sItemDiscount.toArray(msItemDiscount);
                                    msItemUnit = sItemUnit.toArray(msItemUnit);
                                    msItemSKU = sItemSKU.toArray(msItemSKU);
                                    msItemCategory = sItemCategory.toArray(msItemCategory);

                                    String sCustid = "";

                                    if (ksFnc.CheckFile(getContext(), "customer.ks")) {
                                        JsonCustomer jsonCustomer = gson.fromJson(ksFnc.ReadFile(getContext(), "customer.ks"), JsonCustomer.class);
                                        sCustid = jsonCustomer.idnumber;
                                    }
                                    JsonSaveList jsonSaveList = new JsonSaveList(
                                            etSaveListName.getText().toString(),
                                            msItemID,
                                            msItemName,
                                            msItemQty,
                                            msItemNote,
                                            msItemPrice,
                                            msItemDiscount,
                                            msItemUnit,
                                            msItemSKU,
                                            msItemCategory);
                                    if (ksFnc.CheckFile(getContext(), "savelist.ks")) {
                                        String sSL = ksFnc.ReadFile(getContext(), "savelist.ks");
                                        sSL += gson.toJson(jsonSaveList) + "\n";
                                        ksFnc.WriteFile(getContext(),"savelist.ks", sSL);
                                        ksFnc.DeleteFile(getContext(), "grandtotal.ks");
                                        ksFnc.SetAdapterItemTablet(
                                                getContext(),
                                                getActivity(),
                                                lvListItemTab,
                                                lvListBasket,
                                                btnPay,
                                                iLvItemMenu,
                                                spCategory.getSelectedItem().toString(),
                                                searchView.getQuery().toString());
                                        alert.dismiss();
                                    } else {
                                        ksFnc.WriteFile(getContext(),"savelist.ks", gson.toJson(jsonSaveList) + "\n");
                                        ksFnc.DeleteFile(getContext(), "grandtotal.ks");
                                        ksFnc.SetAdapterItemTablet(
                                                getContext(),
                                                getActivity(),
                                                lvListItemTab,
                                                lvListBasket,
                                                btnPay,
                                                iLvItemMenu,
                                                spCategory.getSelectedItem().toString(),
                                                searchView.getQuery().toString());
                                        alert.dismiss();
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                    });
                }
            }
        });


        lvListItemTab.setOnScrollListener(new AbsListView.OnScrollListener() {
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
                        ksFnc.SetAdapterItemTablet(getContext(), getActivity(), lvListItemTab, lvListBasket, btnPay, iLvItemMenu, spCategory.getSelectedItem().toString(), searchView.getQuery().toString());
                    } else {
                        ksFnc.SetAdapterItemTablet(getContext(), getActivity(), lvListItemTab, lvListBasket, btnPay, iLvItemMenu, spCategory.getSelectedItem().toString(), searchView.getQuery().toString());
                    }

                }
            }
        });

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
                                ksFnc.SetAdapterItemTablet(getContext(), getActivity(), lvListItemTab, lvListBasket, btnPay, iLvItemMenu, spCategory.getSelectedItem().toString(), searchView.getQuery().toString());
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

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String s) {
                ksFnc.SetAdapterItemTablet(getContext(), getActivity(), lvListItemTab, lvListBasket, btnPay, iLvItemMenu, spCategory.getSelectedItem().toString(), searchView.getQuery().toString());
                return true;
            }

            @Override
            public boolean onQueryTextChange(String s) {
                if (s.isEmpty()) {
                    ksFnc.SetAdapterItemTablet(getContext(), getActivity(), lvListItemTab, lvListBasket, btnPay, iLvItemMenu, spCategory.getSelectedItem().toString(), searchView.getQuery().toString());
                }
                return true;
            }
        });

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        ksFnc.SetAdapterItemTablet(getContext(), getActivity(), lvListItemTab, lvListBasket, btnPay, iLvItemMenu, spCategory.getSelectedItem().toString(), searchView.getQuery().toString());
    }

    @Override
    public void OnItemClick(int position) {

    }

    public void RefreshCategory() {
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
        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (finalMsCategoryList[position].equals("All category")) {
                    iLvItemMenu = 10;
                    ksFnc.SetAdapterItemTablet(getContext(), getActivity(), lvListItemTab, lvListBasket, btnPay, iLvItemMenu, spCategory.getSelectedItem().toString(), searchView.getQuery().toString());
                    bCategory = false;
                } else {
                    iLvItemMenu = 10;
                    ksFnc.SetAdapterItemTablet(getContext(), getActivity(), lvListItemTab, lvListBasket, btnPay, iLvItemMenu, spCategory.getSelectedItem().toString(), searchView.getQuery().toString());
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
}
