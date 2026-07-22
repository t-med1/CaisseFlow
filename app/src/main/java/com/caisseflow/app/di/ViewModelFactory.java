package com.caisseflow.app.di;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.caisseflow.app.CaisseFlowApp;
import com.caisseflow.app.ui.auth.AuthViewModel;
import com.caisseflow.app.ui.cashregister.CashClosureCreateViewModel;
import com.caisseflow.app.ui.cashregister.CashClosureHistoryViewModel;
import com.caisseflow.app.ui.cashregister.CashRegisterViewModel;
import com.caisseflow.app.ui.currency.CurrencyAddViewModel;
import com.caisseflow.app.ui.currency.CurrencyListViewModel;
import com.caisseflow.app.ui.dashboard.DashboardViewModel;
import com.caisseflow.app.ui.operations.OperationCreateViewModel;
import com.caisseflow.app.ui.operations.OperationDetailViewModel;
import com.caisseflow.app.ui.operations.OperationListViewModel;
import com.caisseflow.app.ui.settings.SettingsViewModel;
import com.caisseflow.app.ui.users.UserManagementViewModel;
import com.caisseflow.app.util.AppExecutors;

public class ViewModelFactory implements ViewModelProvider.Factory {

    private final AppContainer container;

    public ViewModelFactory(AppContainer container) {
        this.container = container;
    }

    public static ViewModelFactory from(Fragment fragment) {
        AppContainer container = ((CaisseFlowApp) fragment.requireActivity().getApplication()).getAppContainer();
        return new ViewModelFactory(container);
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(AuthViewModel.class)) {
            return (T) new AuthViewModel(container.authRepository);
        }
        if (modelClass.isAssignableFrom(DashboardViewModel.class)) {
            return (T) new DashboardViewModel(container.operationRepository, container.cashRegisterRepository,
                    container.sessionManager, AppExecutors.getInstance());
        }
        if (modelClass.isAssignableFrom(OperationListViewModel.class)) {
            return (T) new OperationListViewModel(container.operationRepository, container.sessionManager);
        }
        if (modelClass.isAssignableFrom(OperationCreateViewModel.class)) {
            return (T) new OperationCreateViewModel(container.operationRepository, container.currencyRepository,
                    container.exchangeRateRepository, container.sessionManager, AppExecutors.getInstance());
        }
        if (modelClass.isAssignableFrom(OperationDetailViewModel.class)) {
            return (T) new OperationDetailViewModel(container.operationRepository, container.sessionManager);
        }
        if (modelClass.isAssignableFrom(CashRegisterViewModel.class)) {
            return (T) new CashRegisterViewModel(container.cashRegisterRepository, container.sessionManager);
        }
        if (modelClass.isAssignableFrom(CashClosureCreateViewModel.class)) {
            return (T) new CashClosureCreateViewModel(container.cashRegisterRepository, container.sessionManager);
        }
        if (modelClass.isAssignableFrom(CashClosureHistoryViewModel.class)) {
            return (T) new CashClosureHistoryViewModel(container.cashRegisterRepository);
        }
        if (modelClass.isAssignableFrom(CurrencyListViewModel.class)) {
            return (T) new CurrencyListViewModel(container.currencyRepository, container.exchangeRateRepository,
                    container.sessionManager, AppExecutors.getInstance());
        }
        if (modelClass.isAssignableFrom(CurrencyAddViewModel.class)) {
            return (T) new CurrencyAddViewModel(container.currencyRepository, container.sessionManager);
        }
        if (modelClass.isAssignableFrom(UserManagementViewModel.class)) {
            return (T) new UserManagementViewModel(container.userDirectoryRepository, container.sessionManager);
        }
        if (modelClass.isAssignableFrom(SettingsViewModel.class)) {
            return (T) new SettingsViewModel(container.authRepository, container.sessionManager);
        }
        throw new IllegalArgumentException("ViewModel inconnu : " + modelClass.getName());
    }
}
