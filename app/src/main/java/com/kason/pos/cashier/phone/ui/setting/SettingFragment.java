package com.kason.pos.cashier.phone.ui.setting;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Switch;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.gson.Gson;
import com.kason.pos.json.JsonSetting;
import com.kason.pos.login.LoginActivity;
import com.kason.pos.R;
import com.kason.pos.utility.KSFnc;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Set;

public class SettingFragment extends Fragment {

    View root;
    Switch swQueue;
    Switch swService;
    Switch swCash;
    Switch swCard;
    Switch swDelivery;
    Switch swOnline;
    String sDeviceType;
    Spinner spPrinterName;
    Gson gson;
    JsonSetting jsonSetting;

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        root = inflater.inflate(R.layout.fragment_setting, container, false);
        Button btnSignout = (Button) root.findViewById(R.id.btnSignOut);

        swQueue = (Switch) root.findViewById(R.id.swQueue);
        swService = (Switch) root.findViewById(R.id.swService);
        swCash = (Switch) root.findViewById(R.id.swCash);
        swCard = (Switch) root.findViewById(R.id.swCard);
        swDelivery = (Switch) root.findViewById(R.id.swDelivery);
        swOnline = (Switch) root.findViewById(R.id.swOnline);
        spPrinterName = root.findViewById(R.id.spPrinterName);

        gson = new Gson();
        jsonSetting = gson.fromJson(LoadFile("setup.ks"), JsonSetting.class);

        ArrayList<String> sPrinterName = new ArrayList<>();

        BluetoothAdapter btAdapter = BluetoothAdapter.getDefaultAdapter();
        Set<BluetoothDevice> pairedDevice = btAdapter.getBondedDevices();
        if (pairedDevice.size() > 0) {
            for (BluetoothDevice pairedDev:pairedDevice) {
                sPrinterName.add(pairedDev.getName());
            }
        }

        String[] saPrinterName = new String[sPrinterName.size()];
        saPrinterName = sPrinterName.toArray(saPrinterName);

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(getContext(), android.R.layout.simple_spinner_item, saPrinterName);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPrinterName.setAdapter(adapter);

        spPrinterName.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                SaveSetting();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        btnSignout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switch (which){
                            case DialogInterface.BUTTON_POSITIVE:
                                KSFnc ksFnc = new KSFnc();
                                ksFnc.DeleteFile(getContext(), "details.ks");
                                ksFnc.DeleteFile(getContext(), "items.ks");
                                ksFnc.DeleteFile(getContext(), "key.ks");
                                ksFnc.DeleteFile(getContext(), "setup.ks");
                                ksFnc.DeleteFile(getContext(), "transacions.ks");
                                ksFnc.DeleteFile(getContext(), "grandtotal.ks");
                                Intent intent = new Intent(getContext(), LoginActivity.class);
                                startActivity(intent);
                                getActivity().finish();
                                break;

                            case DialogInterface.BUTTON_NEGATIVE:
                                //No button clicked
                                break;
                        }
                    }
                };

                AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                builder.setMessage("Are you sure?").setPositiveButton("Yes", dialogClickListener).setNegativeButton("No", dialogClickListener).show();
            }
        });

        swQueue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SaveSetting();
            }
        });

        swService.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SaveSetting();
            }
        });

        swCash.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SaveSetting();
            }
        });

        swCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SaveSetting();
            }
        });

        swDelivery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SaveSetting();
            }
        });

        swOnline.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SaveSetting();
            }
        });

        try {

            if (jsonSetting.setQueue.equals("yes")) {
                swQueue.setChecked(true);
            } else {
                swQueue.setChecked(false);
            }
            if (jsonSetting.setService.equals("yes")) {
                swService.setChecked(true);
            } else {
                swService.setChecked(false);
            }
            if (jsonSetting.setCash.equals("yes")) {
                swCash.setChecked(true);
            } else {
                swCash.setChecked(false);
            }
            if (jsonSetting.setCard.equals("yes")) {
                swCard.setChecked(true);
            } else {
                swCard.setChecked(false);
            }
            if (jsonSetting.setDelivery.equals("yes")) {
                swDelivery.setChecked(true);
            } else {
                swDelivery.setChecked(false);
            }
            if (jsonSetting.setOnline.equals("yes")) {
                swOnline.setChecked(true);
            } else {
                swOnline.setChecked(false);
            }

            sDeviceType = jsonSetting.setDeviceType;
            if (jsonSetting.setPrinter.isEmpty()) {
                setSpinText(spPrinterName, "Belum memilih printer");
            } else {
                setSpinText(spPrinterName, jsonSetting.setPrinter);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return root;
    }

    public void setSpinText(Spinner spin, String text)
    {
        for(int i= 0; i < spin.getAdapter().getCount(); i++)
        {
            if(spin.getAdapter().getItem(i).toString().contains(text))
            {
                spin.setSelection(i);
            }
        }

    }

    public void SaveSetting() {
        String sQueue = "";
        String sService = "";
        String sCash = "";
        String sCard = "";
        String sDelivery = "";
        String sOnline = "";

        if (swQueue.isChecked()) {
            sQueue = "yes";
        } else {
            sQueue = "no";
        }

        if (swService.isChecked()) {
            sService = "yes";
        } else {
            sService = "no";
        }

        if (swCash.isChecked()) {
            sCash = "yes";
        } else {
            sCash = "no";
        }

        if (swCard.isChecked()) {
            sCard = "yes";
        } else {
            sCard = "no";
        }

        if (swDelivery.isChecked()) {
            sDelivery = "yes";
        } else {
            sDelivery = "no";
        }

        if (swOnline.isChecked()) {
            sOnline = "yes";
        } else {
            sOnline = "no";
        }

        try {
            Gson gson = new Gson();
            JsonSetting jsonSetting = new JsonSetting("cashier", sQueue, sService, sCash, sCard, sDelivery, sOnline, sDeviceType, spPrinterName.getSelectedItem().toString());
            String JsonEnc = gson.toJson(jsonSetting);
            WriteFile("setup.ks", JsonEnc);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String LoadFile(String sFileName) {
        FileInputStream fis = null;
        String sData = "";
        try {
            fis = getActivity().openFileInput(sFileName);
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
        File filee = getActivity().getFileStreamPath(sFileName);
        if (filee.exists()) {
            File dir = getActivity().getFilesDir();
            File file = new File(dir, sFileName);
            boolean deleted = file.delete();
        }

        FileOutputStream fos = null;
        try {
            fos = getActivity().openFileOutput(sFileName, getActivity().MODE_PRIVATE);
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