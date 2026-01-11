package com.hotello.androidclient.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hotello.androidclient.R;
import com.hotello.androidclient.dto.country.CountryResponse;

import java.util.ArrayList;
import java.util.List;

public class CountryAdapter extends RecyclerView.Adapter<CountryAdapter.CountryViewHolder> {

    private List<CountryResponse> countries;
    private List<CountryResponse> filteredCountries;
    private OnCountrySelectedListener listener;

    public interface OnCountrySelectedListener {
        void onCountrySelected(CountryResponse country);
    }

    public CountryAdapter(List<CountryResponse> countries, OnCountrySelectedListener listener) {
        this.countries = new ArrayList<>(countries);
        this.filteredCountries = new ArrayList<>(countries);
        this.listener = listener;
    }

    public void setCountries(List<CountryResponse> countries) {
        this.countries = new ArrayList<>(countries);
        this.filteredCountries = new ArrayList<>(countries);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CountryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_country, parent, false);
        return new CountryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CountryViewHolder holder, int position) {
        CountryResponse country = filteredCountries.get(position);
        holder.bind(country);
    }

    @Override
    public int getItemCount() {
        return filteredCountries.size();
    }

    public void filter(String query) {
        filteredCountries.clear();

        if (query == null || query.isEmpty()) {
            filteredCountries.addAll(countries);
        } else {
            String lowerQuery = query.toLowerCase().trim();
            for (CountryResponse country : countries) {
                if (country.getName().toLowerCase().contains(lowerQuery) ||
                        country.getCode().toLowerCase().contains(lowerQuery) ||
                        country.getDialCode().contains(lowerQuery)) {
                    filteredCountries.add(country);
                }
            }
        }

        notifyDataSetChanged();
    }

    class CountryViewHolder extends RecyclerView.ViewHolder {
        private TextView tvCountryName;
        private TextView tvCountryCode;

        public CountryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCountryName = itemView.findViewById(R.id.tv_country_name);
            tvCountryCode = itemView.findViewById(R.id.tv_country_code);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onCountrySelected(filteredCountries.get(position));
                }
            });
        }

        public void bind(CountryResponse country) {
            tvCountryName.setText(country.getDisplayName());
            tvCountryCode.setText(country.getDialCode());
        }
    }
}
