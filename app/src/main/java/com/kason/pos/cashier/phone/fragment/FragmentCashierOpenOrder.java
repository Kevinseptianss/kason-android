package com.kason.pos.cashier.phone.fragment;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.json.JsonReadGrandTotal;
import com.kason.pos.utility.KSFnc;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;

public class FragmentCashierOpenOrder extends Fragment {
    TextView tvOOItemPrice;
    EditText etOOItemName;
    KSFnc ksFnc;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_cashier_openorder, container, false);

        etOOItemName = (EditText) root.findViewById(R.id.etOOItemName);
        tvOOItemPrice = (TextView) root.findViewById(R.id.tvOOItemPrice);
        ksFnc = new KSFnc();

        final Button btn1 = (Button) root.findViewById(R.id.button);
        final Button btn2 = (Button) root.findViewById(R.id.button2);
        final Button btn3 = (Button) root.findViewById(R.id.button3);
        final Button btn4 = (Button) root.findViewById(R.id.button4);
        final Button btn5 = (Button) root.findViewById(R.id.button5);
        final Button btn6 = (Button) root.findViewById(R.id.button6);
        final Button btn7 = (Button) root.findViewById(R.id.button7);
        final Button btn8 = (Button) root.findViewById(R.id.button8);
        final Button btn9 = (Button) root.findViewById(R.id.button9);
        final Button btn10 = (Button) root.findViewById(R.id.button10);
        final Button btn11 = (Button) root.findViewById(R.id.button11);
        final Button btn12 = (Button) root.findViewById(R.id.button12);

        final Button btnAddOpenOrder = (Button) root.findViewById(R.id.btnAddOpenOrder);

        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String sPrice = String.valueOf(GetStringInteger(tvOOItemPrice.getText().toString()));
                sPrice += btn1.getText().toString();
                tvOOItemPrice.setText(ksFnc.MakeIDR(ksFnc.ConvertToInt(sPrice)));
            }
        });

        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String sPrice = String.valueOf(GetStringInteger(tvOOItemPrice.getText().toString()));
                sPrice += btn2.getText().toString();
                tvOOItemPrice.setText(ksFnc.MakeIDR(ksFnc.ConvertToInt(sPrice)));
            }
        });

        btn3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String sPrice = String.valueOf(GetStringInteger(tvOOItemPrice.getText().toString()));
                sPrice += btn3.getText().toString();
                tvOOItemPrice.setText(ksFnc.MakeIDR(ksFnc.ConvertToInt(sPrice)));
            }
        });

        btn4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String sPrice = String.valueOf(GetStringInteger(tvOOItemPrice.getText().toString()));
                sPrice += btn4.getText().toString();
                tvOOItemPrice.setText(ksFnc.MakeIDR(ksFnc.ConvertToInt(sPrice)));
            }
        });

        btn5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String sPrice = String.valueOf(GetStringInteger(tvOOItemPrice.getText().toString()));
                sPrice += btn5.getText().toString();
                tvOOItemPrice.setText(ksFnc.MakeIDR(ksFnc.ConvertToInt(sPrice)));
            }
        });

        btn6.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String sPrice = String.valueOf(GetStringInteger(tvOOItemPrice.getText().toString()));
                sPrice += btn6.getText().toString();
                tvOOItemPrice.setText(ksFnc.MakeIDR(ksFnc.ConvertToInt(sPrice)));
            }
        });

        btn7.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String sPrice = String.valueOf(GetStringInteger(tvOOItemPrice.getText().toString()));
                sPrice += btn7.getText().toString();
                tvOOItemPrice.setText(ksFnc.MakeIDR(ksFnc.ConvertToInt(sPrice)));
            }
        });

        btn8.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String sPrice = String.valueOf(GetStringInteger(tvOOItemPrice.getText().toString()));
                sPrice += btn8.getText().toString();
                tvOOItemPrice.setText(ksFnc.MakeIDR(ksFnc.ConvertToInt(sPrice)));
            }
        });

        btn9.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String sPrice = String.valueOf(GetStringInteger(tvOOItemPrice.getText().toString()));
                sPrice += btn9.getText().toString();
                tvOOItemPrice.setText(ksFnc.MakeIDR(ksFnc.ConvertToInt(sPrice)));
            }
        });

        btn11.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String sPrice = String.valueOf(GetStringInteger(tvOOItemPrice.getText().toString()));
                sPrice += btn11.getText().toString();
                tvOOItemPrice.setText(ksFnc.MakeIDR(ksFnc.ConvertToInt(sPrice)));
            }
        });

        btn10.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tvOOItemPrice.setText("Rp 0");
            }
        });


        btnAddOpenOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!tvOOItemPrice.getText().toString().equals("Rp 0")) {
                    File filee = getActivity().getFileStreamPath("grandtotal.ks");
                    if (filee.exists()) {
                        try {
                            String sDataGT = LoadFile("grandtotal.ks");
                            Gson gson = new Gson();

                            KSFnc ksFnc = new KSFnc();
                            JsonReadGrandTotal jsonReadGrandTotal1 = new JsonReadGrandTotal(
                                    "OPENORDER",
                                    etOOItemName.getText().toString(),
                                    1,
                                    "",
                                    GetStringInteger(tvOOItemPrice.getText().toString()),
                                    0,
                                    "",
                                    "",
                                    "Open Order"
                            );
                            String JsonEnc = gson.toJson(jsonReadGrandTotal1);
                            JsonEnc = JsonEnc.replace("\n", "").replace("\r", "");
                            sDataGT += JsonEnc + "\n";
                            WriteFile("grandtotal.ks", sDataGT);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else  {
                        try {
                            String sDataGT = "";
                            Gson gson = new Gson();

                            JsonReadGrandTotal jsonReadGrandTotal1 = new JsonReadGrandTotal(
                                    "OPENORDER",
                                    etOOItemName.getText().toString(),
                                    1,
                                    "",
                                    GetStringInteger(tvOOItemPrice.getText().toString()),
                                    0,
                                    "",
                                    "",
                                    "Open Order"
                            );
                            String JsonEnc = gson.toJson(jsonReadGrandTotal1);
                            JsonEnc = JsonEnc.replace("\n", "").replace("\r", "");
                            sDataGT = JsonEnc + "\n";
                            WriteFile("grandtotal.ks", sDataGT);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    etOOItemName.setText("");
                    tvOOItemPrice.setText("Rp 0");
                    Toast.makeText(getContext(), "Success input to basket!", Toast.LENGTH_SHORT).show();
                }
            }
        });
        return root;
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
            fos = getActivity().openFileOutput(sFileName, Context.MODE_PRIVATE);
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

    public int GetStringInteger(String sDat) {
        String sResult = "";
        for (int i = 0; i < sDat.length(); i++) {
            if (Character.isDigit(sDat.charAt(i))){
                sResult += sDat.charAt(i);
            }
        }
        return Integer.valueOf(sResult);
    }
}
