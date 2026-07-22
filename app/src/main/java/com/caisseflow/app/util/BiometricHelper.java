package com.caisseflow.app.util;

import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.fragment.app.Fragment;

import com.caisseflow.app.R;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public final class BiometricHelper {

    public interface Callback {
        void onSuccess();

        void onError(String message);

        void onFallbackToPassword();
    }

    private BiometricHelper() {
    }

    public static boolean isBiometricAvailable(android.content.Context context) {
        BiometricManager manager = BiometricManager.from(context);
        int result = manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK);
        return result == BiometricManager.BIOMETRIC_SUCCESS;
    }

    public static void authenticate(Fragment fragment, Callback callback) {
        Executor executor = Executors.newSingleThreadExecutor();
        BiometricPrompt prompt = new BiometricPrompt(fragment, executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                fragment.requireActivity().runOnUiThread(callback::onSuccess);
            }

            @Override
            public void onAuthenticationError(int errorCode, CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                fragment.requireActivity().runOnUiThread(() -> {
                    if (errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON
                            || errorCode == BiometricPrompt.ERROR_USER_CANCELED) {
                        callback.onFallbackToPassword();
                    } else {
                        callback.onError(errString != null ? errString.toString() : "Erreur biométrique");
                    }
                });
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
            }
        });

        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle(fragment.getString(R.string.biometric_prompt_title))
                .setSubtitle(fragment.getString(R.string.biometric_prompt_subtitle))
                .setNegativeButtonText(fragment.getString(R.string.biometric_prompt_negative))
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK)
                .build();

        prompt.authenticate(promptInfo);
    }
}
