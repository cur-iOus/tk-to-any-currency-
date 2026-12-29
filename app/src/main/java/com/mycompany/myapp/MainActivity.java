package com.mycompany.myapp;

import android.app.Activity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class MainActivity extends Activity
{
    private static final String DEFAULT_COIN = "US Dollar";
    private static final String KEY_COIN = "coin";

    private EditText userEditText;
    private TextView resultView, userCoin;
    private String coin = DEFAULT_COIN;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);

        userEditText = (EditText) findViewById(R.id.userEditTextID);
        resultView = (TextView) findViewById(R.id.resultViewID);
        userCoin = (TextView) findViewById(R.id.userCoinID);

        if (savedInstanceState != null) {
            coin = savedInstanceState.getString(KEY_COIN, DEFAULT_COIN);
        } else {
            Toast.makeText(this, "Auto Selected " + DEFAULT_COIN, Toast.LENGTH_LONG).show();
        }
        userCoin.setText(coin);

        // Added once only; it always reads the currently selected coin.
        userEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s)
            {
                updateResult();
            }
        });

        userCoin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)
            {
                showCoinMenu();
            }
        });
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState)
    {
        super.onRestoreInstanceState(savedInstanceState);
        updateResult();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState)
    {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_COIN, coin);
    }

    private void showCoinMenu()
    {
        PopupMenu popup = new PopupMenu(this, userCoin);
        popup.getMenuInflater().inflate(R.menu.popup_menu, popup.getMenu());
        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item)
            {
                coin = item.getTitle().toString();
                userCoin.setText(coin);
                updateResult();
                Toast.makeText(MainActivity.this, "Selected: " + coin, Toast.LENGTH_SHORT).show();
                return true;
            }
        });
        popup.show();
    }

    private void updateResult()
    {
        double amount;
        try {
            amount = Double.parseDouble(userEditText.getText().toString());
        } catch (NumberFormatException e) {
            // Empty box, or only a "." typed so far.
            resultView.setText("");
            return;
        }
        DecimalFormat format = new DecimalFormat("#,##0.00##", DecimalFormatSymbols.getInstance(Locale.US));
        resultView.setText("≈" + format.format(amount * rateInTaka(coin)));
    }

    /** Value of one unit of the coin in Bangladeshi Taka. */
    private static double rateInTaka(String coin)
    {
        switch (coin) {
            case "Australian Dollar": return 62;
            case "Argentine Peso": return 1.15;
            case "Afghan Afghani": return 1.10;
            case "Brazilian Real": return 16;
            case "Bahraini Dinar": return 225.28;
            case "Canadian Dollar": return 64.81;
            case "Chilean Peso": return 0.11;
            case "Cuban Peso": return 81;
            case "Croatian Kuna": return 13.33;
            case "Colombian Peso": return 0.023;
            case "CFA Franc": return 0.15;
            case "Danish Krone": return 13.51;
            case "Euro": return 100;
            case "Egyptian Pound": return 5.38;
            case "Fijian Dollar": return 40.39;
            case "Gambian Dalasi": return 1.64;
            case "Hong Kong Dollar": return 10.96;
            case "Hungarian Forint": return 0.28;
            case "Indian Rupee": return 1.15;
            case "Iranian Rial": return 0.0020;
            case "Iraqi Dinar": return 0.071;
            case "Israeli New Shekel": return 25.12;
            case "Japanese Yen": return 0.80;
            case "Kuwaiti Dinar": return 277.77;
            case "Kenyan Shilling": return 0.78;
            case "Lebanese Pound": return 0.056;
            case "Libyan Dinar": return 63;
            case "Maldivian Rufiyaa": return 5.51;
            case "Malaysian Ringgit": return 20;
            case "Mexican Peso": return 3.91;
            case "Myanmar Kyat": return 0.064;
            case "Netherlands Antillean Guilder": return 47.30;
            case "New Zealand Dollar": return 56.94;
            case "Norwegian Krone": return 9.50;
            case "Nepalese Rupee": return 0.72;
            case "Omani Rial": return 220;
            case "Pakistani Rupee": return 0.51;
            case "Pound Sterling": return 111.7;
            case "Panamanian Balboa": return 84.89;
            case "Paraguayan Guarani": return 0.012;
            case "Polish Złoty": return 22.55;
            case "Qatari Rial": return 23;
            case "Russian Ruble": return 1.12;
            case "South African Rand": return 5;
            case "Saudi Riyal": return 22;
            case "Singapore Dollar": return 62.13;
            case "South Korean Won": return 0.071;
            case "Swedish Krona": return 9.71;
            case "Serbian Dinar": return 0.86;
            case "Somali Shilling": return 0.15;
            case "Sri Lankan Rupee": return 0.46;
            case "Swiss Franc": return 93.06;
            case "Tunisian Dinar": return 31;
            case "Turkish Lira": return 11.39;
            case "US Dollar": return 84;
            case "UAE Dirham": return 20;
            case "Ugandan Shilling": return 0.023;
            case "Vietnamese Dong": return 0.0037;
            default: throw new IllegalArgumentException("Unknown coin: " + coin);
        }
    }
}
