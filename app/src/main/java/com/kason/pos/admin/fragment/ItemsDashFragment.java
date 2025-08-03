package com.kason.pos.admin.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.cashier.phone.activity.ItemsAddNewActivity;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonItems;
import com.kason.pos.utility.KSFnc;

import java.util.ArrayList;
import java.util.Collections;

public class ItemsDashFragment extends Fragment {

    ListView lvItemList;
    SearchView svSearch;

    View root;

    KSFnc ksFnc;
    Gson gson;
    int iLvItemList;

    Spinner spCategory;

    public static SearchView searchView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        root = inflater.inflate(R.layout.fragment_dash_items, container, false);

        ksFnc = new KSFnc();
        gson = new Gson();

        spCategory = root.findViewById(R.id.spCategoryFragment);
        iLvItemList = 10;
        lvItemList = root.findViewById(R.id.lvListItemTab);
        ksFnc.SetAdapterItemList(getContext(), lvItemList, iLvItemList, "", "");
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
                    ksFnc.SetAdapterItemList(getContext(), lvItemList, iLvItemList, spCategory.getSelectedItem().toString(), "");
                }
            }
        });

        Button btnAddItem = (Button) root.findViewById(R.id.btnAddItem);
        btnAddItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getContext(), ItemsAddNewActivity.class);
                intent.putExtra("com.kason.pos:sOrigin", "admin");
                startActivity(intent);
            }
        });

        searchView = root.findViewById(R.id.svSearch);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String s) {
                ksFnc.SetAdapterItemList(getContext(), lvItemList, 10, spCategory.getSelectedItem().toString(), s);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String s) {
                if (s.isEmpty()) {
                    ksFnc.SetAdapterItemList(getContext(), lvItemList, 10, spCategory.getSelectedItem().toString(), s);
                }
                return true;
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
        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (finalMsCategoryList[position].equals("All category")) {
                    iLvItemList = 10;
                    ksFnc.SetAdapterItemList(getContext(), lvItemList, iLvItemList, spCategory.getSelectedItem().toString(), searchView.getQuery().toString());
                } else {
                    iLvItemList = 10;
                    ksFnc.SetAdapterItemList(getContext(), lvItemList, iLvItemList, spCategory.getSelectedItem().toString(), searchView.getQuery().toString());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(getContext(), android.R.layout.simple_spinner_item, sCategoryList);
        spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(spinnerArrayAdapter);

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        String sLastText = searchView.getQuery().toString();
        ksFnc.SetAdapterItemList(getContext(), lvItemList, iLvItemList, spCategory.getSelectedItem().toString(), sLastText);
        searchView.setQuery(sLastText, false);
        searchView.clearFocus();
    }
}
