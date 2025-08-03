package com.kason.pos.admin.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.admin.activiy.InventoryListActivity;
import com.kason.pos.admin.activiy.InventoryTrackingActivity;
import com.kason.pos.admin.adapter.AdapterStockList;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonItems;
import com.kason.pos.utility.KSFnc;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Collections;

public class InventoryDashFragment extends Fragment {

    ListView lvSelectItemList;
    String sSelectedItems;
    KSFnc ksFnc;
    Gson gson;
    Spinner spCategoryStock;
    int iLVCountAll;
    SearchView searchView;
    View root;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        root = inflater.inflate(R.layout.fragment_dash_inventory, container, false);

        ksFnc = new KSFnc();
        gson = new Gson();
        spCategoryStock = root.findViewById(R.id.spCategoryStock);
        searchView = root.findViewById(R.id.searchView2);
        lvSelectItemList = root.findViewById(R.id.lvStockList);
        iLVCountAll = 15;
        sSelectedItems = "";

        ImageView ivPurchaseList = (ImageView) root.findViewById(R.id.imageView10);

        ivPurchaseList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), InventoryListActivity.class);
                startActivity(intent);
            }
        });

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

        ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(getContext(), android.R.layout.simple_spinner_item, sCategoryList);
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
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
    }


    public void RefreshList(String sFind, String sCategory, int iLVCount) {
        ksFnc.SetAdapterInvDash(getContext(), lvSelectItemList, iLVCount, sCategory, sFind);
    }
}
