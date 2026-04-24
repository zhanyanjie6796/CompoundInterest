package com.calculator.compoundInterest;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.android.material.slider.Slider;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView lblPrincipal, lblRate, lblContrib, lblYears;
    private Slider sliderPrincipal, sliderRate, sliderContrib, sliderYears;
    private EditText etPrincipal, etRate, etContrib, etYears;
    private TextView mInvested, mInterest, mBalance, tvSummary;
    private LineChart chart;
    private android.widget.Button btnReset;

    private boolean isUpdating = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupChart();
        setupListeners();
        update();
    }

    private void initViews() {
        lblPrincipal = findViewById(R.id.lbl_principal);
        lblRate = findViewById(R.id.lbl_rate);
        lblContrib = findViewById(R.id.lbl_contrib);
        lblYears = findViewById(R.id.lbl_years);

        sliderPrincipal = findViewById(R.id.slider_principal);
        sliderRate = findViewById(R.id.slider_rate);
        sliderContrib = findViewById(R.id.slider_contrib);
        sliderYears = findViewById(R.id.slider_years);

        etPrincipal = findViewById(R.id.et_principal);
        etRate = findViewById(R.id.et_rate);
        etContrib = findViewById(R.id.et_contrib);
        etYears = findViewById(R.id.et_years);

        mInvested = findViewById(R.id.m_invested);
        mInterest = findViewById(R.id.m_interest);
        mBalance = findViewById(R.id.m_balance);
        tvSummary = findViewById(R.id.summary);

        chart = findViewById(R.id.chart);
        btnReset = findViewById(R.id.btn_reset);
    }

    private void setupChart() {
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.setTouchEnabled(true);
        chart.setDragEnabled(true);
        chart.setScaleEnabled(true);
        chart.setPinchZoom(true);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setTextColor(Color.parseColor("#888888"));
        xAxis.setTextSize(11f);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return (value == 0) ? "現在" : (int) value + "年";
            }
        });

        YAxis leftAxis = chart.getAxisLeft();
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.parseColor("#1A808080"));
        leftAxis.setTextColor(Color.parseColor("#888888"));
        leftAxis.setTextSize(11f);
        leftAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return (int) value + " 萬";
            }
        });

        chart.getAxisRight().setEnabled(false);
    }

    private void setupListeners() {
        sliderPrincipal.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                isUpdating = true;
                etPrincipal.setText(String.format(Locale.US, "%.0f", value));
                isUpdating = false;
                update();
            }
        });
        sliderRate.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                isUpdating = true;
                etRate.setText(String.format(Locale.US, "%.1f", value));
                isUpdating = false;
                update();
            }
        });
        sliderContrib.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                isUpdating = true;
                etContrib.setText(String.format(Locale.US, "%.1f", value));
                isUpdating = false;
                update();
            }
        });
        sliderYears.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                isUpdating = true;
                etYears.setText(String.format(Locale.US, "%.0f", value));
                isUpdating = false;
                update();
            }
        });

        TextWatcher textWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (isUpdating) return;
                syncEditTextToSlider();
                update();
            }
        };

        etPrincipal.addTextChangedListener(textWatcher);
        etRate.addTextChangedListener(textWatcher);
        etContrib.addTextChangedListener(textWatcher);
        etYears.addTextChangedListener(textWatcher);

        btnReset.setOnClickListener(v -> resetToDefault());
    }

    private void resetToDefault() {
        isUpdating = true;
        sliderPrincipal.setValueTo(2000);
        sliderPrincipal.setValue(350);
        etPrincipal.setText("350");

        sliderRate.setValueTo(100);
        sliderRate.setValue(15);
        etRate.setText("15");

        sliderContrib.setValueTo(10);
        sliderContrib.setValue(2);
        etContrib.setText("2");

        sliderYears.setValueTo(100);
        sliderYears.setValue(5);
        etYears.setText("5");
        isUpdating = false;
        update();
    }

    private void syncEditTextToSlider() {
        try {
            float p = Float.parseFloat(etPrincipal.getText().toString());
            if (p > sliderPrincipal.getValueTo()) sliderPrincipal.setValueTo(p);
            sliderPrincipal.setValue(p);
        } catch (Exception ignored) {}

        try {
            float r = Float.parseFloat(etRate.getText().toString());
            if (r > sliderRate.getValueTo()) sliderRate.setValueTo(r);
            if (r < sliderRate.getValueFrom()) sliderRate.setValueFrom(Math.min(r, 0.1f));
            sliderRate.setValue(r);
        } catch (Exception ignored) {}

        try {
            float c = Float.parseFloat(etContrib.getText().toString());
            if (c > sliderContrib.getValueTo()) sliderContrib.setValueTo(c);
            sliderContrib.setValue(c);
        } catch (Exception ignored) {}

        try {
            float y = Float.parseFloat(etYears.getText().toString());
            if (y > sliderYears.getValueTo()) sliderYears.setValueTo(y);
            if (y < sliderYears.getValueFrom()) sliderYears.setValueFrom(Math.min(y, 1f));
            sliderYears.setValue(y);
        } catch (Exception ignored) {}
    }

    private void update() {
        float principal = sliderPrincipal.getValue();
        float rate = sliderRate.getValue();
        float years = sliderYears.getValue();
        float monthly = sliderContrib.getValue();

        lblPrincipal.setText(String.format(Locale.US, "初始投資 %.0f 萬", principal));
        lblRate.setText(String.format(Locale.US, "年利率 %.1f%%", rate));
        lblContrib.setText(String.format(Locale.US, "每月定投 %.1f 萬/月", monthly));
        lblYears.setText(String.format(Locale.US, "年數 %.0f 年", years));

        List<Entry> balanceEntries = new ArrayList<>();
        List<Entry> investedEntries = new ArrayList<>();

        double r = rate / 100.0 / 12.0;
        double finalInv = 0;
        double finalBal = 0;

        for (int y = 0; y <= (int) years; y++) {
            int m = y * 12;
            double bal = (r == 0)
                    ? principal + monthly * m
                    : principal * Math.pow(1 + r, m) + monthly * (Math.pow(1 + r, m) - 1) / r;
            double inv = principal + monthly * m;

            balanceEntries.add(new Entry(y, (float) bal));
            investedEntries.add(new Entry(y, (float) inv));

            if (y == (int) years) {
                finalBal = bal;
                finalInv = inv;
            }
        }

        mInvested.setText(String.format(Locale.US, "%.1f 萬", finalInv));
        double interest = finalBal - finalInv;
        mInterest.setText(String.format(Locale.US, "%.1f 萬", interest));
        mBalance.setText(String.format(Locale.US, "%.1f 萬", finalBal));

        LineDataSet investedSet = new LineDataSet(investedEntries, "總投入金額");
        investedSet.setColor(Color.parseColor("#B5D4F4"));
        investedSet.setDrawFilled(true);
        investedSet.setFillAlpha(64);
        investedSet.setFillColor(Color.parseColor("#B5D4F4"));
        investedSet.setDrawCircles(false);
        investedSet.setLineWidth(2f);
        investedSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineDataSet balanceSet = new LineDataSet(balanceEntries, "含利息餘額");
        balanceSet.setColor(Color.parseColor("#185FA5"));
        balanceSet.setDrawFilled(true);
        balanceSet.setFillAlpha(30);
        balanceSet.setFillColor(Color.parseColor("#185FA5"));
        balanceSet.setDrawCircles(false);
        balanceSet.setLineWidth(2.5f);
        balanceSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineData lineData = new LineData(investedSet, balanceSet);
        chart.setData(lineData);
        chart.invalidate();

        double multiple = finalInv > 0 ? finalBal / finalInv : 0;
        int ratio = finalInv > 0 ? (int) Math.round((interest / finalInv) * 100) : 0;

        String summary = String.format(Locale.TAIWAN,
                "以 <b>%.1f 萬</b> 起始、每月定投 <b>%.1f 萬</b>，" +
                "在年利率 <b>%.1f%%</b> 下經過 <b>%d 年</b>，" +
                "總共投入 <b>%.1f 萬</b>，透過複利累積利息 <b>%.1f 萬</b>，" +
                "最終餘額達 <b>%.1f 萬</b>，相當於總投入的 <b>%.1f 倍</b>，" +
                "利息佔總投入的 <b>%d%%</b>。",
                principal, monthly, rate, (int)years, finalInv, interest, finalBal, multiple, ratio);

        tvSummary.setText(Html.fromHtml(summary, Html.FROM_HTML_MODE_COMPACT));
    }
}
