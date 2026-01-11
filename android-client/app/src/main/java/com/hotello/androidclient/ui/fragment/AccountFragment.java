package com.hotello.androidclient.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.hotello.androidclient.R;
import com.hotello.androidclient.utils.TokenManager;

public class AccountFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_account, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvUserName = view.findViewById(R.id.tv_user_name);
        TextView tvAvatarInitials = view.findViewById(R.id.tv_avatar_initials);
        TextView tvLoginMethod = view.findViewById(R.id.tv_login_method);

        // Populate user info from TokenManager
        TokenManager tokenManager = TokenManager.getInstance();
        if (tokenManager.isLoggedIn()) {
            String name = tokenManager.getUserName();
            if (name != null && !name.isEmpty()) {
                tvUserName.setText(name);
                tvAvatarInitials.setText(getInitials(name));
            } else {
                tvUserName.setText("User");
                tvAvatarInitials.setText("U");
            }
            // For now, hardcode login method or check if we store provider info
            // tvLoginMethod.setText("Đã đăng nhập bằng ...");
        } else {
            tvUserName.setText("Guest");
            tvAvatarInitials.setText("G");
            tvLoginMethod.setText("Chưa đăng nhập");
        }
    }

    private String getInitials(String name) {
        if (name == null || name.isEmpty())
            return "";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 0)
            return "";
        if (parts.length == 1)
            return String.valueOf(parts[0].charAt(0)).toUpperCase();
        // First char of first word + First char of last word
        return (String.valueOf(parts[0].charAt(0)) + String.valueOf(parts[parts.length - 1].charAt(0))).toUpperCase();
    }
}
