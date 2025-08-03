package com.kason.pos.admin.activiy;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.Toast;

import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.admin.adapter.AdapterSelectItemList;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonItems;
import com.kason.pos.json.JsonStockItem;
import com.kason.pos.utility.KSFnc;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Collections;

public class InventoryPurchaseAddItemListActivity extends AppCompatActivity {

    ListView lvSelectItemList;
    String sSelectedItems;
    KSFnc ksFnc;
    Gson gson;
    Spinner spCategoryStock;
    int iLVCountAll;
    SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory_purchase_add_item_list);

        ksFnc = new KSFnc();
        gson = new Gson();
        spCategoryStock = findViewById(R.id.spCategoryStock);
        searchView = findViewById(R.id.searchView);
        lvSelectItemList = findViewById(R.id.lvSelectItemList);
        iLVCountAll = 15;
        sSelectedItems = "";

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                iLVCountAll = 15;
                RefreshList(query, spCategoryStock.getSelectedItem().toString(), iLVCountAll);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.equals("")) {
                    iLVCountAll = 15;
                    RefreshList("", spCategoryStock.getSelectedItem().toString(), iLVCountAll);
                }
                return false;
            }
        });

        try {
            String sItemSelected;
            Bundle getItemName = getIntent().getExtras();
            sItemSelected = getItemName.getString("com.kason.pos:sSelectedItem");
            sSelectedItems = sItemSelected;
        } catch (Exception e) {
        }

        ImageView ivBack = findViewById(R.id.imageView16);
        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), InventoryPurchaseAddItemActivity.class);
                if (!sSelectedItems.equals("")) {
                    intent.putExtra("com.kason.pos:sSelectedItem", sSelectedItems);
                }
                startActivity(intent);
                finish();
            }
        });

        ArrayList<String> sCategoryList = new ArrayList<String>();
        JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "items.ks"), JsonDataArray.class);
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
        spCategoryStock.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                iLVCountAll = 15;
                RefreshList(searchView.getQuery().toString(), spCategoryStock.getSelectedItem().toString(), iLVCountAll);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                iLVCountAll = 15;
                RefreshList(searchView.getQuery().toString(), spCategoryStock.getSelectedItem().toString(), iLVCountAll);
            }
        });

        ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(getApplicationContext(), android.R.layout.simple_spinner_item, sCategoryList);
        spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategoryStock.setAdapter(spinnerArrayAdapter);

        lvSelectItemList.setOnScrollListener(new AbsListView.OnScrollListener() {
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
                    iLVCountAll += 10;
                    RefreshList(searchView.getQuery().toString(), spCategoryStock.getSelectedItem().toString(), iLVCountAll);

                }
            }
        });
        RefreshList("", spCategoryStock.getSelectedItem().toString(), iLVCountAll);

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(getApplicationContext(), InventoryPurchaseAddItemActivity.class);
        if (!sSelectedItems.equals("")) {
            intent.putExtra("com.kason.pos:sSelectedItem", sSelectedItems);
        }
        startActivity(intent);
        finish();
    }

    public void RefreshList(String sFind, String sCategory, int iLVCount) {
        ksFnc.SetAdapterItemInv(getApplicationContext(), this, lvSelectItemList, iLVCount, sCategory, sFind);
    }
}