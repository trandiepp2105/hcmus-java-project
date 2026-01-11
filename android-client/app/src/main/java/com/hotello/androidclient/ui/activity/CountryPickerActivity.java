package com.hotello.androidclient.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hotello.androidclient.R;
import com.hotello.androidclient.dto.country.CountryResponse;
import com.hotello.androidclient.dto.response.ApiResponse;
import com.hotello.androidclient.network.ApiClient;
import com.hotello.androidclient.network.ApiService;
import com.hotello.androidclient.ui.adapter.CountryAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Activity to pick a country code for phone number
 */
public class CountryPickerActivity extends AppCompatActivity implements CountryAdapter.OnCountrySelectedListener {

    public static final String EXTRA_SELECTED_COUNTRY_NAME = "selected_country_name";
    public static final String EXTRA_SELECTED_COUNTRY_CODE = "selected_country_code";
    public static final String EXTRA_SELECTED_DIAL_CODE = "selected_dial_code";

    public static final int RESULT_COUNTRY_SELECTED = 200;

    private EditText etSearch;
    private TextView tvCancel;
    private RecyclerView rvCountries;
    private ProgressBar progressBar;
    private CountryAdapter adapter;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_country_picker);

        apiService = ApiClient.getInstance().getApiService();

        initializeViews();
        setupRecyclerView();
        setupListeners();
        loadCountries();
    }

    private void initializeViews() {
        etSearch = findViewById(R.id.et_search);
        tvCancel = findViewById(R.id.tv_cancel);
        rvCountries = findViewById(R.id.rv_countries);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void setupRecyclerView() {
        adapter = new CountryAdapter(new ArrayList<>(), this);
        rvCountries.setLayoutManager(new LinearLayoutManager(this));
        rvCountries.setAdapter(adapter);
    }

    private void setupListeners() {
        tvCancel.setOnClickListener(v -> finish());

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void loadCountries() {
        showLoading(true);

        apiService.getAllCountries().enqueue(new Callback<ApiResponse<List<CountryResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<CountryResponse>>> call,
                    Response<ApiResponse<List<CountryResponse>>> response) {
                showLoading(false);

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<CountryResponse> countries = response.body().getData();
                    if (countries != null && !countries.isEmpty()) {
                        adapter.setCountries(countries);
                    } else {
                        loadFallbackCountries();
                    }
                } else {
                    loadFallbackCountries();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<CountryResponse>>> call, Throwable t) {
                showLoading(false);
                Toast.makeText(CountryPickerActivity.this,
                        "Không thể tải danh sách quốc gia. Sử dụng dữ liệu mặc định.",
                        Toast.LENGTH_SHORT).show();
                loadFallbackCountries();
            }
        });
    }

    private void loadFallbackCountries() {
        List<CountryResponse> fallback = new ArrayList<>();
        fallback.add(createCountry("Việt Nam", "VN", "+84"));
        fallback.add(createCountry("United States", "US", "+1"));
        fallback.add(createCountry("United Kingdom", "GB", "+44"));
        fallback.add(createCountry("Japan", "JP", "+81"));
        fallback.add(createCountry("South Korea", "KR", "+82"));
        fallback.add(createCountry("China", "CN", "+86"));
        fallback.add(createCountry("Thailand", "TH", "+66"));
        fallback.add(createCountry("Singapore", "SG", "+65"));
        fallback.add(createCountry("Malaysia", "MY", "+60"));
        fallback.add(createCountry("Indonesia", "ID", "+62"));
        fallback.add(createCountry("Australia", "AU", "+61"));
        fallback.add(createCountry("France", "FR", "+33"));
        fallback.add(createCountry("Germany", "DE", "+49"));
        adapter.setCountries(fallback);
    }

    private CountryResponse createCountry(String name, String code, String dialCode) {
        CountryResponse country = new CountryResponse();
        country.setName(name);
        country.setCode(code);
        country.setDialCode(dialCode);
        return country;
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        rvCountries.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onCountrySelected(CountryResponse country) {
        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_SELECTED_COUNTRY_NAME, country.getName());
        resultIntent.putExtra(EXTRA_SELECTED_COUNTRY_CODE, country.getCode());
        resultIntent.putExtra(EXTRA_SELECTED_DIAL_CODE, country.getDialCode());

        setResult(RESULT_COUNTRY_SELECTED, resultIntent);
        finish();
    }
}
